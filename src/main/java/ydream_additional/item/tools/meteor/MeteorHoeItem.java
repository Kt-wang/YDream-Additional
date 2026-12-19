package ydream_additional.item.tools.meteor;

import ydream_additional.item.tools.YDreamToolType;
import net.minecraft.item.ItemHoe;

// Meteor tools use their base stats and cannot link to an ME network.
public class MeteorHoeItem extends ItemHoe {
    public MeteorHoeItem() {
        super(YDreamToolType.METEOR.getToolMaterial());
        setTranslationKey("meteor_hoe");
    }
}
