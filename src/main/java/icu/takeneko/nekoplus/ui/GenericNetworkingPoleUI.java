package icu.takeneko.nekoplus.ui;

import com.lowdragmc.lowdraglib2.gui.ui.elements.TextElement;
import icu.takeneko.nekoplus.block.tile.GenericNetworkingPoleBlockEntity;
import icu.takeneko.nekoplus.foundation.ui.NPUI;
import net.minecraft.network.chat.Component;

public class GenericNetworkingPoleUI extends NPUI<GenericNetworkingPoleBlockEntity> {
    public GenericNetworkingPoleUI(GenericNetworkingPoleBlockEntity blockEntity) {
        super(blockEntity, Component.translatable("block.nekoplus.generic_networking_pole"));
        addTitle();
        addChild(new TextElement().setText(Component.translatable("ui.generic_networking_pole.wip")));
    }
}
