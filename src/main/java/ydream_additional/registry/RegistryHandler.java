package ydream_additional.registry;

import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;
import ydream_additional.init.YDreamBlockEntities;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.init.YDreamEnchantments;
import ydream_additional.init.YDreamItems;
import ydream_additional.init.YDreamSounds;
import ae2.recipes.AERecipeTypes;
import ae2.recipes.handlers.InscriberProcessType;
import ae2.recipes.handlers.ChargerRecipe;
import ae2.recipes.handlers.InscriberRecipe;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

public class RegistryHandler {

    public static void preInit() {
        YDreamAdditional.LOGGER.info("Registering blocks, items, and tile entities...");
        YDreamBlockEntities.register();
        MinecraftForge.EVENT_BUS.register(YDreamBlocks.class);
        MinecraftForge.EVENT_BUS.register(YDreamItems.class);
        MinecraftForge.EVENT_BUS.register(YDreamSounds.class);
        MinecraftForge.EVENT_BUS.register(YDreamEnchantments.class);
    }

    public static void init() {
        // Regular ore → certus quartz crystals (recipe uses oreCertusQuartz)
        OreDictionary.registerOre("oreCertusQuartz", new ItemStack(YDreamBlocks.CERTUS_QUARTZ_ORE));
        // Charged ore → charged certus quartz crystals (recipe uses direct item match)
        OreDictionary.registerOre("oreChargedCertusQuartz", new ItemStack(YDreamBlocks.CHARGED_CERTUS_QUARTZ_ORE));

        // Wooden gear → gearWood (used in quartz_grindstone & simple_pattern_provider recipes)
        OreDictionary.registerOre("gearWood", new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":wooden_gear")));

        // 电路板蚀刻器配方使用的矿辞。
        OreDictionary.registerOre("blockSilicon", new ItemStack(YDreamBlocks.SILICON_BLOCK));
        OreDictionary.registerOre("blockCertusQuartz", new ItemStack(Item.getByNameOrId("ae2:quartz_block")));
        OreDictionary.registerOre("blockSkySteel", new ItemStack(Item.getByNameOrId("ae2:sky_stone_block")));
        // storage_blocks_entro → already registered as "blockEntro" by AE2, map our key too
        OreDictionary.registerOre("storage_blocks_entro", new ItemStack(Item.getByNameOrId("ae2:entro_block")));
        // quantum_alloy → use AE2 quantum ring coil (nearest equivalent)
        OreDictionary.registerOre("storage_blocks_quantum_alloy", new ItemStack(Item.getByNameOrId("ae2:quantum_ring")));
        // pure crystal blocks → use purified crystals
        OreDictionary.registerOre("storage_blocks_pure_crystal_meteor_crystal_block",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_meteor_crystal")));
        OreDictionary.registerOre("storage_blocks_pure_crystal_resonating_crystal_block",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_resonating_crystal")));
        // 纯净末影石英
        OreDictionary.registerOre("gems_ender_quartz",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_ender_quartz")));
        // 末影石英块
        OreDictionary.registerOre("storage_blocks_pure_crystal_ender_quartz_block",
            new ItemStack(YDreamBlocks.ENDER_QUARTZ_BLOCK));
        // resonating crystal gem（聚合机 chipped/damaged_budding_quartz 等配方用）
        OreDictionary.registerOre("crystalResonating",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_resonating_crystal")));
        // 纯陨石水晶
        OreDictionary.registerOre("gems_sky_stone_crystal",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_meteor_crystal")));

        // Inscriber press types for blank print press recipes
        OreDictionary.registerOre("inscriberPress", new ItemStack(Item.getByNameOrId("ae2:logic_processor_press")));
        OreDictionary.registerOre("inscriberPress", new ItemStack(Item.getByNameOrId("ae2:calculation_processor_press")));
        OreDictionary.registerOre("inscriberPress", new ItemStack(Item.getByNameOrId("ae2:engineering_processor_press")));
        OreDictionary.registerOre("inscriberPress", new ItemStack(Item.getByNameOrId("ae2:silicon_press")));
        OreDictionary.registerOre("inscriberPress", new ItemStack(Item.getByNameOrId("ae2:name_press")));

        // Resonating dust ore dict — used by resonating_print_press crafting recipe
        OreDictionary.registerOre("dustResonating",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":resonating_crystal_dust")));

        // Gem resonating — used by inscriber recipes
        OreDictionary.registerOre("gemResonating",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_resonating_crystal")));

        // Crystal ore dicts for pulverizer recipes — map to our purified crystals
        OreDictionary.registerOre("crystalQuantum",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_quantum_crystal")));
        OreDictionary.registerOre("crystalRedstone",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_redstone_crystal")));
        OreDictionary.registerOre("dustRedstoneCrystal",
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":redstone_crystal_dust")));

        // Register project-wide category names, then guarantee that every item in this mod has
        // its own stable ore dictionary name as well.
        registerProjectOreCategories();
        registerProjectOreNames();

        YDreamAdditional.LOGGER.info("Registry initialization complete");

        // ---- Inscriber recipes ----
        registerInscriberRecipes();
        registerChargerRecipes();

        // ---- Smelting recipes ----
        registerSmeltingRecipes();

        // ---- Tool repair materials (needs the crystal items registered first) ----
        registerToolRepairItems();
    }

    /**
     * Wires the anvil repair material for each crystal tool tier. The materials are created while the
     * tool items are registered, which is before the purified crystals exist, so Forge's repair stack
     * could not be set at that point; without it ItemTool.getIsRepairable() always falls through to
     * Item.getIsRepairable(), i.e. the tools could not be repaired at all.
     */
    private static void registerToolRepairItems() {
        setRepairItem(ydream_additional.item.tools.YDreamToolType.METEOR, "purified_meteor_crystal");
        setRepairItem(ydream_additional.item.tools.YDreamToolType.ENDER, "purified_ender_quartz");
        setRepairItem(ydream_additional.item.tools.YDreamToolType.RESONATING, "purified_resonating_crystal");
    }

    private static void setRepairItem(ydream_additional.item.tools.YDreamToolType type, String itemName) {
        Item item = Item.getByNameOrId(Tags.MOD_ID + ":" + itemName);
        if (item == null) {
            YDreamAdditional.LOGGER.warn("Cannot wire the repair item for {}: missing {}:{}",
                type.getName(), Tags.MOD_ID, itemName);
            return;
        }
        type.getToolMaterial().setRepairItem(new ItemStack(item));
    }

    private static void registerProjectOreCategories() {
        registerOreForItems("crystalPure",
            "purified_certus_quartz_crystal", "purified_fluix_crystal", "purified_nether_quartz_crystal",
            "purified_ender_quartz", "purified_meteor_crystal", "purified_resonating_crystal",
            "purified_entro_crystal", "purified_redstone_crystal", "purified_quantum_crystal",
            "purified_link_crystal");
        registerOreForItems("seedCrystal",
            "certus_quartz_seed", "fluix_crystal_seed", "nether_quartz_seed", "ender_quartz_seed",
            "meteor_seed", "resonating_seed", "entro_crystal_seed", "redstone_crystal_seed",
            "quantum_crystal_seed", "link_crystal_seed");
        registerOreForItems("dustYDreamAdditional", "nether_quartz_dust", "resonating_crystal_dust",
            "redstone_crystal_dust", "quantum_crystal_dust", "link_crystal_dust");

        registerOreForItems("toolSword", "ender_sword", "meteor_sword", "resonating_sword");
        registerOreForItems("toolPickaxe", "ender_pickaxe", "meteor_pickaxe", "resonating_pickaxe");
        registerOreForItems("toolAxe", "ender_axe", "meteor_axe", "resonating_axe");
        registerOreForItems("toolShovel", "ender_shovel", "meteor_shovel", "resonating_shovel");
        registerOreForItems("toolHoe", "ender_hoe", "meteor_hoe", "resonating_hoe");

        registerOreForItems("upgradeYDreamAdditional", "ender_interface_upgrade", "extended_ender_interface_upgrade",
            "extended_integrated_interface_upgrade", "extended_resonating_pattern_provider_upgrade",
            "integrated_interface_upgrade", "meteor_pattern_provider_upgrade", "pattern_provider_upgrade",
            "resonating_pattern_provider_upgrade", "crystal_growth_card", "overload_card");
        registerOreForItems("linkingToolYDreamAdditional", "ender_linker", "mirror_linker", "resonating_linker",
            "resonating_memory_card", "resonating_pattern_converter", "wireless_resonant_terminal");
        registerOreForItems("patternYDreamAdditional", "resonating_pattern");
        registerOreForItems("circuitPrintYDreamAdditional", "simple_circuit_print", "resonating_circuit_print");
        registerOreForItems("pressYDreamAdditional", "blank_print_press", "ender_blank_print_press", "resonating_print_press");
        registerOreForItems("inscriberPress", "resonating_print_press");
        registerOreForItems("processorYDreamAdditional", "simple_processor", "resonating_processor");
        registerOreForItems("foodFlour", "flour");

        registerOreForItems("partYDreamAdditional", "resonating_pattern_provider_part", "simple_pattern_provider_part",
            "mirror_pattern_provider_part", "meteorite_pattern_provider_part", "ender_interface_part",
            "integrated_interface_part", "me_redstone_clock_part", "resonant_template_coding_terminal_part",
            "extended_ender_interface_part", "extended_integrated_interface_part",
            "extended_resonating_pattern_provider_part", "integrated_interface", "mirror_pattern_provider",
            "me_redstone_clock", "resonating_pattern_provider", "simple_pattern_provider",
            "meteorite_pattern_provider", "ender_interface", "extended_ender_interface",
            "extended_integrated_interface", "extended_resonating_pattern_provider");
        registerOreForItems("machineYDreamAdditional", "crystal_growth_chamber", "crystal_pulverizer", "circuit_board_etcher",
            "quartz_grindstone", "crystal_vibration_chamber", "crystal_aggregator",
            "entropy_variation_chamber", "ender_broadcaster", "ender_emitter");
        registerOreForItems("blockPureCrystal", "quantum_crystal_block", "redstone_crystal_block",
            "resonating_crystal_block", "meteor_crystal_block", "ender_quartz_block", "crystal_grid_block");
        registerOreForItems("oreCertusQuartz", "charged_certus_quartz_ore");
    }

    private static void registerOreForItems(String oreName, String... itemNames) {
        for (String itemName : itemNames) {
            Item item = Item.getByNameOrId(Tags.MOD_ID + ":" + itemName);
            if (item == null) {
                YDreamAdditional.LOGGER.warn("Cannot register ore dictionary name {}: missing item {}:{}",
                    oreName, Tags.MOD_ID, itemName);
                continue;
            }
            OreDictionary.registerOre(oreName, new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
        }
    }

    /**
     * Registers one private ore dictionary name for every item owned by this mod.
     *
     * <p>The names use {@code itemYDreamAdditional...} or {@code blockYDreamAdditional...}; for example,
     * {@code ydream_additional:ender_sword} becomes {@code itemYDreamAdditionalEnderSword}. Wildcard metadata
     * keeps the entry valid for damaged tools and metadata-based item states. These private
     * names deliberately do not make unrelated materials interchangeable.</p>
     */
    private static void registerProjectOreNames() {
        int registered = 0;
        for (Item item : ForgeRegistries.ITEMS.getValuesCollection()) {
            ResourceLocation id = item.getRegistryName();
            if (id == null || !Tags.MOD_ID.equals(id.getNamespace())) {
                continue;
            }

            String prefix = item instanceof ItemBlock ? "blockYDreamAdditional" : "itemYDreamAdditional";
            OreDictionary.registerOre(prefix + toUpperCamel(id.getPath()),
                new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
            registered++;
        }
        YDreamAdditional.LOGGER.info("Registered private ore dictionary names for {} items", registered);
    }

    private static String toUpperCamel(String path) {
        StringBuilder result = new StringBuilder(path.length());
        boolean capitalize = true;
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            if (c == '_' || c == '-' || c == '/') {
                capitalize = true;
            } else {
                result.append(capitalize ? Character.toUpperCase(c) : c);
                capitalize = false;
            }
        }
        return result.toString();
    }

    private static void registerSmeltingRecipes() {
        // flour -> bread (1.12.2 has no JSON smelting recipes, register in code)
        FurnaceRecipes.instance().addSmeltingRecipe(
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":flour")),
            new ItemStack(Item.getByNameOrId("minecraft:bread")),
            0.1f);
        YDreamAdditional.LOGGER.info("Registered 1 smelting recipe");
    }

    private static void registerInscriberRecipes() {
        // resonating_circuit_print: purified_resonating_crystal + resonating_print_press -> circuit print
        AERecipeTypes.INSCRIBER.register(new InscriberRecipe(
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":purified_resonating_crystal"))),
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":resonating_circuit_print")),
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":resonating_print_press"))),
            Ingredient.EMPTY,
            InscriberProcessType.INSCRIBE
        ));

        // resonating_processor: resonating_circuit_print + sky_dust + printed_silicon -> processor
        AERecipeTypes.INSCRIBER.register(new InscriberRecipe(
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId("ae2:sky_dust"))),
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":resonating_processor")),
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":resonating_circuit_print"))),
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId("ae2:printed_silicon"))),
            InscriberProcessType.PRESS
        ));

        // simple_circuit_print: any quartz gem -> circuit print
        AERecipeTypes.INSCRIBER.register(new InscriberRecipe(
            Ingredient.fromStacks(OreDictionary.getOres("gemQuartz").toArray(new ItemStack[0])),
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":simple_circuit_print")),
            Ingredient.EMPTY,
            Ingredient.EMPTY,
            InscriberProcessType.PRESS
        ));

        // simple_processor: simple_circuit_print + redstone dust + printed_silicon -> processor
        AERecipeTypes.INSCRIBER.register(new InscriberRecipe(
            Ingredient.fromStacks(OreDictionary.getOres("dustRedstone").toArray(new ItemStack[0])),
            new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":simple_processor")),
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId(Tags.MOD_ID + ":simple_circuit_print"))),
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId("ae2:printed_silicon"))),
            InscriberProcessType.PRESS
        ));

        registerQuantumInscriberRecipes();

        YDreamAdditional.LOGGER.info("Registered 6 inscriber recipes");
    }

    private static void registerChargerRecipes() {
        Item pureRedstone = Item.getByNameOrId(Tags.MOD_ID + ":purified_redstone_crystal");
        Item redstoneCrystal = Item.getByNameOrId("appflux:redstone_crystal");
        if (pureRedstone == null || redstoneCrystal == null) {
            return;
        }
        AERecipeTypes.CHARGER.register(new ChargerRecipe(
            Ingredient.fromStacks(new ItemStack(pureRedstone)),
            new ItemStack(redstoneCrystal)
        ));
        YDreamAdditional.LOGGER.info("Registered 1 charger recipe");
    }

    private static void registerQuantumInscriberRecipes() {
        Item quantumBlock = Item.getByNameOrId("ae2additions:quantum_alloy_block");
        Item quantumPress = Item.getByNameOrId("ae2additions:quantum_processor_press");
        Item printedBoard = Item.getByNameOrId("ae2additions:printed_quantum_processor");
        Item processor = Item.getByNameOrId("ae2additions:quantum_processor");
        if (quantumBlock == null || quantumPress == null || printedBoard == null || processor == null) {
            return;
        }

        // printed_quantum_processor: quantum alloy block + quantum processor press
        AERecipeTypes.INSCRIBER.register(new InscriberRecipe(
            Ingredient.fromStacks(new ItemStack(quantumBlock)),
            new ItemStack(printedBoard),
            Ingredient.fromStacks(new ItemStack(quantumPress)),
            Ingredient.EMPTY,
            InscriberProcessType.INSCRIBE
        ));

        // quantum_processor: printed board + redstone + printed silicon
        AERecipeTypes.INSCRIBER.register(new InscriberRecipe(
            Ingredient.fromStacks(OreDictionary.getOres("dustRedstone").toArray(new ItemStack[0])),
            new ItemStack(processor),
            Ingredient.fromStacks(new ItemStack(printedBoard)),
            Ingredient.fromStacks(new ItemStack(Item.getByNameOrId("ae2:printed_silicon"))),
            InscriberProcessType.PRESS
        ));
    }
}
