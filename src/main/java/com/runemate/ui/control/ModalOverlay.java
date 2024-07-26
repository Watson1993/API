package com.runemate.ui.control;

import java.net.*;
import java.util.*;
import javafx.event.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;

public class ModalOverlay extends VBox implements Initializable {

    private static final Effect BLUR_EFFECT = new GaussianBlur(5);

    protected final Node[] nodes;

    @FXML
    private VBox contentContainer;

    public ModalOverlay(Node... node) {
        this.nodes = node;
        FXUtil.loadFxml(this, "/fxml/modal_overlay.fxml");
    }

    @Override
    public void initialize(final URL url, final ResourceBundle resourceBundle) {
        parentProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue instanceof Pane) {
                ((Pane) newValue).getChildren().forEach(n -> {
                    if (!Objects.equals(n, this)) {
                        n.setEffect(BLUR_EFFECT);
                    }
                });
            }
        });
        contentContainer.getChildren().setAll(nodes);
    }

    @FXML
    protected void onCloseButtonClicked(final ActionEvent event) {
        close(event);
    }

    public void close(ActionEvent event) {
        if (getParent() instanceof Pane) {
            final Pane parent = (Pane) this.getParent();
            parent.getChildren().remove(this);
            parent.getChildren().forEach(n -> n.setEffect(null));
        }
    }
}
