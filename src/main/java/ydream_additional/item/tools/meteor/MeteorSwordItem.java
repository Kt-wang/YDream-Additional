package ydream_additional.item.tools.meteor;

import ydream_additional.item.tools.YDreamToolType;
import net.minecraft.item.ItemSword;

// Meteor tools use their base stats and cannot link to an ME network.
public class MeteorSwordItem extends ItemSword {
    public MeteorSwordItem() {
        super(YDreamToolType.METEOR.getToolMaterial());
        setTranslationKey("meteor_sword");
    }
}
