package com.runemate.ui.control;

import com.runemate.game.internal.*;
import com.runemate.ui.*;
import com.runemate.ui.binding.*;
import com.runemate.ui.setting.*;
import com.runemate.ui.setting.annotation.*;
import java.net.*;
import java.util.*;
import javafx.animation.*;
import javafx.application.*;
import javafx.fxml.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import lombok.*;

@InternalAPI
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

        runtimeText.textProperty().bind(new TimestampBinding(parent.runtimeProperty()));

        final var settings = (SettingsManager) parent.bot().getConfiguration().get(SettingsManager.CONFIG_KEY);
        if (settings.hasSettings()) {
            contentContainer.getChildren().add(new SettingsPane(settings));
            setStatusText("Waiting for settings...");
        } else {
            setStatusText("Starting...");
        }

        contentContainer.getChildren().add(new SkillsPane(parent));
        contentContainer.getChildren().add(new LootPane(parent));
    }

    public void setStatusText(@NonNull String status) {
        Platform.runLater(() -> statusText.setText(status));
    }
}
