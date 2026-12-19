/*
 * Defines tool material tiers for crystal tools.
 */
package ydream_additional.item.tools;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

public enum YDreamToolType {

    // 末影和陨石工具能开采原版最高等级的方块。谐振工具将等级提高到 10，兼容其他模组的高等级矿石。
    // 谐振工具沿用金工具的挖掘速度，耐久为陨石工具的两倍。
    METEOR("meteor", 1827, 9.0F, 3.0F, 3, 30),
    ENDER("ender", 1561, 8.0F, 3.0F, 3, 30),
    RESONATING("resonating", 3654, 12.0F, 3.0F, 10, 50);

    private final String name;
    private final Item.ToolMaterial toolMaterial;

    YDreamToolType(String name, int maxUses, float efficiency, float attackDamage, int harvestLevel, int enchantability) {
        this.name = name;
        this.toolMaterial = EnumHelper.addToolMaterial(
                "ydream_additional_" + name,
                harvestLevel,
                maxUses,
                efficiency,
                attackDamage,
                enchantability
        );
    }

    public String getName() {
        return name;
    }

    public Item.ToolMaterial getToolMaterial() {
        return toolMaterial;
    }

    /**
     * Get the repair item stack for this tool type.
     * Actual crystal item reference is wired via the init system.
     */
    public ItemStack getRepairItemStack() {
        // Wired by RegistryHandler.init() once the purified crystals are registered.
        return toolMaterial.getRepairItemStack();
    }
}
