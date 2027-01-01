package icu.takeneko.nekoplus.ui;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.sync.rpc.RPCEmitter;
import com.lowdragmc.lowdraglib2.gui.sync.rpc.RPCEventBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Tab;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TabView;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import dev.vfyjxf.taffy.style.AlignItems;
import icu.takeneko.nekoplus.block.tile.GenericNetworkingPoleBlockEntity;
import icu.takeneko.nekoplus.block.tile.GenericNetworkingPoleBlockEntity.PowerRange;
import icu.takeneko.nekoplus.foundation.ui.NPUI;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;

public class GenericNetworkingPoleUI extends NPUI<GenericNetworkingPoleBlockEntity> {
    public GenericNetworkingPoleUI(GenericNetworkingPoleBlockEntity blockEntity) {
        super(blockEntity, Component.translatable("block.nekoplus.generic_networking_pole"));
        layout(l -> l.widthPercent(80).heightPercent(90));
        addTitle();
        addChild(new TabView()
            .tabContentContainer(panel ->
                panel.style(s -> s.background(NPGuiResources.UI_BACKGROUND_FLAT))
            )
            .addTab(new Tab().setText(Component.translatable("ui.generic_networking_pole.power")), powerSettings())
            .addTab(new Tab().setText(Component.translatable("ui.generic_networking_pole.network")), networkSettings())
            .layout(l -> l.flexGrow(1)));
    }

    private UIElement powerSettings() {
        UIElement topLeft = rangeSettings();
        UIElement topRight = div().layout(l -> l.flexGrow(1));
        UIElement bottom = div().layout(l -> l.flexGrow(1));
        return column(
            row(topLeft, topRight).layout(l -> l.flexShrink(0)),
            bottom
        ).layout(l -> l.flexGrow(1).minHeight(0));
    }

    private UIElement rangeSettings() {
        UIElement labels = column(
            div().layout(l -> l.height(9)),
            translatableText("ui.generic_networking_pole.radius"),
            translatableText("ui.generic_networking_pole.offset")
        ).layout(l -> l.gapAll(3));

        return column(
            translatableText("ui.generic_networking_pole.range"),
            row(
                labels,
                axisSettings(Axis.X),
                axisSettings(Axis.Y),
                axisSettings(Axis.Z)
            ).layout(l -> l.gapAll(5))
        ).layout(l -> l
            .paddingAll(4)
            .gapAll(4)
            .widthMaxContent()
            .alignSelf(AlignItems.FLEX_START)
            .flexShrink(0)
        ).style(s -> s.background(NPGuiResources.UI_BACKGROUND_FLAT));
    }

    private UIElement axisSettings(Axis axis) {
        return column(
            new TextElement().setText(Component.literal(axis.name())),
            stepper(
                () -> blockEntity.getPowerRange().size().get(axis) / 2.0,
                halfSteps -> {
                    PowerRange range = blockEntity.getPowerRange();
                    blockEntity.setPowerRange(range.offset(), range.size().relative(axis, halfSteps));
                }
            ),
            stepper(
                () -> blockEntity.getPowerRange().offset().get(axis),
                halfSteps -> {
                    PowerRange range = blockEntity.getPowerRange();
                    double offset = range.offset().get(axis) + halfSteps / 2.0;
                    blockEntity.setPowerRange(range.offset().with(axis, offset), range.size());
                }
            )
        ).layout(l -> l.alignItems(AlignItems.CENTER).gapAll(3));
    }

    private UIElement stepper(DoubleSupplier value, IntConsumer adjust) {
        Label label = new Label();
        label.textStyle(s -> s
            .textAlignHorizontal(Horizontal.CENTER)
            .adaptiveWidth(false)
            .textColor(-1)
            .textShadow(true)
        );
        label.layout(l -> l.width(30));
        label.bind(
            DataBindingBuilder.componentS2C(() -> Component.literal(Double.toString(value.getAsDouble()))).build()
        );
        RPCEmitter change = label.addRPCEvent(RPCEventBuilder.simple(
            Boolean.class,
            Boolean.class,
            Boolean.class,
            (increase, ctrl, shift) -> {
                int halfSteps = shift ? PowerRange.maxSize() * 2 : ctrl ? 4 : 1;
                adjust.accept(increase ? halfSteps : -halfSteps);
            }
        ));
        label.addEventListener(UIEvents.MOUSE_WHEEL, event -> {
            if (event.deltaY == 0) {
                return;
            }
            change.send(event.deltaY > 0, event.isCtrlDown(), event.isShiftDown());
            event.stopPropagation();
        });
        return row(
            stepButton(false, change),
            label,
            stepButton(true, change)
        ).layout(l -> l.alignItems(AlignItems.CENTER));
    }

    private Button stepButton(boolean increase, RPCEmitter change) {
        Button button = new Button().noText();
        button.setOnClick(event -> change.send(increase, event.isCtrlDown(), event.isShiftDown()));
        button.buttonStyle(s -> s
            .baseTexture(increase ? NPGuiResources.ADD_BUTTON : NPGuiResources.MINUS_BUTTON)
            .hoverTexture(increase ? NPGuiResources.ADD_BUTTON_HOVERED : NPGuiResources.MINUS_BUTTON_HOVERED)
            .pressedTexture(increase ? NPGuiResources.ADD_BUTTON_PRESSED : NPGuiResources.MINUS_BUTTON_PRESSED)
        );
        button.layout(l -> l.width(10).height(10).paddingAll(0));
        return button;
    }

    private UIElement networkSettings() {
        return div();
    }
}
