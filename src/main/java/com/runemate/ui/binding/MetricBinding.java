package com.runemate.ui.binding;

import java.text.*;
import javafx.beans.binding.*;
import javafx.collections.*;

public class MetricBinding extends StringBinding {

    private final NumberFormat format;
    private final NumberExpression expression;

    public MetricBinding(final NumberExpression expression) {
        this(expression, 0);
    }

    public MetricBinding(final NumberExpression expression, final int decimalPlaces) {
        this.expression = expression;
        super.bind(expression);
        format = NumberFormat.getNumberInstance();
        format.setMaximumFractionDigits(decimalPlaces);
    }

    @Override
    protected String computeValue() {
        if (format.getMaximumFractionDigits() > 0) {
            return format.format(expression.doubleValue());
        }
        return format.format(expression.longValue());
    }

    @Override
    public void dispose() {
        super.unbind(expression);
    }

    @Override
    public ObservableList<?> getDependencies() {
        return FXCollections.singletonObservableList(expression);
    }

//    private static final char[] magnitudes = new char[] { 'k', 'M', 'G', 'T', 'P', 'E' };
//    private static String format(long value) {
//        if (value == 0) {
//            return "0";
//        }
//        if (value <= -9200000000000000000L) {
//            return "-9.2E";
//        }
//        final var prefix = value >= 0 ? "" : "-";
//        var number = Math.abs(value);
//        if (number < 1000) {
//            return prefix + number;
//        }
//
//        var i = 0;
//        while (true) {
//            if (number < 10_000 && number % 1000 >= 100) {
//                return prefix + (number / 1000) + "." + ((number % 1000) / 100) + magnitudes[i];
//            }
//            number /= 1000;
//            if (number < 1000) {
//                return prefix + number + magnitudes[i];
//            }
//            i++;
//        }
//    }

}
