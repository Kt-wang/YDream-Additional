package ydream_additional.container;

import ydream_additional.machine.IUpgradeSlotsHost;
import ydream_additional.util.YDreamUpgradeLayout;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** 1.12 的原版 Slot 不会自动调用 IInventory 的放入校验。手动取出则仍遵循原版行为。 */
final class MachineSlot extends Slot {
    private final boolean upgrade;

    MachineSlot(IInventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
        upgrade = inventory instanceof IUpgradeSlotsHost host && host.getUpgradeSlotStart() >= 0
                && index >= host.getUpgradeSlotStart();
    }

    static <T extends IInventory & IUpgradeSlotsHost> MachineSlot upgrade(T machine, int offset) {
        return new MachineSlot(machine, machine.getUpgradeSlotStart() + offset, YDreamUpgradeLayout.slotX(176),
                YDreamUpgradeLayout.SLOT_Y + offset * YDreamUpgradeLayout.SLOT_SIZE);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return inventory.isItemValidForSlot(getSlotIndex(), stack);
    }

    @Override
    public int getSlotStackLimit() {
        return upgrade ? 1 : super.getSlotStackLimit();
    }
}
