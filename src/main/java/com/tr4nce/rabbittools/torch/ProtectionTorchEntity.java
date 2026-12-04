package com.tr4nce.rabbittools.torch;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public final class ProtectionTorchEntity extends BlockEntity {
    private UUID owner;
    private String ownerName = "";
    private TorchRange range;

    public ProtectionTorchEntity(BlockPos pos, BlockState state) {
        super(ProtectionTorches.BLOCK_ENTITY.get(), pos, state);
        range = torch().defaultRange();
    }

    public ProtectionTorchBlock torch() {
        return (ProtectionTorchBlock) getBlockState().getBlock();
    }

    public boolean isOwner(Player player) {
        return owner != null && owner.equals(player.getUUID());
    }

    public Component ownerName() {
        return ownerName.isEmpty() ? Component.translatable("tooltip.rabbittools.torch.no_owner")
                : Component.literal(ownerName);
    }

    public TorchRange range() {
        return range;
    }

    void setOwner(Player player) {
        owner = player.getUUID();
        ownerName = player.getGameProfile().getName();
        sync();
    }

    void updateRange(TorchRange range) {
        this.range = range;
        updateProtection();
        sync();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateProtection();
    }

    private void updateProtection() {
        if (level instanceof ServerLevel server) TorchProtection.get(server).put(worldPosition, range);
    }

    private void sync() {
        setChanged();
        if (level instanceof ServerLevel server) {
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putString("OwnerName", ownerName);
        }
        tag.put("Range", range.save());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        TorchRange loaded = TorchRange.load(tag.getCompound("Range"));
        range = tag.contains("Range") && loaded.isValid(torch().maxRadius()) ? loaded : torch().defaultRange();
        updateProtection();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
