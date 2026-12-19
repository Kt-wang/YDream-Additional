package ydream_additional.container;

import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ydream_additional.tile.entropy.TileEntropyVariationChamber;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

public class ContainerEntropyVariationChamber extends AEBaseContainer {

    private final TileEntropyVariationChamber tile;

    public ContainerEntropyVariationChamber(InventoryPlayer playerInv, TileEntropyVariationChamber tile) {
        super(playerInv, tile);
        this.tile = tile;

        // Machine slots per AE2 style JSON
        this.addSlot(new MachineSlot(tile, 0, 46, 41), SlotSemantics.MACHINE_INPUT);
        for (int i = 0; i < TileEntropyVariationChamber.OUTPUT_SLOTS; i++) {
            this.addSlot(new MachineSlot(tile, 1 + i, 98 + i % 2 * 18, 32 + i / 2 * 18),
                    SlotSemantics.MACHINE_OUTPUT);
        }

        for (int i = 0; i < 4; i++) {
            this.addSlot(MachineSlot.upgrade(tile, i), SlotSemantics.UPGRADE);
        }

        // Player inventory
        // Player inventory: AE2 style bottom=84 -> y=94; hotbar bottom=26 -> y=152
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                this.addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 94 + r * 18), SlotSemantics.PLAYER_INVENTORY);
        for (int c = 0; c < 9; c++)
            this.addSlot(new Slot(playerInv, c, 8 + c * 18, 152), SlotSemantics.PLAYER_HOTBAR);
    }


    public java.util.List<Slot> getUpgradeSlots() {
        return getSlots(SlotSemantics.UPGRADE);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (net.minecraft.inventory.IContainerListener l : this.listeners) {
            l.sendWindowProperty(this, 0, tile.getField(0));
            l.sendWindowProperty(this, 1, tile.getField(1));
            l.sendWindowProperty(this, 2, tile.getField(2));
            l.sendWindowProperty(this, 3, tile.getField(3));
            l.sendWindowProperty(this, 4, tile.getField(4));
            l.sendWindowProperty(this, 5, tile.getField(5));
        }
    }

    @Override
    public void updateProgressBar(int id, int data) {
        tile.setField(id, data);
    }

    @Override
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p) { return true; }
}
