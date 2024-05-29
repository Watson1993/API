package com.runemate.game.api.hybrid.util;

import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.location.navigation.web.*;
import com.runemate.game.api.script.framework.*;
import com.runemate.game.internal.exception.*;
import com.runemate.io.*;
import java.awt.image.*;
import java.io.*;
import java.net.*;
import java.nio.charset.*;
import java.util.*;
import javafx.scene.*;
import javax.imageio.*;

public final class Resources {

    @Deprecated
    public static URL getAsURL(String name) {
        AbstractBot script = Environment.getBot();
        if (script == null) {
            return null;
        }
        return script.getClass().getClassLoader().getResource(name);
    }

    /**
     * Attaches the provided {@code resource} the {@code parent}.
     * @param resource the resource path relative to the content root
     * @param parent the {@link Parent} component to add the stylesheet to
     * @param bot the running bot
     * @see Parent#getStylesheets()
     */
    public static void attachStyleSheet(String resource, Parent parent, AbstractBot bot) {
        if (bot == null || resource == null) {
            return;
        }

        if (isNotDeclared(resource, bot)) {
            throw new ResourceNotDeclaredException(String.format("Resource not declared in manifest: %s", resource));
        }

        ClassLoader loader = bot.getClass().getClassLoader();
        URL url = loader.getResource(resource);
        if (url == null) {
            return;
        }

        parent.getStylesheets().add(url.toExternalForm());
    }

    /**
     * @see #attachStyleSheet(String, Parent, AbstractBot)
     */
    public static void attachStyleSheet(String name, Parent parent) {
        attachStyleSheet(name, parent, Environment.getBot());
    }

    public static InputStream getAsStream(AbstractBot bot, String name) {
        if (bot == null || name == null) {
            return null;
        }

        if (isNotDeclared(name, bot)) {
            throw new ResourceNotDeclaredException(String.format("Resource not declared in manifest: %s", name));
        }

        ClassLoader loader = bot.getClass().getClassLoader();
        return loader.getResourceAsStream(name);
    }

    public static InputStream getAsStream(String name) {
        return getAsStream(Environment.getBot(), name);
    }

    public static byte[] getAsByteArray(AbstractBot bot, String name) throws IOException {
        InputStream stream = getAsStream(bot, name);
        if (stream == null) {
            return null;
        }

        try (IOTunnel tunnel = new IOTunnel(stream)) {
            return tunnel.readAsArray();
        }
    }

    public static byte[] getAsByteArray(String name) throws IOException {
        return getAsByteArray(Environment.getBot(), name);
    }

    public static String getAsString(AbstractBot bot, String name, Charset encoding) throws IOException {
        byte[] result = getAsByteArray(bot, name);
        if (result == null) {
            return null;
        }
        return new String(result, encoding);
    }

    public static String getAsString(String name, Charset encoding) throws IOException {
        return getAsString(Environment.getBot(), name, encoding);
    }

    public static BufferedImage getAsBufferedImage(AbstractBot bot, String name) throws IOException {
        InputStream stream = getAsStream(bot, name);
        if (stream == null) {
            return null;
        }
        return ImageIO.read(stream);
    }

    public static BufferedImage getAsBufferedImage(String name) throws IOException {
        return getAsBufferedImage(Environment.getBot(), name);
    }

    public static SerializableWeb getAsSerializedWeb(AbstractBot bot, String name)
        throws IOException, ClassNotFoundException {
        byte[] result = getAsByteArray(bot, name);
        if (result == null) {
            return null;
        }
        return SerializableWeb.deserialize(result);
    }

    public static SerializableWeb getAsSerializedWeb(String name)
        throws IOException, ClassNotFoundException {
        return getAsSerializedWeb(Environment.getBot(), name);
    }

    private static boolean isNotDeclared(String name, AbstractBot bot) {
        if (!Environment.isDevMode()) { //Assume it is declared if we're running from the store
            return false;
        }

        for (String declared : bot.getMetadata().getDeclaredResources()) {
            if (declared.equals(name)) {
                return false;
            }

            String file = Arrays.stream(name.split("/")).reduce((f, s) -> s).orElse(name);
            if (declared.endsWith("/") && (declared + file).equals(name)) { //is a folder
                return false;
            }
        }
        return true;
    }
}
