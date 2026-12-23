package ydream_additional.init;

import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;
import ydream_additional.block.aggregator.CrystalAggregatorBlock;
import ydream_additional.block.crystal.CrystalGrowthChamberBlock;
import ydream_additional.block.decoration.BlockFufu;
import ydream_additional.block.drive.ResonatingDriveBlock;
import ydream_additional.block.ender.EnderBroadcasterBlock;
import ydream_additional.block.ender.EnderEmitterBlock;
import ydream_additional.block.entropy.EntropyVariationReactionChamberBlock;
import ydream_additional.block.etcher.CircuitBoardEtcherBlock;
import ydream_additional.block.grindstone.QuartzGrindstoneBlock;
import ydream_additional.block.integrated.IntegratedInterfaceBlock;
import ydream_additional.block.mirror.MirrorPatternProviderBlock;
import ydream_additional.block.ore.CertusQuartzOreBlock;
import ydream_additional.block.ore.ChargedCertusQuartzOreBlock;
import ydream_additional.block.clock.MERedstoneClockBlock;
import ydream_additional.block.pulverizer.CrystalPulverizerBlock;
import ydream_additional.block.resonating.ResonatingPatternProviderBlock;
import ydream_additional.block.vibration.CrystalVibrationChamberBlock;
import ydream_additional.item.ItemBlockFufu;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Block registration. Uses @SubscribeEvent on RegistryEvent.Register<Block>. */
public class YDreamBlocks {

