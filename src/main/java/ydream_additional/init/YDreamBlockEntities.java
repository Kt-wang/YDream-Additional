package ydream_additional.init;

import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;
import ydream_additional.tile.aggregator.TileCrystalAggregator;
import ydream_additional.tile.crystal.TileCrystalGrowthChamber;
import ydream_additional.tile.ender.TileEnderBroadcaster;
import ydream_additional.tile.ender.TileEnderEmitter;
import ydream_additional.tile.ender.TileEnderInterface;
import ydream_additional.tile.ender.TileExtendedEnderInterface;
import ydream_additional.tile.entropy.TileEntropyVariationChamber;
import ydream_additional.tile.etcher.TileCircuitBoardEtcher;
import ydream_additional.tile.grindstone.TileQuartzGrindstone;
import ydream_additional.tile.integrated.TileExtendedIntegratedInterface;
import ydream_additional.tile.integrated.TileIntegratedInterface;
import ydream_additional.tile.mirror.TileMeteoritePatternProvider;
import ydream_additional.tile.mirror.TileMirrorPatternProvider;
import ydream_additional.tile.mirror.TileSimplePatternProvider;
import ydream_additional.tile.clock.TileMERedstoneClock;
import ydream_additional.tile.pulverizer.TileCrystalPulverizer;
import ydream_additional.tile.resonating.TileExtendedResonatingPatternProvider;
import ydream_additional.tile.resonating.TileResonatingPatternProvider;
import ydream_additional.tile.storage.TileResonatingDrive;
import ydream_additional.tile.vibration.TileCrystalVibrationChamber;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class YDreamBlockEntities {

    public static void register() {
        reg(TileCrystalGrowthChamber.class, "crystal_growth_chamber");
        reg(TileCrystalAggregator.class, "crystal_aggregator");
        reg(TileCircuitBoardEtcher.class, "circuit_board_etcher");
        reg(TileQuartzGrindstone.class, "quartz_grindstone");
        reg(TileCrystalPulverizer.class, "crystal_pulverizer");
        reg(TileCrystalVibrationChamber.class, "crystal_vibration_chamber");
        reg(TileEnderBroadcaster.class, "ender_broadcaster");
        reg(TileEnderEmitter.class, "ender_emitter");
        reg(TileEnderInterface.class, "ender_interface");
        reg(TileExtendedEnderInterface.class, "extended_ender_interface");
        reg(TileIntegratedInterface.class, "integrated_interface");
        reg(TileExtendedIntegratedInterface.class, "extended_integrated_interface");
        reg(TileMirrorPatternProvider.class, "mirror_pattern_provider");
        reg(TileMeteoritePatternProvider.class, "meteorite_pattern_provider");
        reg(TileSimplePatternProvider.class, "simple_pattern_provider");
        reg(TileMERedstoneClock.class, "me_redstone_clock");
        reg(TileResonatingPatternProvider.class, "resonating_pattern_provider");
        reg(TileExtendedResonatingPatternProvider.class, "extended_resonating_pattern_provider");
        reg(TileEntropyVariationChamber.class, "entropy_variation_chamber");
        reg(TileResonatingDrive.class, "resonating_drive");
        YDreamAdditional.LOGGER.info("Registered {} tile entities", 17);
    }

    private static void reg(Class<? extends net.minecraft.tileentity.TileEntity> cls, String name) {
        GameRegistry.registerTileEntity(cls, Tags.MOD_ID + ":" + name);
    }
}
