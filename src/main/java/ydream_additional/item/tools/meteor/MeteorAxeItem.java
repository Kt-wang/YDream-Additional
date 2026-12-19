package ydream_additional.item.tools.meteor;

import ydream_additional.item.tools.YDreamToolType;
import net.minecraft.item.ItemAxe;

// Meteor tools use their base stats and cannot link to an ME network.
public class MeteorAxeItem extends ItemAxe {
    public MeteorAxeItem() {
        // ItemAxe's damage/speed arguments are the final attribute values, not bonuses.
        super(YDreamToolType.METEOR.getToolMaterial(), 9.0F, -3.0F);
        setTranslationKey("meteor_axe");
    }
}
