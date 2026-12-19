package ydream_additional.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import ydream_additional.container.ContainerCrystalGrowthChamber;
import ydream_additional.tile.crystal.TileCrystalGrowthChamber;

public class GuiCrystalGrowthChamber extends GuiMachine<ContainerCrystalGrowthChamber, TileCrystalGrowthChamber> implements IUpgradePanelGui {
    public GuiCrystalGrowthChamber(InventoryPlayer playerInv, TileCrystalGrowthChamber tile) {
        super(new ContainerCrystalGrowthChamber(playerInv, tile), tile, "crystal_growth_chamber", 224);
        upgradePanel(menu.getUpgradeSlots(), false);
    }

    @Override
    protected String activityKey() {
        return "occupied";
    }

    @Override
    protected String activityText() {
        int capacity = tile.getUpgradeSlotStart();
        int occupied = 0;
        for (int i = 0; i < capacity; i++) {
            if (menu.getSlot(i).getHasStack()) occupied++;
        }
        return occupied + "/" + capacity;
    }
}
