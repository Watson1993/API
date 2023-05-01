package com.runemate.game.api.hybrid.input.direct;

import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.entities.details.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import java.util.regex.*;
import lombok.*;
import lombok.extern.log4j.*;

@Builder
@ToString
@Log4j2
@Getter
public class MenuAction {

    @Builder.Default
    private final String option = "Automated";
    @Builder.Default
    private final String target = "";
    private final int identifier;
    private final int param0;
    private final int param1;
    private final int opcode;
    @Builder.Default
    private int itemId = -1;
    @Builder.Default
    private Interactable entity = null;


    public static MenuAction forInterfaceComponent(InterfaceComponent component, int action) {
        return MenuAction.builder()
            .identifier(MenuOpcode.getComponentMenuIdentifier(component, action))
            .opcode(MenuOpcode.getComponentOpcode(component))
            .param0(component.getParentComponent() == null ? -1 : component.getIndex())
            .param1(component.getId())
            .itemId(-1)
            .entity(component)
            .build();
    }

    public static MenuAction forInterfaceComponent(InterfaceComponent component, int action, MenuOpcode opcode) {
        return MenuAction.builder()
            .identifier(MenuOpcode.getComponentMenuIdentifier(component, action))
            .opcode(opcode.getId())
            .param0(component.getParentComponent() == null ? -1 : component.getIndex())
            .param1(component.getId())
            .itemId(-1)
            .entity(component)
            .build();
    }

    public static MenuAction forInterfaceComponent(InterfaceComponent component, String action) {
        return MenuAction.builder()
            .identifier(MenuOpcode.getComponentMenuIdentifier(component, action))
            .opcode(MenuOpcode.getComponentOpcode(component))
            .param0(component.getParentComponent() == null ? -1 : component.getIndex())
            .param1(component.getId())
            .itemId(-1)
            .entity(component)
            .build();
    }

    public static MenuAction forInterfaceComponent(InterfaceComponent component, Pattern action) {
        return MenuAction.builder()
            .identifier(MenuOpcode.getComponentMenuIdentifier(component, action))
            .opcode(MenuOpcode.getComponentOpcode(component))
            .param0(component.getParentComponent() == null ? -1 : component.getIndex())
            .param1(component.getId())
            .itemId(-1)
            .entity(component)
            .build();
    }

    public static MenuAction forPlayer(Player component, int action) {
        final var index = OpenPlayer.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(MenuOpcode.getPlayerOpcode(action))
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forPlayer(Player component, MenuOpcode opcode) {
        final var index = OpenPlayer.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(opcode.getId())
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forPlayer(Player component, String action) {
        final var index = OpenPlayer.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(MenuOpcode.getPlayerOpcode(action))
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forPlayer(Player component, Pattern action) {
        final var index = OpenPlayer.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(MenuOpcode.getPlayerOpcode(action))
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forNpc(Npc component, int action) {
        final var index = OpenNpc.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(MenuOpcode.getNpcOpcode(action))
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forNpc(Npc component, MenuOpcode opcode) {
        final var index = OpenNpc.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(opcode.getId())
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forNpc(Npc component, String action) {
        final var index = OpenNpc.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(MenuOpcode.getNpcOpcode(component, action))
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forNpc(Npc component, Pattern action) {
        final var index = OpenNpc.indexOf(((Entity) component).uid);
        if (index == -1) {
            return null;
        }
        return MenuAction.builder()
            .identifier(index)
            .opcode(MenuOpcode.getNpcOpcode(component, action))
            .param0(0)
            .param1(0)
            .entity(component)
            .build();
    }

    public static MenuAction forGameObject(GameObject component, MenuOpcode opcode) {
        final var area = component.getArea();
        if (area == null) {
            return null;
        }
        final var position = area.getBottomLeft();
        final var offset = position.offset();
        return MenuAction.builder()
            .identifier(component.getId())
            .opcode(opcode.getId())
            .param0(offset.getX())
            .param1(offset.getY())
            .entity(component)
            .build();
    }

    public static MenuAction forGameObject(GameObject component, int action) {
        return forGameObject(component, MenuOpcode.of(MenuOpcode.getGameObjectOpcode(action)));
    }

    public static MenuAction forGameObject(GameObject component, String action) {
        return forGameObject(component, MenuOpcode.getGameObjectOpcode(component, action));
    }

    public static MenuAction forGameObject(GameObject component, Pattern action) {
        return forGameObject(component, MenuOpcode.getGameObjectOpcode(component, action));
    }

    public static MenuAction forGroundItem(GroundItem component, MenuOpcode opcode) {
        final var position = component.getPosition();
        if (position == null) {
            return null;
        }
        final var offset = position.offset();
        return MenuAction.builder()
            .identifier(component.getId())
            .opcode(opcode.getId())
            .param0(offset.getX())
            .param1(offset.getY())
            .entity(component)
            .build();
    }

    public static MenuAction forGroundItem(GroundItem component, int action) {
        return forGroundItem(component, MenuOpcode.of(MenuOpcode.getGroundItemOpcode(action)));
    }

    public static MenuAction forGroundItem(GroundItem component, String action) {
        return forGroundItem(component, MenuOpcode.getGroundItemOpcode(component, action));
    }

    public static MenuAction forGroundItem(GroundItem component, Pattern action) {
        return forGroundItem(component, MenuOpcode.getGroundItemOpcode(component, action));
    }

    public static MenuAction forSpriteItem(SpriteItem item, int action) {
        final InterfaceComponent component = getSpriteItemComponent(item);
        if (component == null) {
            return null;
        }
        return MenuAction.builder()
            .identifier(action == 0 ? 0 : action + 1)
            .opcode(MenuOpcode.getItemOpcode(component, action))
            .param0(item.getIndex())
            .param1(component.getId())
            .itemId(item.getId())
            .entity(item)
            .build();
    }

    public static MenuAction forSpriteItem(SpriteItem item, String action) {
        final InterfaceComponent component = getSpriteItemComponent(item);
        if (component == null) {
            return null;
        }
        final var index = MenuOpcode.getItemActionIndex(component, action);
        return MenuAction.builder()
            .identifier(index == 0 ? 0 : index + 1)
            .opcode(MenuOpcode.getItemOpcode(component, index))
            .param0(item.getIndex())
            .param1(component.getId())
            .itemId(item.getId())
            .entity(item)
            .build();
    }

    public static MenuAction forSpriteItem(SpriteItem item, Pattern action) {
        final InterfaceComponent component = getSpriteItemComponent(item);
        if (component == null) {
            return null;
        }
        final var index = MenuOpcode.getItemActionIndex(component, action);
        return MenuAction.builder()
            .identifier(index == 0 ? 0 : index + 1)
            .opcode(MenuOpcode.getItemOpcode(component, index))
            .param0(item.getIndex())
            .param1(component.getId())
            .itemId(item.getId())
            .entity(item)
            .build();
    }

    public static InterfaceComponent getSpriteItemComponent(SpriteItem item) {
        //TODO other origin implementations
        switch (item.getOrigin()) {
            case INVENTORY:
                return Interfaces.getAt(149, 0, item.getIndex());
            default:
                return null;
        }
    }

}
