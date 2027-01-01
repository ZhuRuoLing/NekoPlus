package icu.takeneko.nekoplus.client.renderer.tesr;

import icu.takeneko.nekoplus.all.NPBlockEntities;
import icu.takeneko.nekoplus.block.tile.StellarEngineBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class StellarEngineRenderer extends GeoBlockRenderer<StellarEngineBlockEntity> {

    public StellarEngineRenderer(BlockEntityRendererProvider.Context context) {
        super(NPBlockEntities.STELLAR_ENGINE.get());
    }

    @Override
    protected Direction getFacing(StellarEngineBlockEntity blockEntity) {
        return super.getFacing(blockEntity).getOpposite();
    }

    @Override
    public AABB getRenderBoundingBox(StellarEngineBlockEntity blockEntity) {
        return blockEntity.getShape();
    }
}
