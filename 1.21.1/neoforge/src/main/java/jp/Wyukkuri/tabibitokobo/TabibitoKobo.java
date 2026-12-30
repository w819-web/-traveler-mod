package jp.kosam.tabibitokobo;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.tags.BlockTags;
import net.minecraft.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;

@Mod(TabibitoKobo.MOD_ID)
public final class TabibitoKobo {
    public static final String MOD_ID = "tabibito_kobo";
    private static final List<String> DUNGEONS = List.of(
            "mossy_temple", "buried_temple", "forest_altar", "cliff_watchtower", "ruined_fort",
            "old_mine", "frozen_outpost", "sunken_ruins", "underground_forge");
    // 1回の抽選で探すダンジョンの最大数(探索は重いので制限する)
    private static final int MAX_MAP_ATTEMPTS = 3;
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MOD_ID);

    public static final DeferredBlock<Block> ANCIENT_ORE = BLOCKS.register("ancient_ore", () -> new Block(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.2F, 3.0F).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> ANCIENT_DEEPSLATE_ORE = BLOCKS.register("ancient_deepslate_ore", () -> new Block(
            BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> ANCIENT_ALLOY_BLOCK = BLOCKS.register("ancient_alloy_block", () -> new Block(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final DeferredBlock<LanternBlock> HAND_LANTERN_BLOCK = BLOCKS.register("hand_lantern", () -> new LanternBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F).lightLevel(state -> 15).noOcclusion()));
    public static final DeferredItem<BlockItem> ANCIENT_ORE_ITEM = ITEMS.registerSimpleBlockItem("ancient_ore", ANCIENT_ORE);
    public static final DeferredItem<BlockItem> ANCIENT_DEEPSLATE_ORE_ITEM = ITEMS.registerSimpleBlockItem("ancient_deepslate_ore", ANCIENT_DEEPSLATE_ORE);
    public static final DeferredItem<BlockItem> ANCIENT_ALLOY_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("ancient_alloy_block", ANCIENT_ALLOY_BLOCK);
    public static final DeferredItem<BlockItem> HAND_LANTERN = ITEMS.registerSimpleBlockItem("hand_lantern", HAND_LANTERN_BLOCK);
    public static final DeferredItem<Item> ANCIENT_ALLOY = ITEMS.registerSimpleItem("ancient_alloy", new Item.Properties());
    public static final DeferredItem<Item> RAW_ANCIENT_ORE = ITEMS.registerSimpleItem("raw_ancient_ore", new Item.Properties());
    public static final DeferredItem<Item> COMPACTED_ANCIENT_ORE = ITEMS.registerSimpleItem("compacted_ancient_ore", new Item.Properties());
    public static final DeferredItem<Item> CAMP_KIT = ITEMS.register("camp_kit", () -> new CampKitItem(new Item.Properties().stacksTo(1)));

    private static final Tier ANCIENT_TIER = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3200, 16.0F, 5.5F, 28,
            () -> Ingredient.of(ANCIENT_ALLOY.get()));

    private static final Holder<ArmorMaterial> ANCIENT_ARMOR_MATERIAL = ARMOR_MATERIALS.register("ancient_alloy", () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 4);
                map.put(ArmorItem.Type.LEGGINGS, 7);
                map.put(ArmorItem.Type.CHESTPLATE, 9);
                map.put(ArmorItem.Type.HELMET, 4);
                map.put(ArmorItem.Type.BODY, 12);
            }),
            28,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(ANCIENT_ALLOY.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MOD_ID, "ancient_alloy"))),
            4.5F,
            0.2F
    ));

    public static final DeferredItem<Item> PICKAXE_TEMPLATE = template("pickaxe_template");
    public static final DeferredItem<Item> SWORD_TEMPLATE = template("sword_template");
    public static final DeferredItem<Item> AXE_TEMPLATE = template("axe_template");
    public static final DeferredItem<Item> SHOVEL_TEMPLATE = template("shovel_template");
    public static final DeferredItem<Item> HOE_TEMPLATE = template("hoe_template");
    public static final DeferredItem<Item> HELMET_TEMPLATE = template("helmet_template");
    public static final DeferredItem<Item> CHESTPLATE_TEMPLATE = template("chestplate_template");
    public static final DeferredItem<Item> LEGGINGS_TEMPLATE = template("leggings_template");
    public static final DeferredItem<Item> BOOTS_TEMPLATE = template("boots_template");

    public static final DeferredItem<PickaxeItem> ANCIENT_PICKAXE = ITEMS.register("ancient_pickaxe", () ->
            new PickaxeItem(ANCIENT_TIER, new Item.Properties().attributes(PickaxeItem.createAttributes(ANCIENT_TIER, 2.5F, -2.5F))));
    public static final DeferredItem<SwordItem> ANCIENT_SWORD = ITEMS.register("ancient_sword", () ->
            new SwordItem(ANCIENT_TIER, new Item.Properties().attributes(SwordItem.createAttributes(ANCIENT_TIER, 4.0F, -2.2F))));
    public static final DeferredItem<AxeItem> ANCIENT_AXE = ITEMS.register("ancient_axe", () ->
            new AxeItem(ANCIENT_TIER, new Item.Properties().attributes(AxeItem.createAttributes(ANCIENT_TIER, 7.0F, -2.8F))));
    public static final DeferredItem<ShovelItem> ANCIENT_SHOVEL = ITEMS.register("ancient_shovel", () ->
            new ShovelItem(ANCIENT_TIER, new Item.Properties().attributes(ShovelItem.createAttributes(ANCIENT_TIER, 2.5F, -2.8F))));
    public static final DeferredItem<HoeItem> ANCIENT_HOE = ITEMS.register("ancient_hoe", () ->
            new HoeItem(ANCIENT_TIER, new Item.Properties().attributes(HoeItem.createAttributes(ANCIENT_TIER, -2.5F, 0.2F))));

    public static final DeferredItem<ArmorItem> ANCIENT_HELMET = armor("ancient_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<ArmorItem> ANCIENT_CHESTPLATE = armor("ancient_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<ArmorItem> ANCIENT_LEGGINGS = armor("ancient_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<ArmorItem> ANCIENT_BOOTS = armor("ancient_boots", ArmorItem.Type.BOOTS);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ADVENTURE_TAB =
            CREATIVE_TABS.register("adventure", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.tabibito_kobo.adventure"))
                    .icon(() -> HAND_LANTERN.get().getDefaultInstance())
                    .displayItems((parameters, output) -> ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
                    .build());

    private static DeferredItem<Item> template(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }

    private static DeferredItem<ArmorItem> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(ANCIENT_ARMOR_MATERIAL, type,
                new Item.Properties().durability(type.getDurability(45))));
    }

    public TabibitoKobo(IEventBus modBus, ModContainer modContainer) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ARMOR_MATERIALS.register(modBus);
        CREATIVE_TABS.register(modBus);
        NeoForge.EVENT_BUS.addListener(this::addCartographerTrade);
    }

    private void addCartographerTrade(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.CARTOGRAPHER) return;
        for (int villagerLevel = 2; villagerLevel <= 4; villagerLevel++) {
            event.getTrades().get(villagerLevel).add(this::createDungeonMapOffer);
        }
    }

    private MerchantOffer createDungeonMapOffer(Entity trader, RandomSource random) {
        if (!(trader.level() instanceof ServerLevel level)) return null;
        List<String> candidates = new ArrayList<>(DUNGEONS);
        for (int i = 0; i < MAX_MAP_ATTEMPTS; i++) {
            String dungeon = candidates.remove(random.nextInt(candidates.size()));
            TagKey<Structure> tag = TagKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "map/" + dungeon));
            BlockPos pos = level.findNearestMapStructure(tag, trader.blockPosition(), 50, true);
            if (pos == null) continue;
            ItemStack map = MapItem.create(level, pos.getX(), pos.getZ(), (byte) 2, true, true);
            MapItem.renderBiomePreviewMap(level, map);
            MapItemSavedData.addTargetDecoration(map, pos, "+", MapDecorationTypes.RED_X);
            map.set(DataComponents.ITEM_NAME, Component.translatable("filled_map.tabibito_kobo." + dungeon));
            return new MerchantOffer(new ItemCost(Items.EMERALD, 10), Optional.of(new ItemCost(Items.COMPASS)), map,
                    0, 12, 10, 0.2F);
        }
        return null;
    }

}
