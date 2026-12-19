package ydream_additional.util;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.List;

/** 整批模拟与提交时可跨输出槽合并，但空间不足时不能写入部分成品。 */
public final class MachineOutputHelper {
    private MachineOutputHelper() {}

    public static boolean insert(List<ItemStack> slots, int first, int end, ItemStack result) {
        if (result.isEmpty()) return false;
        int remaining = result.getCount();
        for (int i = first; i < end && remaining > 0; i++) {
            remaining -= space(slots.get(i), result);
        }
        if (remaining > 0) return false;

        remaining = result.getCount();
        // 优先填已有堆叠，避免小批量产出过早占满空槽。
        for (int pass = 0; pass < 2 && remaining > 0; pass++) {
            for (int i = first; i < end && remaining > 0; i++) {
                ItemStack out = slots.get(i);
                if (out.isEmpty() != (pass == 1)) continue;
                int count = Math.min(remaining, space(out, result));
                if (count <= 0) continue;
                if (out.isEmpty()) slots.set(i, ItemHandlerHelper.copyStackWithSize(result, count));
                else out.grow(count);
                remaining -= count;
            }
        }
        return true;
    }

    private static int space(ItemStack out, ItemStack result) {
        if (out.isEmpty()) return Math.min(64, result.getMaxStackSize());
        if (!ItemHandlerHelper.canItemStacksStack(out, result)) return 0;
        return Math.max(0, Math.min(64, out.getMaxStackSize()) - out.getCount());
    }
}
