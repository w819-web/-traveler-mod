package jp.kosam.tabibitokobo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public final class CampKitItem extends Item {
    public CampKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.FAIL;
        }
        Direction facing = context.getHorizontalDirection();
        BlockPos footPos = context.getClickedPos().above();
        BlockPos headPos = footPos.relative(facing);
        BlockPos firePos = headPos.relative(facing.getClockWise());
        if (!level.getBlockState(footPos).canBeReplaced()
                || !level.getBlockState(headPos).canBeReplaced()
                || !level.getBlockState(firePos).canBeReplaced()
                || !level.getBlockState(footPos.below()).isFaceSturdy(level, footPos.below(), Direction.UP)
                || !level.getBlockState(headPos.below()).isFaceSturdy(level, headPos.below(), Direction.UP)
                || !level.getBlockState(firePos.below()).isFaceSturdy(level, firePos.below(), Direction.UP)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            BlockState bed = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, facing);
            level.setBlock(footPos, bed.setValue(BedBlock.PART, BedPart.FOOT), 3);
            level.setBlock(headPos, bed.setValue(BedBlock.PART, BedPart.HEAD), 3);
            level.setBlock(firePos, Blocks.CAMPFIRE.defaultBlockState()
                    .setValue(CampfireBlock.FACING, facing)
                    .setValue(CampfireBlock.LIT, true), 3);
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
