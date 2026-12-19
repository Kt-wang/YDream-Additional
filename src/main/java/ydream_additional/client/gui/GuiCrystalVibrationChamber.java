package ydream_additional.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import ydream_additional.container.ContainerCrystalVibrationChamber;
import ydream_additional.tile.vibration.TileCrystalVibrationChamber;

public class GuiCrystalVibrationChamber extends GuiMachine<ContainerCrystalVibrationChamber, TileCrystalVibrationChamber> implements IUpgradePanelGui {
    public GuiCrystalVibrationChamber(InventoryPlayer playerInv, TileCrystalVibrationChamber tile) {
        super(new ContainerCrystalVibrationChamber(playerInv, tile), tile, "crystal_vibration_chamber", 168);
        upgradePanel(menu.getUpgradeSlots(), false);
    }

    @Override
    protected int progressPercent() {
        int maximum = tile.getField(2);
        return maximum > 0 ? Math.clamp(100L * tile.getField(0) / maximum, 0, 100) : 0;
    }

    @Override
    protected String activityKey() {
        return "fuel";
    }

    @Override
    protected int energyPercent() {
        return tile.getClientEnergyPct();
    }

    @Override
    protected void drawProcess(int progress, int energy) {
        drawVertical(81, 20, 176, 0, 14, 14, progress);
        drawEnergy(101, 36, energy);
    }
}
