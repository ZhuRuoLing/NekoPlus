package icu.takeneko.nekoplus.integration.ageratum.interactive.content;

import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.TextElement;
import icu.takeneko.nekoplus.integration.ageratum.interactive.InteractiveContentBehavior;
import net.minecraft.network.chat.Component;

public class InteractiveDemo extends InteractiveContentBehavior {
    private int count;

    @Override
    public void onMount() {
        TextElement countLabel = this.selectElement("count", TextElement.class).orElseThrow();
        Button incrementButton = this.selectElement("increment", Button.class).orElseThrow();

        countLabel.setText(Component.literal(Integer.toString(this.count)));
        incrementButton.setOnClick(_ -> countLabel.setText(Component.literal(Integer.toString(++this.count))));
    }
}
