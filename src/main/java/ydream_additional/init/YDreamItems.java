/*
 * 物品分组
 *   10 PureCrystalItems (fuel + tool material)
 *   10 CrystalSeedItems (each grows into corresponding PureCrystal)
 *   5 dust items
 *   15 tools (3 sets × 5)
 *   + upgrades, linkers, parts, processors, misc
 */
package ydream_additional.init;

import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;
import ydream_additional.item.crystal.CrystalSeedItem;
import ydream_additional.item.crystal.PureCrystalItem;
import ydream_additional.item.linker.*;
import ydream_additional.item.pattern.*;
import ydream_additional.item.tools.ender.*;
import ydream_additional.item.tools.meteor.*;
import ydream_additional.item.tools.resonating.*;
import ydream_additional.item.upgrades.*;

import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class YDreamItems {

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {

        // ==================== Pure Crystals (fuel + tool material) ====================

        reg(event, new PureCrystalItem("purified_certus_quartz_crystal", 500, 600), "purified_certus_quartz_crystal");
        reg(event, new PureCrystalItem("purified_fluix_crystal", 1500, 1200), "purified_fluix_crystal");
        reg(event, new PureCrystalItem("purified_nether_quartz_crystal", 800, 900), "purified_nether_quartz_crystal");
        reg(event, new PureCrystalItem("purified_ender_quartz", 900, 800), "purified_ender_quartz");
        reg(event, new PureCrystalItem("purified_meteor_crystal", 1200, 1500), "purified_meteor_crystal");
        reg(event, new PureCrystalItem("purified_resonating_crystal", 2500, 2400), "purified_resonating_crystal");
        reg(event, new PureCrystalItem("purified_entro_crystal", 2000, 2400), "purified_entro_crystal");
        reg(event, new PureCrystalItem("purified_redstone_crystal", 1800, 2000), "purified_redstone_crystal");
        reg(event, new PureCrystalItem("purified_quantum_crystal", 2320, 3000), "purified_quantum_crystal");
        reg(event, new PureCrystalItem("purified_link_crystal", 1800, 1800), "purified_link_crystal");

        // ==================== Crystal Seeds ====================
        // Each seed grows into its corresponding Pure Crystal.
        // Uses lazy registry-name resolution (target pure crystal may register later).

        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_certus_quartz_crystal", 600), "certus_quartz_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_fluix_crystal", 600), "fluix_crystal_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_nether_quartz_crystal", 600), "nether_quartz_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_ender_quartz", 600), "ender_quartz_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_meteor_crystal", 600), "meteor_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_resonating_crystal", 600), "resonating_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_entro_crystal", 600), "entro_crystal_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_redstone_crystal", 600), "redstone_crystal_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_quantum_crystal", 600), "quantum_crystal_seed");
        reg(event, new CrystalSeedItem(Tags.MOD_ID + ":purified_link_crystal", 600), "link_crystal_seed");

        // ==================== Dusts ====================
        reg(event, new Item(), "nether_quartz_dust");
        reg(event, new Item(), "resonating_crystal_dust");
        reg(event, new Item(), "redstone_crystal_dust");
        reg(event, new Item(), "quantum_crystal_dust");
        reg(event, new Item(), "link_crystal_dust");

        // ==================== Tools - Ender ====================
        reg(event, new EnderSwordItem(), "ender_sword");
        reg(event, new EnderPickaxeItem(), "ender_pickaxe");
        reg(event, new EnderAxeItem(), "ender_axe");
        reg(event, new EnderShovelItem(), "ender_shovel");
        reg(event, new EnderHoeItem(), "ender_hoe");

        // ==================== Tools - Meteor ====================
        reg(event, new MeteorSwordItem(), "meteor_sword");
        reg(event, new MeteorPickaxeItem(), "meteor_pickaxe");
        reg(event, new MeteorAxeItem(), "meteor_axe");
        reg(event, new MeteorShovelItem(), "meteor_shovel");
        reg(event, new MeteorHoeItem(), "meteor_hoe");

        // ==================== Tools - Resonating ====================
        reg(event, new ResonatingSwordItem(), "resonating_sword");
        reg(event, new ResonatingPickaxeItem(), "resonating_pickaxe");
        reg(event, new ResonatingAxeItem(), "resonating_axe");
        reg(event, new ResonatingShovelItem(), "resonating_shovel");
        reg(event, new ResonatingHoeItem(), "resonating_hoe");

        // ==================== Upgrades ====================
        reg(event, new EnderInterfaceUpgradeItem(), "ender_interface_upgrade");
        reg(event, new ExtendedEnderInterfaceUpgradeItem(), "extended_ender_interface_upgrade");
        reg(event, new ExtendedIntegratedInterfaceUpgradeItem(), "extended_integrated_interface_upgrade");
        reg(event, new ExtendedResonatingPatternProviderUpgradeItem(), "extended_resonating_pattern_provider_upgrade");
        reg(event, new IntegratedInterfaceUpgradeItem(), "integrated_interface_upgrade");
        reg(event, new MeteorPatternProviderUpgradeItem(), "meteor_pattern_provider_upgrade");
        reg(event, new PatternProviderUpgradeItem(), "pattern_provider_upgrade");
        reg(event, new ResonatingPatternProviderUpgradeItem(), "resonating_pattern_provider_upgrade");

        // ==================== Linkers & Memory Cards ====================
        reg(event, new EnderLinkerItem(), "ender_linker");
        reg(event, new MirrorLinkerItem(), "mirror_linker");
        reg(event, new ResonatingLinkerItem(), "resonating_linker");
        reg(event, new ResonatingMemoryCardItem(), "resonating_memory_card");
        reg(event, new ResonatingPatternConverterItem(), "resonating_pattern_converter");
        reg(event, new WirelessResonantTerminalItem(), "wireless_resonant_terminal");

        // ==================== Pattern Items ====================
        reg(event, new ResonatingPatternItem(), "resonating_pattern");
        reg(event, new ResonatingPatternProviderPartItem(), "resonating_pattern_provider_part");

        // ==================== Processors & Prints ====================
        reg(event, new Item(), "simple_circuit_print");
        reg(event, new Item(), "resonating_circuit_print");
        reg(event, new Item(), "blank_print_press");
        reg(event, new Item(), "ender_blank_print_press");
        reg(event, new Item(), "resonating_print_press");
        reg(event, new Item(), "simple_processor");
        reg(event, new Item(), "resonating_processor");

        // ==================== Misc ====================
        // 升级卡类物品必须用 fork 的 UpgradeCardItem，否则升级槽的 isUpgradeCardItem 校验不过插不进去
        reg(event, new ae2.items.materials.UpgradeCardItem(), "crystal_growth_card");
        reg(event, new ae2.items.materials.UpgradeCardItem(), "overload_card");
        reg(event, new Item(), "flour");
        reg(event, new Item(), "wooden_gear");

        // ==================== Part Items ====================
        reg(event, new SimplePatternProviderPartItem(), "simple_pattern_provider_part");
        reg(event, new MirrorPatternProviderPartItem(), "mirror_pattern_provider_part");
        reg(event, new MeteoritePatternProviderPartItem(), "meteorite_pattern_provider_part");
        reg(event, new EnderInterfacePartItem(), "ender_interface_part");
        reg(event, new IntegratedInterfacePartItem(), "integrated_interface_part");
        reg(event, new MERedstoneClockPartItem(), "me_redstone_clock_part");
        reg(event, new ResonantTemplateCodingTerminalPartItem(), "resonant_template_coding_terminal_part");

        // ==================== Extended Part Items ====================
        reg(event, new ExtendedEnderInterfacePartItem(), "extended_ender_interface_part");
        reg(event, new ExtendedIntegratedInterfacePartItem(), "extended_integrated_interface_part");
        reg(event, new ExtendedResonatingPatternProviderPartItem(), "extended_resonating_pattern_provider_part");

        YDreamAdditional.LOGGER.info("Registered standalone items");
    }

    private static void reg(RegistryEvent.Register<Item> event, Item item, String name) {
        item.setRegistryName(Tags.MOD_ID, name);
        item.setTranslationKey(name);
        item.setCreativeTab(YDreamCreativeTab.INSTANCE);
        event.getRegistry().register(item);
    }
}