    public static CrystalGrowthChamberBlock CRYSTAL_GROWTH_CHAMBER;
    public static CertusQuartzOreBlock CERTUS_QUARTZ_ORE;
    public static ChargedCertusQuartzOreBlock CHARGED_CERTUS_QUARTZ_ORE;
    public static CrystalPulverizerBlock CRYSTAL_PULVERIZER;
    public static CircuitBoardEtcherBlock CIRCUIT_BOARD_ETCHER;
    public static QuartzGrindstoneBlock QUARTZ_GRINDSTONE;
    public static CrystalVibrationChamberBlock CRYSTAL_VIBRATION_CHAMBER;
    public static CrystalAggregatorBlock CRYSTAL_AGGREGATOR;
    public static EntropyVariationReactionChamberBlock ENTROPY_VARIATION_CHAMBER;
    public static EnderBroadcasterBlock ENDER_BROADCASTER;
    public static EnderEmitterBlock ENDER_EMITTER;
    public static IntegratedInterfaceBlock INTEGRATED_INTERFACE;
    public static MirrorPatternProviderBlock MIRROR_PATTERN_PROVIDER;
    public static MERedstoneClockBlock ME_REDSTONE_CLOCK;
    public static ResonatingPatternProviderBlock RESONATING_PATTERN_PROVIDER;

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        CRYSTAL_GROWTH_CHAMBER = reg(event, new CrystalGrowthChamberBlock(), "crystal_growth_chamber");
        CERTUS_QUARTZ_ORE = reg(event, new CertusQuartzOreBlock(), "certus_quartz_ore");
        CHARGED_CERTUS_QUARTZ_ORE = reg(event, new ChargedCertusQuartzOreBlock(), "charged_certus_quartz_ore");
        CRYSTAL_PULVERIZER = reg(event, new CrystalPulverizerBlock(), "crystal_pulverizer");
        CIRCUIT_BOARD_ETCHER = reg(event, new CircuitBoardEtcherBlock(), "circuit_board_etcher");
        QUARTZ_GRINDSTONE = reg(event, new QuartzGrindstoneBlock(), "quartz_grindstone");
        CRYSTAL_VIBRATION_CHAMBER = reg(event, new CrystalVibrationChamberBlock(), "crystal_vibration_chamber");
        CRYSTAL_AGGREGATOR = reg(event, new CrystalAggregatorBlock(), "crystal_aggregator");
        ENTROPY_VARIATION_CHAMBER = reg(event, new EntropyVariationReactionChamberBlock(), "entropy_variation_chamber");
        ENDER_BROADCASTER = reg(event, new EnderBroadcasterBlock(), "ender_broadcaster");
        ENDER_EMITTER = reg(event, new EnderEmitterBlock(), "ender_emitter");
        INTEGRATED_INTERFACE = reg(event, new IntegratedInterfaceBlock(), "integrated_interface");
        MIRROR_PATTERN_PROVIDER = reg(event, new MirrorPatternProviderBlock(), "mirror_pattern_provider");
        ME_REDSTONE_CLOCK = reg(event, new MERedstoneClockBlock(), "me_redstone_clock");
        RESONATING_PATTERN_PROVIDER = reg(event, new ResonatingPatternProviderBlock(), "resonating_pattern_provider");
    }

    // Storage blocks + extended block forms
    public static Block SILICON_BLOCK;
    public static Block QUANTUM_CRYSTAL_BLOCK;
    public static Block REDSTONE_CRYSTAL_BLOCK;
    public static Block RESONATING_CRYSTAL_BLOCK;
    public static Block METEOR_CRYSTAL_BLOCK;
    public static Block ENDER_QUARTZ_BLOCK;
    public static Block CRYSTAL_GRID_BLOCK;
    public static Block SIMPLE_PATTERN_PROVIDER_BLOCK;
    public static Block METEORITE_PATTERN_PROVIDER_BLOCK;
    public static Block ENDER_INTERFACE_BLOCK;
    public static Block EX_ENDER_INTERFACE_BLOCK;
    public static Block EX_INTEGRATED_INTERFACE_BLOCK;
    public static Block EX_RESONATING_PATTERN_PROVIDER_BLOCK;
    public static Block RESONATING_DRIVE_BLOCK;
    public static BlockFufu YUZU_FUFU;

    @SubscribeEvent
    public static void registerExtraBlocks(RegistryEvent.Register<Block> event) {
        SILICON_BLOCK = reg(event, new Block(Material.ROCK).setHardness(3.0F).setResistance(5.0F), "silicon_block");
        QUANTUM_CRYSTAL_BLOCK = reg(event, new Block(Material.ROCK).setHardness(3.0F).setResistance(5.0F), "quantum_crystal_block");
        REDSTONE_CRYSTAL_BLOCK = reg(event, new Block(Material.ROCK).setHardness(3.0F).setResistance(5.0F), "redstone_crystal_block");
        RESONATING_CRYSTAL_BLOCK = reg(event, new Block(Material.ROCK).setHardness(3.0F).setResistance(5.0F), "resonating_crystal_block");
        METEOR_CRYSTAL_BLOCK = reg(event, new Block(Material.ROCK).setHardness(3.0F).setResistance(5.0F), "meteor_crystal_block");
        ENDER_QUARTZ_BLOCK = reg(event, new Block(Material.ROCK).setHardness(3.0F).setResistance(5.0F), "ender_quartz_block");
        CRYSTAL_GRID_BLOCK = reg(event, new Block(Material.ROCK).setHardness(3.0F).setResistance(5.0F), "crystal_grid_block");
        SIMPLE_PATTERN_PROVIDER_BLOCK = reg(event, new ydream_additional.block.mirror.SimplePatternProviderBlock(), "simple_pattern_provider");
        METEORITE_PATTERN_PROVIDER_BLOCK = reg(event, new ydream_additional.block.mirror.MeteoritePatternProviderBlock(), "meteorite_pattern_provider");
        ENDER_INTERFACE_BLOCK = reg(event, new ydream_additional.block.ender.EnderInterfaceBlock(), "ender_interface");
        EX_ENDER_INTERFACE_BLOCK = reg(event, new ydream_additional.block.ender.ExtendedEnderInterfaceBlock(), "extended_ender_interface");
        EX_INTEGRATED_INTERFACE_BLOCK = reg(event, new ydream_additional.block.integrated.ExtendedIntegratedInterfaceBlock(), "extended_integrated_interface");
        EX_RESONATING_PATTERN_PROVIDER_BLOCK = reg(event, new ydream_additional.block.resonating.ExtendedResonatingPatternProviderBlock(), "extended_resonating_pattern_provider");
        // 谐振ME驱动器（占位：无 TE/GUI，先让方块进世界）
        RESONATING_DRIVE_BLOCK = reg(event, new ResonatingDriveBlock(), "resonating_drive");
        YUZU_FUFU = reg(event, new BlockFufu(MapColor.ADOBE, 12, 16, 11.5), "yuzu_fufu");
    }

    private static <T extends Block> T reg(RegistryEvent.Register<Block> evt, T block, String name) {
        block.setRegistryName(Tags.MOD_ID, name);
        block.setTranslationKey(name);
        block.setCreativeTab(YDreamCreativeTab.INSTANCE);
        evt.getRegistry().register(block);
        return block;
    }

    @SubscribeEvent
    public static void registerItemBlocks(RegistryEvent.Register<Item> event) {
        YDreamAdditional.LOGGER.info("Registering item blocks...");
        regItem(event, CRYSTAL_GROWTH_CHAMBER, "crystal_growth_chamber");
        regItem(event, CERTUS_QUARTZ_ORE, "certus_quartz_ore");
        regItem(event, CHARGED_CERTUS_QUARTZ_ORE, "charged_certus_quartz_ore");
        regItem(event, CRYSTAL_PULVERIZER, "crystal_pulverizer");
        regItem(event, CIRCUIT_BOARD_ETCHER, "circuit_board_etcher");
        regItem(event, QUARTZ_GRINDSTONE, "quartz_grindstone");
        regItem(event, CRYSTAL_VIBRATION_CHAMBER, "crystal_vibration_chamber");
        regItem(event, CRYSTAL_AGGREGATOR, "crystal_aggregator");
        regItem(event, ENTROPY_VARIATION_CHAMBER, "entropy_variation_chamber");
        regItem(event, ENDER_BROADCASTER, "ender_broadcaster");
        regItem(event, ENDER_EMITTER, "ender_emitter");
        regItem(event, INTEGRATED_INTERFACE, "integrated_interface");
        regItem(event, MIRROR_PATTERN_PROVIDER, "mirror_pattern_provider");
        regItem(event, ME_REDSTONE_CLOCK, "me_redstone_clock");
        // 谐振供应器用自定义方块物品（手持可标记目标）
        regCustomItem(event, new ydream_additional.item.pattern.ResonatingPatternProviderBlockItem(RESONATING_PATTERN_PROVIDER),
            "resonating_pattern_provider");
        regItem(event, SILICON_BLOCK, "silicon_block");
        regItem(event, QUANTUM_CRYSTAL_BLOCK, "quantum_crystal_block");
        regItem(event, REDSTONE_CRYSTAL_BLOCK, "redstone_crystal_block");
        regItem(event, RESONATING_CRYSTAL_BLOCK, "resonating_crystal_block");
        regItem(event, METEOR_CRYSTAL_BLOCK, "meteor_crystal_block");
        regItem(event, ENDER_QUARTZ_BLOCK, "ender_quartz_block");
        regItem(event, CRYSTAL_GRID_BLOCK, "crystal_grid_block");
        regItem(event, SIMPLE_PATTERN_PROVIDER_BLOCK, "simple_pattern_provider");
        regItem(event, METEORITE_PATTERN_PROVIDER_BLOCK, "meteorite_pattern_provider");
        regItem(event, ENDER_INTERFACE_BLOCK, "ender_interface");
        regItem(event, EX_ENDER_INTERFACE_BLOCK, "extended_ender_interface");
        regItem(event, EX_INTEGRATED_INTERFACE_BLOCK, "extended_integrated_interface");
        regItem(event, EX_RESONATING_PATTERN_PROVIDER_BLOCK, "extended_resonating_pattern_provider");
        regItem(event, RESONATING_DRIVE_BLOCK, "resonating_drive");
        regCustomItem(event, new ItemBlockFufu(YUZU_FUFU), "yuzu_fufu");
    }

    private static void regItem(RegistryEvent.Register<Item> event, Block block, String name) {
        if (block == null) { YDreamAdditional.LOGGER.error("Block is null for {}", name); return; }
        ItemBlock item = new ItemBlock(block);
        item.setRegistryName(Tags.MOD_ID, name);
        item.setCreativeTab(YDreamCreativeTab.INSTANCE);
        event.getRegistry().register(item);
    }

    private static void regCustomItem(RegistryEvent.Register<Item> event, Item item, String name) {
        item.setRegistryName(Tags.MOD_ID, name);
        item.setCreativeTab(YDreamCreativeTab.INSTANCE);
        event.getRegistry().register(item);
    }
}
