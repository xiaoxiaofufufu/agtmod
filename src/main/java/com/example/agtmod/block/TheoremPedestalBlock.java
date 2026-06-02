package com.example.agtmod.block;

import com.example.agtmod.block.entity.TheoremPedestalBlockEntity;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.pedestal.PedestalConnectionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TheoremPedestalBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 3, 15),
            Block.box(4, 3, 4, 12, 11, 12),
            Block.box(0, 11, 0, 16, 16, 16)
    );

    public TheoremPedestalBlock() {
        super(Properties.of()
                .mapColor(MapColor.STONE)
                .strength(2.0F, 6.0F)
                .requiresCorrectToolForDrops()
                .noOcclusion());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack held = player.getItemInHand(hand);
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof TheoremPedestalBlockEntity pedestal)) return InteractionResult.PASS;

        if (held.is(AgtModItems.THEOREM_PROVER.get())) {
            PedestalConnectionHandler.handleConnect(player, pos, pedestal);
            return InteractionResult.SUCCESS;
        }

        if (held.isEmpty() && player.isShiftKeyDown()) {
            pedestal.clearConnection();
            return InteractionResult.SUCCESS;
        }

        if (!held.isEmpty() && !pedestal.hasItem()) {
            ItemStack toPlace = held.copy();
            toPlace.setCount(1);
            pedestal.setItem(toPlace);
            held.shrink(1);
            return InteractionResult.SUCCESS;
        }

        if (held.isEmpty() && pedestal.hasItem()) {
            ItemStack removed = pedestal.removeItem();
            if (!player.addItem(removed)) {
                ItemEntity ie = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.0,
                        pos.getZ() + 0.5, removed);
                level.addFreshEntity(ie);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TheoremPedestalBlockEntity pedestal && pedestal.hasItem()) {
                ItemEntity ie = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5,
                        pos.getZ() + 0.5, pedestal.getItem().copy());
                level.addFreshEntity(ie);
            }
            PedestalConnectionHandler.onPedestalRemoved(level, pos);
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TheoremPedestalBlockEntity(pos, state);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && !tool.isEmpty() && EnchantmentHelper.hasSilkTouch(tool)) {
            return List.of(new ItemStack(this));
        }
        return List.of();
    }
}
