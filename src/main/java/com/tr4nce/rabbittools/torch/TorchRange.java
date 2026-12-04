package com.tr4nce.rabbittools.torch;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.phys.AABB;

public record TorchRange(int radius, int up, int down) {
    public static final int MAX_VERTICAL = 128;

    public boolean isValid(int maxRadius) {
        return radius >= 0 && radius <= maxRadius
                && up >= 0 && up <= MAX_VERTICAL && down >= 0 && down <= MAX_VERTICAL;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Radius", radius);
        tag.putInt("Up", up);
        tag.putInt("Down", down);
        return tag;
    }

    public static TorchRange load(CompoundTag tag) {
        return new TorchRange(tag.getInt("Radius"), tag.getInt("Up"), tag.getInt("Down"));
    }

    public boolean contains(BlockPos center, BlockPos target) {
        return Math.abs(center.getX() - target.getX()) <= radius
                && Math.abs(center.getZ() - target.getZ()) <= radius
                && target.getY() >= center.getY() - down
                && target.getY() <= center.getY() + up;
    }

    public AABB bounds(BlockPos pos, LevelHeightAccessor level) {
        return new AABB(pos.getX() - radius, Math.max(level.getMinBuildHeight(), pos.getY() - down),
                pos.getZ() - radius, pos.getX() + radius + 1,
                Math.min(level.getMaxBuildHeight(), pos.getY() + up + 1), pos.getZ() + radius + 1);
    }

    public Component description() {
        int width = 2 * radius + 1;
        return Component.translatable("tooltip.rabbittools.torch.range", width, width, up, down);
    }
}
