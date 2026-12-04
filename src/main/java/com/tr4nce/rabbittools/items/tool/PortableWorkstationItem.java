package com.tr4nce.rabbittools.items.tool;

import com.tr4nce.rabbittools.data.ICustomItemModel;
import com.tr4nce.rabbittools.data.ItemModelGenerator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public final class PortableWorkstationItem extends Item implements ICustomItemModel {
    public enum Station {
        CRAFTING_TABLE, ANVIL, LOOM, GRINDSTONE, CARTOGRAPHY_TABLE, STONECUTTER, SMITHING_TABLE
    }

    private final Station station;

    public PortableWorkstationItem(Station station) {
        super(station == Station.ANVIL ? new Properties().durability(PortableAnvilMenu.DURABILITY_STAGES)
                : new Properties().stacksTo(1));
        this.station = station;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, owner) -> createMenu(id, inventory, hand, stack), getName(stack)));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        return use(context.getLevel(), player, context.getHand()).getResult();
    }

    AbstractContainerMenu createMenu(int id, Inventory inventory, InteractionHand hand, ItemStack stack) {
        Player owner = inventory.player;
        Session session = new Session(owner.level(), hand, stack);
        ContainerLevelAccess access = ContainerLevelAccess.create(owner.level(), owner.blockPosition());
        return switch (station) {
            case CRAFTING_TABLE -> new CraftingMenu(id, inventory, access) {
                @Override
                public boolean stillValid(Player player) {
                    return session.stillValid(player);
                }
            };
            case ANVIL -> new PortableAnvilMenu(id, inventory, access, session);
            case LOOM -> new LoomMenu(id, inventory, access) {
                @Override
                public boolean stillValid(Player player) {
                    return session.stillValid(player);
                }
            };
            case GRINDSTONE -> new GrindstoneMenu(id, inventory, access) {
                @Override
                public boolean stillValid(Player player) {
                    return session.stillValid(player);
                }
            };
            case CARTOGRAPHY_TABLE -> new CartographyTableMenu(id, inventory, access) {
                @Override
                public boolean stillValid(Player player) {
                    return session.stillValid(player);
                }
            };
            case STONECUTTER -> new StonecutterMenu(id, inventory, access) {
                @Override
                public boolean stillValid(Player player) {
                    return session.stillValid(player);
                }
            };
            case SMITHING_TABLE -> new SmithingMenu(id, inventory, access) {
                @Override
                public boolean stillValid(Player player) {
                    return session.stillValid(player);
                }
            };
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.rabbittools.portable_workstation.use")
                .withStyle(ChatFormatting.GRAY));
        if (station == Station.ANVIL) {
            tooltip.add(Component.translatable("tooltip.rabbittools.portable_workstation.anvil")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public void generateCustomItemModel(ItemModelGenerator generator, String name) {
        var model = generator.withExistingParent(name, "item/handheld")
                .texture("layer0", generator.modLoc("item/" + name));
        if (station == Station.ANVIL) {
            var damage = ResourceLocation.withDefaultNamespace("damage");
            float wear = 1.0F / PortableAnvilMenu.DURABILITY_STAGES;
            var chipped = generator.withExistingParent("portable_chipped_anvil", "item/handheld")
                    .texture("layer0", generator.modLoc("item/portable_chipped_anvil"));
            var damaged = generator.withExistingParent("portable_damaged_anvil", "item/handheld")
                    .texture("layer0", generator.modLoc("item/portable_damaged_anvil"));
            model.override().predicate(damage, wear).model(chipped).end();
            model.override().predicate(damage, 2 * wear).model(damaged).end();
        }
    }

    record Session(Level level, InteractionHand hand, ItemStack stack) {
        boolean stillValid(Player player) {
            return player.isAlive() && !player.isSpectator() && player.level() == level
                    && !stack.isEmpty() && player.getItemInHand(hand) == stack;
        }
    }
}
