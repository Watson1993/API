package com.runemate.ui.control;

import com.runemate.game.api.hybrid.local.*;
import com.runemate.game.api.script.framework.*;
import com.runemate.ui.*;
import com.runemate.ui.tracker.*;
import javafx.application.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import lombok.*;
import lombok.experimental.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SkillsPane extends TitledPane {

    DefaultUI ui;
    AbstractBot bot;
    SkillTracker tracker;
    FlowPane container;

    public SkillsPane(@NonNull DefaultUI ui) {
        this.ui = ui;
        this.bot = ui.bot();
        this.tracker = new SkillTracker(bot);

        bot.getEventDispatcher().addListener(tracker);

        container = new FlowPane();
        container.setHgap(12);
        container.setVgap(12);
        container.setPadding(new Insets(12));

        setText("Skills");
        setContent(container);

        tracker.getSkills().addListener((MapChangeListener<Skill, SkillTracker.Individual>) change -> {
            final var added = change.wasAdded() ? change.getValueAdded() : null;
            if (added != null) {
                trackSkill(added);
            }
        });
    }

    private void trackSkill(@NonNull SkillTracker.Individual tracker) {
        Platform.runLater(() -> {
            ui.bot().getLogger().info("[SkillTracker] Adding tracker for " + tracker.getSkill().name());
            container.getChildren().add(new SkillControl(ui, tracker));
        });
    }
}
