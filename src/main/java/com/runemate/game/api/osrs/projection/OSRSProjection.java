package com.runemate.game.api.osrs.projection;

import com.runemate.client.framework.open.*;
import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.hybrid.local.hud.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.location.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.osrs.local.hud.interfaces.*;
import java.awt.*;
import java.awt.geom.Area;
import java.util.*;
import java.util.concurrent.*;
import lombok.*;

public final class OSRSProjection {
    public static final int[] COS_TABLE;
    public static final int[] SIN_TABLE;
    private static final Map<String, Integer> projectionCache = new ConcurrentHashMap<>(5);

    static {
        SIN_TABLE = new int[0x800];
        COS_TABLE = new int[0x800];
        for (int i = 0; i < 2048; ++i) {
            SIN_TABLE[i] = (int) (65536.0D * StrictMath.sin(i * 0.0030679615D));
            COS_TABLE[i] = (int) (65536.0D * StrictMath.cos(i * 0.0030679615D));
        }
    }

    private static final int MINIMAP_CONTAINER = 160;
    private static final int HUD_CONTAINER = 161;
    private static final int CHAT_CONTAINER = 162;

    private OSRSProjection() {
    }

    public static InteractablePoint coordinateToMinimap(
        final Coordinate coordinate,
        Map<String, Object> cache
    ) {
        if (!prepareCache(cache)) {
            return null;
        }
        final int offset = OpenClient.getMinimapAngle() & 0x7ff;
        int sin = (int) ((SIN_TABLE[offset] << 8) / (double) 256);
        int cos = (int) ((COS_TABLE[offset] << 8) / (double) 256);
        final Rectangle minimapBounds = (Rectangle) cache.get("MinimapBounds");
        Coordinate regionBase = Region.getBase();
        final Coordinate localPosition = (Coordinate) cache.get("LocalPosition");
        final int xOffset =
            (
                (coordinate.offset(regionBase).getX() - localPosition.offset(regionBase).getX())
                    << 2
            ), yOffset =
            (
                (coordinate.offset(regionBase).getY() - localPosition.offset(regionBase).getY())
                    << 2
            );
        return new InteractablePoint(
            (yOffset * sin + xOffset * cos >> 16) + minimapBounds.x + (minimapBounds.width >> 1),
            -(yOffset * cos - xOffset * sin >> 16) + minimapBounds.y + (minimapBounds.height >> 1)
        );
    }

    public static InteractablePoint coordinateToMinimap(final Coordinate coordinate) {
        return coordinateToMinimap(coordinate, new HashMap<>());
    }

    public static InterfaceComponent getMinimap() {
        final int rootWindow = InterfaceContainers.getRootIndex();
        if (projectionCache.containsKey("MM-" + rootWindow)) {
            InterfaceComponent component =
                Interfaces.getAt(rootWindow, projectionCache.get("MM-" + rootWindow));
            if (component != null) {
                return component;
            } else {
                projectionCache.remove("MM-" + rootWindow);
            }
        }
        final InterfaceComponent component =
            Interfaces.newQuery().types(InterfaceComponent.Type.SPRITE).grandchildren(false)
                .containers(rootWindow).specializationIndicators(1338).results().first();
        //log.info(component + " is the minimap");
        if (component == null) {
            return null;
        }
        projectionCache.put("MM-" + rootWindow, component.getIndex());
        return component;
    }

    //
    public static Shape getViewport() {
        if (OptionsTab.getCanvasMode() == OptionsTab.CanvasMode.FIXED) {
            //TODO find a query for this that works in the three states of hud
            InterfaceComponent viewport = Interfaces.getAt(
                InterfaceContainers.getRootIndex(),
                RemoteConstants.getAsInt("ViewportIndexOSRS")
            );
            return viewport != null ? viewport.getBounds() : null;
        }
        return dynamicViewport();
    }

    public static Point[] multiAbsoluteToScreen(
        int height, int[] xs, int[] ys, int[] zs,
        Map<String, Object> cache
    ) {
        int viewportInset = (Integer) cache.computeIfAbsent(
            "ViewportInset",
            key -> OptionsTab.CanvasMode.FIXED.equals(OptionsTab.getCanvasMode()) ? 4 : 0
        );
        return multiAbsoluteToScreen(viewportInset, viewportInset, height, xs, ys, zs, cache);
    }

