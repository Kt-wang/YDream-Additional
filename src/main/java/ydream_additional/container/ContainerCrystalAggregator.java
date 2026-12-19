package ydream_additional.container;

import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.tile.aggregator.TileCrystalAggregator;
import ydream_additional.util.UpgradeCardHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ContainerCrystalAggregator extends AEBaseContainer {

    private final TileCrystalAggregator tile;
    private int progressPct;

    public int getProgressPct() { return progressPct; }

    public ContainerCrystalAggregator(InventoryPlayer playerInv, TileCrystalAggregator tile) {
        super(playerInv, tile);
        this.tile = tile;

        // Machine slots — 3 inputs + 1 output
        // 坐标对齐 textures/gui/crystal_aggregator.png 里烤进去的槽位框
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
        // 加速卡也是超频卡配方的原料。只约束 Shift 安装，保留手动和自动投料。
        if (fromPlayerSide && getSlotSemantic(slot) == SlotSemantics.MACHINE_INPUT
                && UpgradeCardHelper.getMaxInstallable(stack, Item.getItemFromBlock(YDreamBlocks.CRYSTAL_AGGREGATOR)) > 0) {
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
            // 窗口属性只有有符号 16 位，直接发 51200 AE 会在客户端变成负数。
            l.sendWindowProperty(this, 0, (int) (100L * tile.getRecipeProgress() / tile.getMaxProgress()));
            l.sendWindowProperty(this, 1, tile.getField(1));
        }
    }

    @Override
    public void updateProgressBar(int id, int data) {
        if (id == 0) progressPct = Math.clamp(data, 0, 100);
        else tile.setField(id, data);
    }

    @Override
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer p) { return true; }
}
