package icu.takeneko.nekoplus.mixin.anvilcraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.client.selection.ModelBlockSelection;
import icu.takeneko.nekoplus.NekoPlus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelBlockSelection.class)
public abstract class ModelBlockSelectionMixin {
    @WrapOperation(
        method = {
            "highlight(Lnet/neoforged/neoforge/client/event/RenderHighlightEvent$Block;)V",
            "reload(Lnet/neoforged/neoforge/client/event/ModelEvent$BakingCompleted;)V"
        },
        at = @At(value = "INVOKE", target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z")
    )
    private static boolean highlightNekoPlusBlocks(String expected, Object namespace, Operation<Boolean> original) {
        return original.call(expected, namespace)
            || (AnvilCraft.MOD_ID.equals(expected) && NekoPlus.MODID.equals(namespace));
    }
}
