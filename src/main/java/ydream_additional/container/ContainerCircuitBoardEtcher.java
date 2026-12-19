package ydream_additional.container;

import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.tile.etcher.TileCircuitBoardEtcher;
import ydream_additional.util.UpgradeCardHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ContainerCircuitBoardEtcher extends AEBaseContainer {

    private final TileCircuitBoardEtcher tile;

    public ContainerCircuitBoardEtcher(InventoryPlayer playerInv, TileCircuitBoardEtcher tile) {
        super(playerInv, tile);
        this.tile = tile;

        // Machine slots per AE2 style JSON
        this.addSlot(new MachineSlot(tile, 0, 53, 22), SlotSemantics.MACHINE_INPUT);
        this.addSlot(new MachineSlot(tile, 1, 53, 40), SlotSemantics.MACHINE_INPUT);
        this.addSlot(new MachineSlot(tile, 2, 53, 58), SlotSemantics.MACHINE_INPUT);
        this.addSlot(new MachineSlot(tile, 3, 109, 41), SlotSemantics.MACHINE_OUTPUT);

        for (int i = 0; i < 4; i++) {
            this.addSlot(MachineSlot.upgrade(tile, i), SlotSemantics.UPGRADE);
        }

        // Player inventory
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                this.addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 94 + r * 18), SlotSemantics.PLAYER_INVENTORY);
        for (int c = 0; c < 9; c++)
            this.addSlot(new Slot(playerInv, c, 8 + c * 18, 152), SlotSemantics.PLAYER_HOTBAR);
    }

    @Override
    protected boolean isValidQuickMoveDestination(Slot slot, ItemStack stack, boolean fromPlayerSide) {
        if (fromPlayerSide && getSlotSemantic(slot) == SlotSemantics.MACHINE_INPUT
                && UpgradeCardHelper.getMaxInstallable(stack, Item.getItemFromBlock(YDreamBlocks.CIRCUIT_BOARD_ETCHER)) > 0) {
            return false;
        }
        return super.isValidQuickMoveDestination(slot, stack, fromPlayerSide);
    }

    public java.util.List<Slot> getUpgradeSlots() {
        return this.inventorySlots.subList(4, 8);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (net.minecraft.inventory.IContainerListener l : this.listeners) {
            l.sendWindowProperty(this, 0, tile.getField(0));
            l.sendWindowProperty(this, 1, tile.getField(1));
        }
    }

    @Override
    public void updateProgressBar(int id, int data) {
        tile.setField(id, data);
    }

    @Override
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p) { return true; }
}
