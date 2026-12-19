package ydream_additional.item.tools.ender;

import ydream_additional.item.tools.YDreamToolType;
import ydream_additional.item.tools.LinkableTool;
import net.minecraft.item.ItemSpade;

public class EnderShovelItem extends ItemSpade implements LinkableTool {

    public EnderShovelItem() {
        super(YDreamToolType.ENDER.getToolMaterial());
        setTranslationKey("ender_shovel");
    }
}
