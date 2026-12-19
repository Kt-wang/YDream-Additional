package ydream_additional.item.tools.ender;

import ydream_additional.item.tools.YDreamToolType;
import ydream_additional.item.tools.LinkableTool;
import net.minecraft.item.ItemAxe;

public class EnderAxeItem extends ItemAxe implements LinkableTool {

    public EnderAxeItem() {
        // ItemAxe's damage/speed arguments are the final attribute values, not bonuses.
        super(YDreamToolType.ENDER.getToolMaterial(), 8.0F, -3.0F);
        setTranslationKey("ender_axe");
    }
}
