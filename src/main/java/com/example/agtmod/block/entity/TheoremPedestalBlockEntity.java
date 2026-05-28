package com.example.agtmod.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TheoremPedestalBlockEntity extends BlockEntity {

    private static final String TAG_ITEM = "Item";
    private static final String TAG_LINKED = "Linked";
    private static final String TAG_START = "Start";

    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    @Nullable
    private BlockPos linkedTo;
    private boolean isChainStart;

    public TheoremPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THEOREM_PEDESTAL.get(), pos, state);
    }

    public ItemStack getItem() {
        return items.get(0);
    }

    public void setItem(ItemStack stack) {
        items.set(0, stack.copy());
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public ItemStack removeItem() {
        ItemStack result = items.get(0).copy();
        items.set(0, ItemStack.EMPTY);
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        return result;
    }

    public boolean hasItem() {
        return !items.get(0).isEmpty();
    }

    @Nullable
    public BlockPos getLinkedTo() {
        return linkedTo;
    }

    public void setLinkedTo(@Nullable BlockPos pos) {
        this.linkedTo = pos;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public boolean isChainStart() {
        return isChainStart;
    }

    public void setChainStart(boolean start) {
        this.isChainStart = start;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public void clearConnection() {
        this.linkedTo = null;
        this.isChainStart = false;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        if (linkedTo != null) {
            tag.put(TAG_LINKED, NbtUtils.writeBlockPos(linkedTo));
        }
        if (isChainStart) {
            tag.putBoolean(TAG_START, true);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        if (tag.contains(TAG_LINKED)) {
            linkedTo = NbtUtils.readBlockPos(tag.getCompound(TAG_LINKED));
        } else {
            linkedTo = null;
        }
        isChainStart = tag.getBoolean(TAG_START);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
