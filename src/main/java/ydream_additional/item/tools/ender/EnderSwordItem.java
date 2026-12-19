package ydream_additional.item.tools.ender;

import ydream_additional.item.tools.YDreamToolType;
import ydream_additional.item.tools.LinkableTool;
import net.minecraft.item.ItemSword;

public class EnderSwordItem extends ItemSword implements LinkableTool {

    public EnderSwordItem() {
        super(YDreamToolType.ENDER.getToolMaterial());
        setTranslationKey("ender_sword");
    }
}
