package ydream_additional.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import ydream_additional.container.ContainerCircuitBoardEtcher;
import ydream_additional.tile.etcher.TileCircuitBoardEtcher;

public class GuiCircuitBoardEtcher extends GuiMachine<ContainerCircuitBoardEtcher, TileCircuitBoardEtcher> implements IUpgradePanelGui {
    public GuiCircuitBoardEtcher(InventoryPlayer playerInv, TileCircuitBoardEtcher tile) {
        super(new ContainerCircuitBoardEtcher(playerInv, tile), tile, "circuit_board_etcher", 178);
        upgradePanel(menu.getUpgradeSlots(), true);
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
        // 蚀刻光束从上下两端向中心汇合。
        if (progress > 0) {
            int fill = Math.max(1, progress * 33 / 100);
            int top = (fill + 1) / 2, bottom = fill / 2;
            drawTexturedModalRect(guiLeft + 77, guiTop + 34, 199, 0, 22, top);
            if (bottom > 0) drawTexturedModalRect(guiLeft + 77, guiTop + 67 - bottom, 199, 33 - bottom, 22, bottom);
        }
        drawEnergy(133, 40, energy);
    }
}
