package com.runemate.ui;

import com.runemate.game.api.client.embeddable.*;
import com.runemate.game.api.script.framework.*;
import com.runemate.ui.control.*;
import com.runemate.ui.setting.annotation.*;
import java.io.*;
import java.net.*;
import java.util.*;
import javafx.beans.property.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import lombok.*;

public class DefaultUI implements EmbeddableUI {

    private final AbstractBot bot;
    private final ObjectProperty<ControlPanel> controlPanelProperty;

    public DefaultUI(@NonNull final AbstractBot bot) {
        this.bot = bot;
        this.controlPanelProperty = new SimpleObjectProperty<>(new ControlPanel());
    }

    private boolean hasSettings() {
        //Might be unnecessary if we only initialize the Default UI (elsewhere) when the class has this annotation
        final var dui = bot.getClass().getAnnotation(DefaultUserInterface.class);
        if (dui == null) {
            throw new IllegalStateException("Using DefaultUI but bot class is not annotated with @" + DefaultUserInterface.class);
        }

        return dui.settings() != null;
    }

    @Override
    public ObjectProperty<? extends Node> botInterfaceProperty() {
        return controlPanelProperty;
    }

    @SneakyThrows(IOException.class)
    private static Node load(Object controller, String path) {
        final var loader = new FXMLLoader(DefaultUI.class.getResource(path));
        loader.setRoot(controller);
        loader.setController(controller);
        return loader.load();
    }

    private class ControlPanel extends VBox implements Initializable {

        @FXML
        private VBox contentContainer;

        @FXML
        private Text runtimeText;

        @FXML
        private Text statusText;

        private ControlPanel() {
            load(this, "/fxml/default_ui.fxml");
        }

        @Override
        public void initialize(final URL url, final ResourceBundle resourceBundle) {

            if (hasSettings()) {
                contentContainer.getChildren().add(new SettingsPane(bot));
            }

            //TODO Add SkillPane
            //TODO Add LootPane
        }
    }
}
