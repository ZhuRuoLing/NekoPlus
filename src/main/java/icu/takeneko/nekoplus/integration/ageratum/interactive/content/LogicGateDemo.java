package icu.takeneko.nekoplus.integration.ageratum.interactive.content;

import com.lowdragmc.lowdraglib2.gui.ui.data.Tooltips;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextArea;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextElement;
import icu.takeneko.nekoplus.content.tile.logic.fpg.EvaluationCache;
import icu.takeneko.nekoplus.content.tile.logic.fpg.expression.EvaluationException;
import icu.takeneko.nekoplus.content.tile.logic.fpg.expression.ExpEvaluationContext;
import icu.takeneko.nekoplus.content.tile.logic.fpg.expression.ExpExpressionParser;
import icu.takeneko.nekoplus.content.tile.logic.fpg.expression.ExpParser;
import icu.takeneko.nekoplus.content.tile.logic.fpg.expression.ast.AstNode;
import icu.takeneko.nekoplus.integration.ageratum.interactive.InteractiveContentBehavior;
import icu.takeneko.nekoplus.ui.NPGuiResources;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class LogicGateDemo extends InteractiveContentBehavior {
    private static final List<String> INPUTS = List.of("r", "g", "b");

    private final ExpEvaluationContext inputs = new ExpEvaluationContext();
    private @Nullable EvaluationCache program;

    @Override
    public void onMount() {
        TextArea editor = selectElement("program", TextArea.class).orElseThrow();
        NPGuiResources.setupLogicGateEditor(editor);
        TextElement output = selectElement("output", TextElement.class).orElseThrow();
        String[] example = editor.getValue();
        for (String pin : INPUTS) {
            Button button = selectElement(pin, Button.class).orElseThrow();
            button.setOnClick(ignored -> {
                setInput(button, pin, !inputs.get(pin));
                updateOutput(output);
            });
        }
        editor.registerValueListener(lines -> updateProgram(editor, output, lines));
        selectElement("reset", Button.class).orElseThrow().setOnClick(ignored -> {
            editor.setValue(example, false);
            reset(editor, output);
        });
        reset(editor, output);
    }

    private void reset(TextArea editor, TextElement output) {
        for (String pin : INPUTS) {
            Button button = selectElement(pin, Button.class).orElseThrow();
            setInput(button, pin, button.hasClass("initially-on"));
        }
        updateProgram(editor, output, editor.getValue());
    }

    private void setInput(Button button, String pin, boolean active) {
        inputs.put(pin, active);
        button.setText(Component.literal(pin + (active ? " = 15" : " = 0")));
    }

    private void updateProgram(TextArea editor, TextElement output, String[] lines) {
        Component error = compile(lines);
        editor.style(style -> {
            if (error == null) {
                style.tooltips(Tooltips.empty());
            } else {
                style.tooltips(error);
            }
        });
        updateOutput(output);
    }

    private @Nullable Component compile(String[] lines) {
        program = null;
        try {
            List<AstNode> expressions = String.join("\n", lines).stripTrailing().lines()
                .map(ExpExpressionParser::parse).toList();
            EvaluationCache cache = new EvaluationCache();
            cache.rebuild(inputs, expressions, "w");
            program = cache;
            return null;
        } catch (ExpParser.ParseException e) {
            return e.getFormattedMessage();
        } catch (EvaluationException e) {
            return e.getPrettyMessage();
        }
    }

    private void updateOutput(TextElement output) {
        if (program == null) {
            output.setText(Component.literal("w = ?").withStyle(ChatFormatting.RED));
            return;
        }
        boolean active = program.getResult(inputs);
        output.setText(Component.literal(active ? "w = true   (15)" : "w = false   (0)"));
    }
}
