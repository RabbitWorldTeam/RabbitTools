package com.tr4nce.rabbittools.items.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.function.BiFunction;

final class PortableAnvilMenu extends AnvilMenu {
    static final int DURABILITY_STAGES = 3;
    private static final float DAMAGE_CHANCE = 0.12F;
    private static final int ANVIL_BREAK_EVENT = 1029;
    private static final int ANVIL_USE_EVENT = 1030;

    private final PortableWorkstationItem.Session session;
    private final AnvilAccess anvilAccess;

    PortableAnvilMenu(int id, Inventory inventory, ContainerLevelAccess access,
                      PortableWorkstationItem.Session session) {
        this(id, inventory, new AnvilAccess(access), session);
    }

    private PortableAnvilMenu(int id, Inventory inventory, AnvilAccess access,
                              PortableWorkstationItem.Session session) {
        super(id, inventory, access);
        this.anvilAccess = access;
        this.session = session;
    }

    @Override
    public boolean stillValid(Player player) {
        return session.stillValid(player);
    }

    @Override
    protected void onTake(Player player, ItemStack result) {
        // Keep vanilla costs and input handling, but apply wear to the item instead of a world block.
        anvilAccess.suppressWorldAccess = true;
        try {
            super.onTake(player, result);
        } finally {
            anvilAccess.suppressWorldAccess = false;
        }

        ItemStack anvil = session.stack();
        if (!player.getAbilities().instabuild && player.getRandom().nextFloat() < DAMAGE_CHANCE) {
            EquipmentSlot slot = session.hand() == InteractionHand.MAIN_HAND
                    ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            anvil.hurtAndBreak(1, player, slot);
        }
        player.level().levelEvent(anvil.isEmpty() ? ANVIL_BREAK_EVENT : ANVIL_USE_EVENT, player.blockPosition(), 0);
    }

    private static final class AnvilAccess implements ContainerLevelAccess {
        private final ContainerLevelAccess delegate;
        private boolean suppressWorldAccess;

        private AnvilAccess(ContainerLevelAccess delegate) {
            this.delegate = delegate;
        }

        @Override
        public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> action) {
            return suppressWorldAccess ? Optional.empty() : delegate.evaluate(action);
        }
    }
}
