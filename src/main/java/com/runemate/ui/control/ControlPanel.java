package com.runemate.ui.control;

import com.runemate.ui.*;
import com.runemate.ui.binding.*;
import com.runemate.ui.setting.annotation.*;
import java.net.*;
import java.util.*;
import javafx.animation.*;
import javafx.application.*;
import javafx.fxml.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import lombok.*;

public class ControlPanel extends VBox implements Initializable {

    private final DefaultUI parent;

    @FXML
    private VBox contentContainer;

    @FXML
    private Text runtimeText;

    @FXML
    private Text statusText;

    public ControlPanel(final DefaultUI ui) {
        this.parent = ui;
        FXUtil.loadFxml(this, "/fxml/control_panel.fxml");
    }

    @Override
    public void initialize(final URL url, final ResourceBundle resourceBundle) {
        setFillWidth(true);
        setMaxWidth(Double.MAX_VALUE);

        parent.runtime().start();
        runtimeText.textProperty().bind(new TimestampBinding(parent.runtimeProperty()));

        if (hasSettings()) {
            contentContainer.getChildren().add(new SettingsPane(parent.bot()));
        }

        contentContainer.getChildren().add(new SkillsPane(parent));
        //TODO Add LootPane
    }

    private boolean hasSettings() {
        //Might be unnecessary if we only initialize the Default UI (elsewhere) when the class has this annotation
        final var dui = parent.bot().getClass().getAnnotation(DefaultUserInterface.class);
        if (dui == null) {
            throw new IllegalStateException("Using DefaultUI but bot class is not annotated with @" + DefaultUserInterface.class);
        }

        return dui.settings() != null;
    }

    public void setStatusText(@NonNull String status) {
        Platform.runLater(() -> statusText.setText(status));
    }
}
