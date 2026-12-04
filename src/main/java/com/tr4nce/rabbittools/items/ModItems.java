package com.tr4nce.rabbittools.items;

import com.tr4nce.rabbittools.items.tool.BuildingWrenchItem;
import com.tr4nce.rabbittools.items.tool.MasonryTrowelItem;
import com.tr4nce.rabbittools.items.tool.MeasuringTapeItem;
import com.tr4nce.rabbittools.items.tool.PaintbrushItem;
import com.tr4nce.rabbittools.items.tool.PortableWorkstationItem;
import com.tr4nce.rabbittools.items.tool.ScrewdriverItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.tr4nce.rabbittools.RabbitTools;
import com.tr4nce.rabbittools.items.containeritems.ItemVoidSack;
import com.tr4nce.rabbittools.items.core.ItemCoreAngel;
import com.tr4nce.rabbittools.items.core.ItemCoreDestruction;
import com.tr4nce.rabbittools.items.core.ItemCoreExchange;
import com.tr4nce.rabbittools.items.wand.ItemWandBasic;
import com.tr4nce.rabbittools.items.wand.ItemWandInfinity;
import com.tr4nce.rabbittools.items.wand.TravelStaffItem;

public class ModItems
{
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RabbitTools.MODID);

    public static final DeferredItem<Item> WAND_WOOD      = ITEMS.register("wood_wand",      () -> new ItemWandBasic(new Item.Properties().stacksTo(1), Tiers.WOOD));
    public static final DeferredItem<Item> WAND_STONE     = ITEMS.register("stone_wand",     () -> new ItemWandBasic(new Item.Properties().stacksTo(1), Tiers.STONE));
    public static final DeferredItem<Item> WAND_IRON      = ITEMS.register("iron_wand",      () -> new ItemWandBasic(new Item.Properties().stacksTo(1), Tiers.IRON));
    public static final DeferredItem<Item> WAND_GOLD      = ITEMS.register("gold_wand",      () -> new ItemWandBasic(new Item.Properties().stacksTo(1), Tiers.GOLD));
    public static final DeferredItem<Item> WAND_DIAMOND   = ITEMS.register("diamond_wand",   () -> new ItemWandBasic(new Item.Properties().stacksTo(1), Tiers.DIAMOND));
    public static final DeferredItem<Item> WAND_NETHERITE = ITEMS.register("netherite_wand", () -> new ItemWandBasic(new Item.Properties().stacksTo(1).fireResistant(), Tiers.NETHERITE));
    public static final DeferredItem<Item> WAND_INFINITY  = ITEMS.register("infinity_wand",  () -> new ItemWandInfinity(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> DIAMOND_TRAVEL_STAFF = ITEMS.register("diamond_travel_staff",
            () -> new TravelStaffItem(new Item.Properties().durability(64), 12, Items.DIAMOND));
    public static final DeferredItem<Item> NETHERITE_TRAVEL_STAFF = ITEMS.register("netherite_travel_staff",
            () -> new TravelStaffItem(new Item.Properties().durability(128).fireResistant(), 20, Items.NETHERITE_INGOT));

    public static final DeferredItem<ScrewdriverItem> SCREWDRIVER = ITEMS.register("screwdriver",
            () -> new ScrewdriverItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BuildingWrenchItem> BUILDING_WRENCH = ITEMS.register("building_wrench",
            () -> new BuildingWrenchItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<MasonryTrowelItem> MASONRY_TROWEL = ITEMS.register("masonry_trowel",
            () -> new MasonryTrowelItem(new Item.Properties().durability(1000)));
    public static final DeferredItem<MeasuringTapeItem> MEASURING_TAPE = ITEMS.register("measuring_tape",
            () -> new MeasuringTapeItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<PaintbrushItem> PAINTBRUSH = ITEMS.register("paintbrush",
            () -> new PaintbrushItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<PortableWorkstationItem> PORTABLE_CRAFTING_TABLE = ITEMS.register("portable_crafting_table",
            () -> new PortableWorkstationItem(PortableWorkstationItem.Station.CRAFTING_TABLE));
    public static final DeferredItem<PortableWorkstationItem> PORTABLE_ANVIL = ITEMS.register("portable_anvil",
            () -> new PortableWorkstationItem(PortableWorkstationItem.Station.ANVIL));
    public static final DeferredItem<PortableWorkstationItem> PORTABLE_LOOM = ITEMS.register("portable_loom",
            () -> new PortableWorkstationItem(PortableWorkstationItem.Station.LOOM));
    public static final DeferredItem<PortableWorkstationItem> PORTABLE_GRINDSTONE = ITEMS.register("portable_grindstone",
            () -> new PortableWorkstationItem(PortableWorkstationItem.Station.GRINDSTONE));
    public static final DeferredItem<PortableWorkstationItem> PORTABLE_CARTOGRAPHY_TABLE = ITEMS.register("portable_cartography_table",
            () -> new PortableWorkstationItem(PortableWorkstationItem.Station.CARTOGRAPHY_TABLE));
    public static final DeferredItem<PortableWorkstationItem> PORTABLE_STONECUTTER = ITEMS.register("portable_stonecutter",
            () -> new PortableWorkstationItem(PortableWorkstationItem.Station.STONECUTTER));
    public static final DeferredItem<PortableWorkstationItem> PORTABLE_SMITHING_TABLE = ITEMS.register("portable_smithing_table",
            () -> new PortableWorkstationItem(PortableWorkstationItem.Station.SMITHING_TABLE));

    public static final DeferredItem<Item> BUILDING_COMPONENT = ITEMS.register("building_component",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PRECISION_BUILDING_COMPONENT = ITEMS.register("precision_building_component",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> IRON_WAND_HEAD = ITEMS.register("iron_wand_head",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GOLD_WAND_HEAD = ITEMS.register("gold_wand_head",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> DIAMOND_WAND_HEAD = ITEMS.register("diamond_wand_head",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> NETHERITE_WAND_HEAD = ITEMS.register("netherite_wand_head",
            () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredItem<Item> INFINITY_WAND_HEAD = ITEMS.register("infinity_wand_head",
            () -> new Item(new Item.Properties().fireResistant()));
    public static final DeferredItem<Item> BLANK_CORE = ITEMS.register("blank_core",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> CORE_ANGEL       = ITEMS.register("core_angel",       () -> new ItemCoreAngel(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> CORE_DESTRUCTION = ITEMS.register("core_destruction", () -> new ItemCoreDestruction(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> CORE_EXCHANGE    = ITEMS.register("core_exchange",    () -> new ItemCoreExchange(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> VOID_SACK = ITEMS.register("void_sack",
            () -> new ItemVoidSack(new Item.Properties().stacksTo(1).fireResistant(), 0));

    @SuppressWarnings("unchecked")
    public static final DeferredItem<Item>[] WANDS = new DeferredItem[]{
            WAND_WOOD, WAND_STONE, WAND_IRON, WAND_GOLD, WAND_DIAMOND, WAND_NETHERITE, WAND_INFINITY};

    @SuppressWarnings("unchecked")
    public static final DeferredItem<Item>[] CORES = new DeferredItem[]{
            CORE_ANGEL, CORE_DESTRUCTION, CORE_EXCHANGE};

    @SuppressWarnings("unchecked")
    public static final DeferredItem<Item>[] CONTAINERITEMS = new DeferredItem[]{
            VOID_SACK};
}
