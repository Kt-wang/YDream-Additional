package ydream_additional.item.tools.ender;

import ydream_additional.item.tools.YDreamToolType;
import ydream_additional.item.tools.LinkableTool;
import net.minecraft.item.ItemPickaxe;

public class EnderPickaxeItem extends ItemPickaxe implements LinkableTool {

    public EnderPickaxeItem() {
        super(YDreamToolType.ENDER.getToolMaterial());
        setTranslationKey("ender_pickaxe");
    }
}
