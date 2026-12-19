package ydream_additional.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import ydream_additional.container.ContainerQuartzGrindstone;
import ydream_additional.tile.grindstone.TileQuartzGrindstone;

public class GuiQuartzGrindstone extends GuiMachine<ContainerQuartzGrindstone, TileQuartzGrindstone> {
    public GuiQuartzGrindstone(InventoryPlayer playerInv, TileQuartzGrindstone tile) {
        super(new ContainerQuartzGrindstone(playerInv, tile), tile, "quartz_grindstone", 178);
    }

    @Override
    protected int progressPercent() {
        return menu.getProgressPct();
    }

    @Override
    protected void drawProcess(int progress, int energy) {
        drawHorizontal(75, 66, 176, 0, 26, 6, progress);
    }
}
