package com.runemate.ui.control.setting;

import com.runemate.ui.setting.descriptor.open.SettingsSectionDescriptor;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import lombok.Getter;

import java.util.stream.Collectors;

public class SectionPane extends TitledPane {

    @Getter
    private final int order;

    public SectionPane(Settings settings, SettingsSectionDescriptor section, boolean collapsible) {
        setMaxHeight(Integer.MAX_VALUE);
        setCollapsible(collapsible);
        setPadding(new Insets(4));
        getStyleClass().add("settings-section");
        managedProperty().bind(visibleProperty());

        if (section == null) { //"General" section
            setText("General");
            setExpanded(true);
            order = Integer.MIN_VALUE;
        } else { //Named section
            setText(section.title());
            setExpanded(!section.section().collapsed());
            order = section.order();
        }

        var grid = new GridPane();
        grid.setAlignment(Pos.CENTER_LEFT);
        grid.setGridLinesVisible(false);
        grid.setPadding(new Insets(4, 4, 4, 24));
        grid.setHgap(8);
        grid.setVgap(2);

        var textConstraints = new ColumnConstraints();
        textConstraints.setHalignment(HPos.RIGHT);
        textConstraints.setFillWidth(true);

        var valueConstraints = new ColumnConstraints();
        valueConstraints.setHalignment(HPos.LEFT);
        valueConstraints.setFillWidth(true);

        grid.getColumnConstraints().addAll(textConstraints, valueConstraints);
        setContent(grid);

        var values = settings.bySection(section);
        var hide = BooleanBinding.booleanExpression(new SimpleBooleanProperty(true));

        var entries = values.entrySet().stream().sorted(Settings.ordered()).collect(Collectors.toList());
        for (int row = 0; row < entries.size(); row++) {
            var entry = entries.get(row);
            var setting = entry.getKey();
            var control = entry.getValue();

            var label = new Label(setting.setting().title());
            label.visibleProperty().bind(control.visibleProperty());
            label.managedProperty().bind(label.visibleProperty());

            hide = Bindings.and(hide, control.visibleProperty().not());

            grid.add(label, 0, row);
            grid.add(control, 1, row);
        }

        visibleProperty().bind(hide.not());
    }
}
