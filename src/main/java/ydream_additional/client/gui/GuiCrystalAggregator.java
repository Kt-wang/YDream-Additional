package ydream_additional.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import ydream_additional.container.ContainerCrystalAggregator;
import ydream_additional.tile.aggregator.TileCrystalAggregator;

public class GuiCrystalAggregator extends GuiMachine<ContainerCrystalAggregator, TileCrystalAggregator> implements IUpgradePanelGui {
    public GuiCrystalAggregator(InventoryPlayer playerInv, TileCrystalAggregator tile) {
        super(new ContainerCrystalAggregator(playerInv, tile), tile, "crystal_aggregator", 178);
        upgradePanel(menu.getUpgradeSlots(), false);
    }

    @Override
    protected int progressPercent() {
        return menu.getProgressPct();
    }

    @Override
    protected int energyPercent() {
        return tile.getClientEnergyPct();
    }

    @Override
    protected void drawProcess(int progress, int energy) {
        drawHorizontal(77, 34, 199, 0, 22, 33, progress);
        drawEnergy(133, 40, energy);
    }
}
