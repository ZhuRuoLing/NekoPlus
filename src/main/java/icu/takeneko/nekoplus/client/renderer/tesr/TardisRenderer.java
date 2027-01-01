package icu.takeneko.nekoplus.client.renderer.tesr;

import icu.takeneko.nekoplus.all.NPBlockEntities;
import icu.takeneko.nekoplus.block.tile.TardisBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class TardisRenderer extends GeoBlockRenderer<TardisBlockEntity> {

    public TardisRenderer(BlockEntityRendererProvider.Context context) {
        super(NPBlockEntities.TARDIS.get());
    }

    @Override
    protected Direction getFacing(TardisBlockEntity blockEntity) {
        return super.getFacing(blockEntity).getOpposite();
    }

    @Override
    public AABB getRenderBoundingBox(TardisBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos().above()).inflate(1.5);
    }
}