    public static Point[] multiAbsoluteToScreen(
        int viewportXOffset, int viewportYOffset,
        int elevate, int[] xs, int[] ys, int[] zs, Map<String, Object> cache
    ) {
        if (xs.length != ys.length || ys.length != zs.length) {
            throw new IllegalArgumentException(
                "[Projection] All three arrays of points must be the same size (currently "
                    + xs.length + ", " + ys.length + ", " + zs.length + ')');
        }
        Point[] projected = new Point[xs.length];
        if (projected.length == 0) {
            return projected;
        }
        final int cameraX = (Integer) computeIfAbsent(cache, "Client.cameraX", OpenCamera::getX);
        final int cameraY = (Integer) computeIfAbsent(cache, "Client.cameraY", OpenCamera::getY);
        final int cameraZ = (Integer) computeIfAbsent(cache, "Client.cameraZ", OpenCamera::getZ);
        final int camera_yaw =
            (Integer) computeIfAbsent(cache, "Client.cameraYaw", OpenCamera::getJagYaw);
        final int camera_pitch =
            (Integer) computeIfAbsent(cache, "Client.cameraPitch", OpenCamera::getJagPitch);
        final int viewportScale =
            (Integer) computeIfAbsent(cache, "Client.viewportScale", OpenCamera::getJagZoom);
        final int viewportWidth = (Integer) computeIfAbsent(cache, "Client.viewportWidth",
            OpenClient::getViewportWidth
        );
        final int viewportHeight = (Integer) computeIfAbsent(cache, "Client.viewportHeight",
            OpenClient::getViewportHeight
        );
        Coordinate regionBase =
            (Coordinate) computeIfAbsent(cache, "region_base", Region::getBase);
        Coordinate playerPosition = (Coordinate) computeIfAbsent(cache, "player_position", () -> {
            Player player = Players.getLocal();
            return player != null ? player.getPosition(regionBase) : null;
        });
        if (playerPosition == null) {
            return null;
        }
        Set<Point> spanningCoordinates = new HashSet<>(4);
        for (int index = 0; index < projected.length; ++index) {
            int x = xs[index];
            int z = zs[index];
            if (x < 128 || x > 13056 || z < 128 || z > 13056) {
                continue;
            }
            spanningCoordinates.add(new Point(x >> 7, z >> 7));
        }
        for (Point coordinate : spanningCoordinates) {
            String key = coordinate.x + "_" + coordinate.y + "_drawn";
            if (!cache.containsKey(key)) {
                //Stores the results of calculating which tiles were drawn since if they weren't drawn the vertices on it wouldn't be either..
                cache.put(
                    key,
                    Camera.isSceneTileDrawn(regionBase.getPlane(), coordinate.x, coordinate.y)
                );
            }
        }

        for (int index = 0; index < projected.length; ++index) {
            int x = xs[index];
            int z = zs[index];
            if (x < 128 || x > 13056 || z < 128 || z > 13056) {
                continue;
            }
            int y = ys[index];
            //Checks to see if the tile was drawn since if it wasn't then it's not visible.
            if ((boolean) cache.get((x >> 7) + "_" + (z >> 7) + "_drawn")) {
                //Below is exactly how y is supposed to be, don't touch it
                y += getLinearInterpolatedHeight(x, z, regionBase.getPlane(), cache);
                y += elevate;
                y -= cameraZ;
                x -= cameraX;
                z -= cameraY;
                int sinYaw = SIN_TABLE[camera_yaw];
                int cosYaw = COS_TABLE[camera_yaw];
                int angle = z * sinYaw + x * cosYaw >> 16;
                z = z * cosYaw - x * sinYaw >> 16;
                x = angle;
                int sinPitch = SIN_TABLE[camera_pitch];
                int cosPitch = COS_TABLE[camera_pitch];
                angle = y * cosPitch - z * sinPitch >> 16;
                z = y * sinPitch + z * cosPitch >> 16;
                y = angle;
                if (z < 50) {
                    continue;
                }
                int projectedX = (x * viewportScale / z) + (viewportWidth / 2);
                if (projectedX < 0) {
                    continue;
                }
                int projectedY = (y * viewportScale / z) + (viewportHeight / 2);
                if (projectedY < 0) {
                    continue;
                }
                projected[index] =
                    new Point(viewportXOffset + projectedX, viewportYOffset + projectedY);
            }
        }
        return projected;
    }

    //Logic by BrainFree
    private static int getLinearInterpolatedHeight(
        int hpX, int hpY, int plane,
        Map<String, Object> cache
    ) {
        int x = hpX >> 7; //The macro local coordinate.
        int y = hpY >> 7;
        if (x < 0 || y < 0 || x >= 104 || y >= 104) {
            return 0; //Not within the local region
        }
        byte[][][] renderFlags =
            (byte[][][]) computeIfAbsent(cache, "LandscapeData", OpenRegion::getLandscapeData);
        int zidx;
        if (plane < 3 && (
            (renderFlags[1][x][y] & Region.RenderFlags.LOWER_OBJECTS_TO_OVERRIDE_CLIPPING)
                == Region.RenderFlags.LOWER_OBJECTS_TO_OVERRIDE_CLIPPING
        )) {
            zidx = plane + 1;
        } else if (plane < 3 && renderFlags[plane + 1][x][y] == Region.RenderFlags.CLIPPED) {
            return getAverageCoordinateHeight(hpX, hpY, plane, cache);
        } else {
            zidx = plane;
        }
        int[][] heights = (int[][]) computeIfAbsent(cache, "GroundHeightsFor" + zidx,
            () -> OpenRegion.getTileHeights(zidx)
        );
        int dx = hpX & 127;
        int dy = hpY & 127;
        int xOff = dx * heights[x + 1][y] + heights[x][y] * (128 - dx) >> 7;
        int yOff = (128 - dx) * heights[x][y + 1] + dx * heights[x + 1][y + 1] >> 7;
        return dy * yOff + (128 - dy) * xOff >> 7;
    }

