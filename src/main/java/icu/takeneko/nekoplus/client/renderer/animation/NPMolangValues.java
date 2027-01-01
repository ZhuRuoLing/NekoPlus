package icu.takeneko.nekoplus.client.renderer.animation;

import dev.anvilcraft.lib.v2.util.ClientTickRecorder;
import icu.takeneko.nekoplus.block.tile.StellarEngineBlockEntity;
import icu.takeneko.nekoplus.block.tile.TardisBlockEntity;
import net.minecraft.client.Minecraft;
import software.bernie.geckolib.loading.math.MolangQueries;

public class NPMolangValues {
    public static void register() {
        MolangQueries.<StellarEngineBlockEntity>setActorVariable("stellar_engine.rotating_speed", ignored -> 1);
        MolangQueries.setActorVariable(
            "nekoplus_globals.anim_time",
            ignored -> (ClientTickRecorder.getTicks()
                + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) / 20f
        );

        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.rotating_speed", ignored -> 1);
        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.floating.delta_height", ignored -> 4);
        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.floating.min_height", ignored -> 4);
        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.floating.speed", ignored -> 0.3f);

        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.waving.delta_deg", ignored -> 10);
        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.waving.speed", ignored -> 0.25f);

        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.flashing.speed", ignored -> 0.75f);
        MolangQueries.<TardisBlockEntity>setActorVariable("tardis.flashing.size", ignored -> 1.5f);

        MolangQueries.<TardisBlockEntity>setActorVariable(
            "action.floating",
            a -> a.animatable().isAnimating() ? 1 : 0
        );
        MolangQueries.<TardisBlockEntity>setActorVariable(
            "action.rotating",
            a -> a.animatable().isAnimating() ? 1 : 0
        );
        MolangQueries.<TardisBlockEntity>setActorVariable(
            "action.waving",
            a -> a.animatable().isAnimating() ? 1 : 0
        );
    }
}
