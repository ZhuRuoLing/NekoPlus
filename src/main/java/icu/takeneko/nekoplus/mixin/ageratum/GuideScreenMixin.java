package icu.takeneko.nekoplus.mixin.ageratum;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUIWidget;
import com.mojang.blaze3d.platform.InputConstants;
import dev.anvilcraft.resource.ageratum.client.feat.markdown.component.MDComponent;
import icu.takeneko.nekoplus.integration.ageratum.component.MDInteractiveContentComponent;
import icu.takeneko.nekoplus.integration.ageratum.interactive.GuideInteractiveContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "dev.anvilcraft.resource.ageratum.client.gui.GuideScreen", remap = false)
abstract class GuideScreenMixin extends Screen {
    protected GuideScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    @Final
    protected List<MDComponent> parsedComponents;

    @Shadow
    protected @Nullable MDComponent activeMouseComponent;

    @Shadow
    protected int activeMouseButton;

    @Shadow
    public abstract int getContentHeight();

    @Shadow
    public abstract double getScale();

    @Shadow
    private boolean mouseInContentRange(double x, double y) {
        throw new AssertionError();
    }

    @Unique
    private final GuideInteractiveContent nekoPlus$interactive = new GuideInteractiveContent();

    @Inject(method = "init", at = @At("HEAD"))
    private void nekoPlus$reconcileInteractiveContent(CallbackInfo ci) {
        if (this.activeMouseComponent instanceof MDInteractiveContentComponent) {
            this.activeMouseComponent = null;
            this.activeMouseButton = -1;
        }
        this.nekoPlus$interactive.rebuild(this.parsedComponents);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void nekoPlus$removeInteractiveContent(CallbackInfo ci) {
        this.nekoPlus$interactive.remove();
    }

    @WrapOperation(
        method = {
            "updateScrollBounds",
            "extractContentRenderState",
            "reflowPreferences",
            "tryScrollToAnchor",
            "getComponentHitAtContentPosition",
            "getComponentMousePosition"
        },
        at = @At(value = "INVOKE", target = "Ldev/anvilcraft/resource/ageratum/client/feat/markdown/component/MDComponent;getHeight(Lnet/minecraft/client/Minecraft;II)I")
    )
    private int nekoPlus$measureInteractiveContent(MDComponent component, Minecraft minecraft, int maxX, int maxY, Operation<Integer> original) {
        if (!(component instanceof MDInteractiveContentComponent)) return original.call(component, minecraft, maxX, maxY);
        return this.nekoPlus$interactive.bind(this.getContentHeight(), null).call(() -> original.call(component, minecraft, maxX, maxY));
    }

    @WrapMethod(method = "extractContentRenderState")
    private void nekoPlus$renderInteractiveContent(GuiGraphicsExtractor graphics, float partialTick, int x, int y, Operation<Void> original) {
        this.nekoPlus$interactive.bind(this.getContentHeight(), null).run(() -> original.call(graphics, partialTick, x, y));
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void nekoPlus$keyPressedInteractiveContent(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        ModularUIWidget listener = this.nekoPlus$interactive.keyboardListener();
        if (listener == null) return;
        if (event.key() == InputConstants.KEY_ESCAPE) {
            this.nekoPlus$interactive.clearKeyboardFocus();
            cir.setReturnValue(true);
        } else if (listener.keyPressed(event)) {
            cir.setReturnValue(true);
        }
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        ModularUIWidget listener = this.nekoPlus$interactive.keyboardListener();
        return (listener != null && listener.keyReleased(event)) || super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        ModularUIWidget listener = this.nekoPlus$interactive.keyboardListener();
        return (listener != null && listener.charTyped(event)) || super.charTyped(event);
    }

    @Override
    public boolean preeditUpdated(@Nullable PreeditEvent event) {
        ModularUIWidget listener = this.nekoPlus$interactive.keyboardListener();
        return (listener != null && listener.preeditUpdated(event)) || super.preeditUpdated(event);
    }

    @Override
    public boolean isInputCaptured() {
        ModularUIWidget listener = this.nekoPlus$interactive.keyboardListener();
        return (listener != null && listener.capturesInput()) || super.isInputCaptured();
    }

    @WrapMethod(method = "mouseClicked")
    private boolean nekoPlus$clickInteractiveContent(MouseButtonEvent event, boolean doubleClick, Operation<Boolean> original) {
        return this.nekoPlus$bindPointer(event.x(), event.y(), event, doubleClick)
            .call(() -> this.nekoPlus$interactive.updateKeyboardFocus(() -> original.call(event, doubleClick)));
    }

    @WrapMethod(method = "mouseDragged")
    private boolean nekoPlus$dragInteractiveContent(MouseButtonEvent event, double dragX, double dragY, Operation<Boolean> original) {
        return this.nekoPlus$bindPointer(event.x(), event.y(), event, false).call(() -> original.call(event, dragX, dragY));
    }

    @WrapMethod(method = "mouseReleased")
    private boolean nekoPlus$releaseInteractiveContent(MouseButtonEvent event, Operation<Boolean> original) {
        return this.nekoPlus$bindPointer(event.x(), event.y(), event, false).call(() -> original.call(event));
    }

    @WrapMethod(method = "mouseScrolled(DDDDZZ)Z")
    private boolean nekoPlus$scrollInteractiveContent(
        double x, double y, double scrollX, double scrollY, boolean control, boolean shift, Operation<Boolean> original
    ) {
        return this.nekoPlus$bindPointer(x, y, null, false).call(() -> original.call(x, y, scrollX, scrollY, control, shift));
    }

    @Unique
    private ScopedValue.Carrier nekoPlus$bindPointer(double x, double y, @Nullable MouseButtonEvent event, boolean doubleClick) {
        double scale = this.getScale();
        boolean overContent = this.mouseInContentRange(x * scale, y * scale);
        return this.nekoPlus$interactive.bind(
            this.getContentHeight(), new GuideInteractiveContent.Pointer(x, y, scale, overContent, event, doubleClick)
        );
    }
}
