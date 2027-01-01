package icu.takeneko.nekoplus.client.renderer.animation;

import icu.takeneko.nekoplus.block.tile.StellarEngineBlockEntity;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

public class StellarEngineAnimationController extends AnimationController<StellarEngineBlockEntity> {

    public static final RawAnimation ANIM_CLOSED = RawAnimation.begin()
        .thenPlayAndHold("nekoplus:animation.stellar_engine.closed");
    public static final RawAnimation ANIM_OPEN = RawAnimation.begin()
        .thenPlay("nekoplus:animation.stellar_engine.open");
    public static final RawAnimation ANIM_CLOSE = RawAnimation.begin()
        .thenPlay("nekoplus:animation.stellar_engine.close");
    public static final RawAnimation ANIM_RING = RawAnimation.begin()
        .thenLoop("nekoplus:animation.stellar_engine.ring");
    public static final RawAnimation ANIM_SUN = RawAnimation.begin()
        .thenLoop("nekoplus:animation.stellar_engine.sun");

    public StellarEngineAnimationController(
        StellarEngineBlockEntity animatable,
        String name,
        AnimationStateHandler<StellarEngineBlockEntity> handler
    ) {
        super(animatable, name, handler);
    }

    public static StellarEngineAnimationController openCloseController(StellarEngineBlockEntity animatable) {
        return new StellarEngineAnimationController(
            animatable,
            "open_close",
            StellarEngineAnimationController::handleOpenCloseState
        );
    }

    public static StellarEngineAnimationController ringAnimation(StellarEngineBlockEntity animatable) {
        return new StellarEngineAnimationController(
            animatable,
            "ring",
            it -> StellarEngineAnimationController.handleOpened(it, ANIM_RING)
        );
    }

    public static StellarEngineAnimationController sunAnimation(StellarEngineBlockEntity animatable) {
        return new StellarEngineAnimationController(
            animatable,
            "sun",
            it -> StellarEngineAnimationController.handleOpened(it, ANIM_SUN)
        );
    }

    private static PlayState handleOpenCloseState(AnimationState<StellarEngineBlockEntity> event) {
        if (!(event.getController() instanceof StellarEngineAnimationController)) {
            return PlayState.CONTINUE;
        }
        StellarEngineBlockEntity blockEntity = event.getAnimatable();
        StellarEngineBlockEntity.EngineAnimationState state = blockEntity.getEngineAnimationState();

        return switch (state) {
            case CLOSED -> event.setAndContinue(ANIM_CLOSED);
            case OPENING -> event.setAndContinue(ANIM_OPEN);
            case CLOSING -> event.setAndContinue(ANIM_CLOSE);
            case OPENED -> PlayState.STOP;
        };
    }

    private static PlayState handleOpened(AnimationState<StellarEngineBlockEntity> event, RawAnimation animation) {
        if (!(event.getController() instanceof StellarEngineAnimationController)) {
            return PlayState.CONTINUE;
        }
        StellarEngineBlockEntity blockEntity = event.getAnimatable();
        StellarEngineBlockEntity.EngineAnimationState state = blockEntity.getEngineAnimationState();

        return switch (state) {
            case CLOSED -> {
                event.getController().forceAnimationReset();
                yield PlayState.STOP;
            }
            case OPENING, CLOSING, OPENED -> event.setAndContinue(animation);
        };
    }
}
