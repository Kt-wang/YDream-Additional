/*
 * 机器自动化的物品能力视图：插入走 IInventory.isItemValidForSlot（InvWrapper 原生语义），
 * 提取按槽位谓词限制（防止样板供应器把未加工的原料又抽回去）。
 */
package ydream_additional.util;

import ydream_additional.machine.IUpgradeSlotsHost;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.RangedWrapper;

import java.util.function.IntPredicate;

public class MachineItemHandler extends RangedWrapper {

    private final IntPredicate extractable;

    /**
     * @param inv         机器库存
     * @param extractable 允许被自动化提取的槽位（输出槽）
     */
    public MachineItemHandler(IInventory inv, IntPredicate extractable) {
        // 升级槽与原料共用 IInventory，但不属于对外暴露的工作库存。
        super(new InvWrapper(inv), 0, workSlots(inv));
        this.extractable = extractable;
    }

    private static int workSlots(IInventory inv) {
        if (inv instanceof IUpgradeSlotsHost host && host.getUpgradeSlotStart() >= 0) {
            return host.getUpgradeSlotStart();
        }
        return inv.getSizeInventory();
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return slot >= 0 && slot < getSlots() && extractable.test(slot)
                ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }
}
