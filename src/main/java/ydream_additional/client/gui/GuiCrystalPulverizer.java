package ydream_additional.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import ydream_additional.container.ContainerCrystalPulverizer;
import ydream_additional.tile.pulverizer.TileCrystalPulverizer;

public class GuiCrystalPulverizer extends GuiMachine<ContainerCrystalPulverizer, TileCrystalPulverizer> implements IUpgradePanelGui {
    public GuiCrystalPulverizer(InventoryPlayer playerInv, TileCrystalPulverizer tile) {
        super(new ContainerCrystalPulverizer(playerInv, tile), tile, "crystal_pulverizer_menu", 178);
        upgradePanel(menu.getUpgradeSlots(), false);
    }

    @Override
    protected int progressPercent() {
        return tile.getClientProgressPct();
    }

    @Override
    protected int energyPercent() {
        return tile.getClientEnergyPct();
    }

    @Override
    protected void drawProcess(int progress, int energy) {
        drawHorizontal(71, 41, 176, 16, 22, 16, progress);
        drawEnergy(136, 40, energy);
    }
}
