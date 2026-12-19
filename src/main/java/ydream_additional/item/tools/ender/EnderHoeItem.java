package ydream_additional.item.tools.ender;

import ydream_additional.item.tools.YDreamToolType;
import ydream_additional.item.tools.LinkableTool;
import net.minecraft.item.ItemHoe;

public class EnderHoeItem extends ItemHoe implements LinkableTool {

    public EnderHoeItem() {
        super(YDreamToolType.ENDER.getToolMaterial());
        setTranslationKey("ender_hoe");
    }
}
