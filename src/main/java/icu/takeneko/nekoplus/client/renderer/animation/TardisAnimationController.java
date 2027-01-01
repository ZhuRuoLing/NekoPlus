package icu.takeneko.nekoplus.client.renderer.animation;

import icu.takeneko.nekoplus.block.tile.TardisBlockEntity;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

public class TardisAnimationController extends AnimationController<TardisBlockEntity> {
    public static final RawAnimation ROTATING = RawAnimation.begin()
        .thenLoop("nekoplus:animation.tardis.rotating1");

    public static final RawAnimation WAVING = RawAnimation.begin()
        .thenLoop("nekoplus:animation.tardis.waving");

    private RawAnimation animation;

    public TardisAnimationController(
        TardisBlockEntity animatable,
        String name,
        AnimationStateHandler<TardisBlockEntity> handler
    ) {
        super(animatable, name, handler);
    }

    public static TardisAnimationController createForAnimation(
        TardisBlockEntity animatable,
        String name,
        RawAnimation rawAnimation
    ) {
        TardisAnimationController controller = new TardisAnimationController(
            animatable,
            name,
            TardisAnimationController::handle
        );
        controller.animation = rawAnimation;
        return controller;
    }

    private static PlayState handle(AnimationState<TardisBlockEntity> event) {
        if (event.getController() instanceof TardisAnimationController controller) {
            if (event.getAnimatable().isAnimating()) {
                return event.setAndContinue(controller.animation);
            }
            event.getController().forceAnimationReset();
            return PlayState.STOP;
        }
        return PlayState.STOP;
    }
}
