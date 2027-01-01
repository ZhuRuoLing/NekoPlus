package icu.takeneko.nekoplus.integration.jade.client;

import icu.takeneko.nekoplus.NekoPlus;
import icu.takeneko.nekoplus.integration.jade.OverclockableDataProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

public class OverclockableComponentProvider implements IBlockComponentProvider {
    public static final OverclockableComponentProvider INSTANCE = new OverclockableComponentProvider();

    @Override
    public ResourceLocation getUid() {
        return OverclockableDataProvider.ID;
    }

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        CompoundTag serverData = blockAccessor.getServerData();
        if (!serverData.contains("oc_enabled")) {
            return;
        }
        boolean ocEnabled = serverData.getBoolean("oc_enabled");
        boolean inOCState = serverData.getBoolean("is_overclocking");
        iTooltip.add(ocEnabled
            ? Component.translatable("tooltip.nekoplus.overclock.enabled")
            : Component.translatable("tooltip.nekoplus.overclock.disabled")
        );
        if (ocEnabled) {
            int ocCurrent = serverData.contains("overclock_current_ratio")
                ? serverData.getInt("overclock_current_ratio")
                : 1;
            int ocMax = serverData.contains("overclock_max_ratio")
                ? serverData.getInt("overclock_max_ratio")
                : 1;
            if (ocCurrent == 1 && !inOCState) {
                ocCurrent = 0;
            }
            float progress = ocMax > 0 ? Mth.clamp(ocCurrent / (float) ocMax, 0f, 1f) : 0f;
            IElementHelper helper = IElementHelper.get();
            iTooltip.add(
                helper.progress(
                    progress,
                    Component.translatable("tooltip.nekoplus.overclock.ratio", ocCurrent, ocMax),
                    helper.progressStyle()
                        .overlay(helper.sprite(NekoPlus.location("energy_progress"), 16, 16))
                        .textColor(-1),
                    BoxStyle.getNestedBox(),
                    true
                )
            );
        }
    }
}
