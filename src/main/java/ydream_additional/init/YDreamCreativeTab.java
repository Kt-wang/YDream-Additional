package ydream_additional.init;

import ydream_additional.Tags;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class YDreamCreativeTab {
    public static final CreativeTabs INSTANCE = new CreativeTabs(Tags.MOD_ID) {
        @Override
        public ItemStack createIcon() {
            // 创造物品栏图标：ME末影广播装置
            return new ItemStack(net.minecraft.item.Item.getItemFromBlock(YDreamBlocks.ENDER_BROADCASTER));
        }
    };
}