    private static int getAverageCoordinateHeight(
        int x, int y, int plane,
        Map<String, Object> cache
    ) {
        int localX = x >> 7; //The macro local coordinate.
        int localY = y >> 7;
        if (localX < 0 || localY < 0 || localX >= 104 || localY >= 104) {
            return 0; //Not within the local region
        }
        byte[][][] landscapeBytes = (byte[][][]) computeIfAbsent(cache, "LandscapeData",
            () -> OpenRegion.getLandscapeData(1)
        );
        int zidx;
        if (plane < 3 && (
            (
                landscapeBytes[1][localX][localY]
                    & Region.RenderFlags.LOWER_OBJECTS_TO_OVERRIDE_CLIPPING
            )
                == Region.RenderFlags.LOWER_OBJECTS_TO_OVERRIDE_CLIPPING
        )) {
            zidx = plane + 1;
        } else {
            zidx = plane;
        }
        int[][] planeHeights = (int[][]) computeIfAbsent(cache, "GroundHeightsFor" + zidx,
            () -> OpenRegion.getTileHeights(zidx)
        );
        double total = planeHeights[localX][localY] + planeHeights[localX + 1][localY]
            + planeHeights[localX][localY + 1] + planeHeights[localX + 1][localY + 1];
        return (int) (total / 4);
    }

    private static int getHeightOfSWCoordinate(int x, int y, int plane, Map<String, Object> cache) {
        int localX = x >> 7; //The macro local coordinate.
        int localY = y >> 7;
        if (localX < 0 || localY < 0 || localX >= 104 || localY >= 104) {
            return 0; //Not within the local region
        }
        byte[][][] landscapeBytes = (byte[][][]) computeIfAbsent(cache, "LandscapeData",
            () -> OpenRegion.getLandscapeData(1)
        );
        int zidx;
        if (plane < 3 && (
            (
                landscapeBytes[1][localX][localY]
                    & Region.RenderFlags.LOWER_OBJECTS_TO_OVERRIDE_CLIPPING
            )
                == Region.RenderFlags.LOWER_OBJECTS_TO_OVERRIDE_CLIPPING
        )) {
            zidx = plane + 1;
        } else {
            zidx = plane;
        }
        int[][] planeHeights = (int[][]) computeIfAbsent(cache, "GroundHeightsFor" + zidx,
            () -> OpenRegion.getTileHeights(zidx)
        );
        return planeHeights[localX][localY];
    }

    @SneakyThrows(Exception.class)
    private static Object computeIfAbsent(
        Map<String, Object> map, String key,
        Callable<Object> function
    ) {
        Object value = map.get(key);
        if (value == null) {
            map.put(key, value = function.call());
        }
        return value;
    }

    private static boolean prepareCache(Map<String, Object> cache) {
        if (!cache.containsKey("LocalPosition")) {
            if (!cache.containsKey("LocalPlayer")) {
                Player local = Players.getLocal();
                if (local != null) {
                    cache.put("LocalPlayer", local);
                } else {
                    return false;
                }
            }
            Coordinate localPos = ((Player) cache.get("LocalPlayer")).getPosition(
                (Coordinate) cache.get("RegionBase"));
            if (localPos != null) {
                cache.put("LocalPosition", localPos);
            } else {
                return false;
            }
        }
        if (!cache.containsKey("MinimapBounds")) {
            InterfaceComponent component = getMinimap();
            if (component != null) {
                Rectangle bounds = component.getBounds();
                if (bounds != null) {
                    cache.put("MinimapBounds", bounds);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
        return true;
    }

    private static Shape dynamicViewport() {
        final var results = new ArrayList<Shape>();
        if (OptionsTab.isUsingSidePanels()) {
            exclude(results, Interfaces.getAt(164, 90)); //minimap
            exclude(results, Interfaces.getAt(164, 91)); //chat
            exclude(results, Interfaces.getAt(164, 92)); //rightMenuButtons
            exclude(results, Interfaces.getAt(164, 93)); //leftMenuButtons
            exclude(results, Interfaces.getAt(164, 94)); //menu
        } else {
            exclude(results, Interfaces.getAt(161, 93)); //minimap
            exclude(results, Interfaces.getAt(161, 94)); //chat
            exclude(results, Interfaces.getAt(161, 95)); //menu
        }

        final var area = new Area(Screen.getBounds());
        for (var exclusion : results) {
            area.subtract(new Area(exclusion));
        }
        return area;
    }

    private static void exclude(Collection<Shape> shapes, InterfaceComponent component) {
        Rectangle bounds;
        if (component == null || (bounds = component.getBounds()) == null) {
            return;
        }
        shapes.add(bounds);
    }
}
