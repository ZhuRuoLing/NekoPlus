package icu.takeneko.nekoplus.integration.ageratum.interactive.content;

import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextElement;
import icu.takeneko.nekoplus.integration.ageratum.interactive.InteractiveContentBehavior;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CalculatorDemo extends InteractiveContentBehavior {
    private static final int MAX_DISPLAY_LENGTH = 12;
    private static final MathContext DISPLAY_PRECISION = new MathContext(10);

    private String entry = "0";
    private double accumulator;
    private @Nullable Operation pendingOperation;
    private boolean enteringNumber;
    private boolean error;

    @Override
    public void onMount() {
        TextElement display = this.selectElement("display", TextElement.class).orElseThrow();
        display.setText(Component.literal(this.entry));

        for (int i = 0; i <= 9; i++) {
            String digit = Integer.toString(i);
            this.bind(display, "digit-" + digit, () -> this.enterDigit(digit));
        }
        this.bind(display, "decimal", this::enterDecimal);
        this.bind(display, "clear", this::clear);
        this.bind(display, "add", () -> this.chooseOperation(Operation.ADD));
        this.bind(display, "subtract", () -> this.chooseOperation(Operation.SUBTRACT));
        this.bind(display, "multiply", () -> this.chooseOperation(Operation.MULTIPLY));
        this.bind(display, "divide", () -> this.chooseOperation(Operation.DIVIDE));
        this.bind(display, "equals", this::evaluate);
    }

    private void bind(TextElement display, String id, Runnable action) {
        Button button = this.selectElement(id, Button.class).orElseThrow();
        button.setOnClick(ignored -> {
            action.run();
            display.setText(Component.literal(this.entry));
        });
    }

    private void clear() {
        this.entry = "0";
        this.accumulator = 0;
        this.pendingOperation = null;
        this.enteringNumber = false;
        this.error = false;
    }

    private void beginEntry() {
        if (this.error) {
            this.clear();
        }
        if (!this.enteringNumber) {
            this.entry = "0";
            this.enteringNumber = true;
        }
    }

    private void enterDigit(String digit) {
        this.beginEntry();
        if (this.entry.equals("0")) {
            this.entry = digit;
        } else if (this.entry.length() < MAX_DISPLAY_LENGTH) {
            this.entry += digit;
        }
    }

    private void enterDecimal() {
        this.beginEntry();
        if (this.entry.length() < MAX_DISPLAY_LENGTH && !this.entry.contains(".")) {
            this.entry += ".";
        }
    }

    private void chooseOperation(Operation operation) {
        if (this.enteringNumber) {
            if (this.pendingOperation == null) {
                this.accumulator = Double.parseDouble(this.entry);
                this.enteringNumber = false;
            } else {
                this.evaluate();
            }
        }
        if (!this.error) {
            this.pendingOperation = operation;
        }
    }

    private void evaluate() {
        Operation operation = this.pendingOperation;
        if (operation == null || !this.enteringNumber) {
            return;
        }

        double right = Double.parseDouble(this.entry);
        this.accumulator = switch (operation) {
            case ADD -> this.accumulator + right;
            case SUBTRACT -> this.accumulator - right;
            case MULTIPLY -> this.accumulator * right;
            case DIVIDE -> this.accumulator / right;
        };
        this.pendingOperation = null;
        this.enteringNumber = false;
        this.error = !Double.isFinite(this.accumulator);
        this.entry = this.error ? "Error" : formatResult(this.accumulator);
    }

    private static String formatResult(double result) {
        BigDecimal rounded = BigDecimal.valueOf(result).round(DISPLAY_PRECISION).stripTrailingZeros();
        String decimal = rounded.toPlainString();
        if (decimal.length() <= MAX_DISPLAY_LENGTH) {
            return decimal;
        }
        return new DecimalFormat("0.######E0", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(rounded);
    }

    private enum Operation {
        ADD, SUBTRACT, MULTIPLY, DIVIDE
    }
}
