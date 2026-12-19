package ydream_additional.item.tools.meteor;

import ydream_additional.item.tools.YDreamToolType;
import net.minecraft.item.ItemSpade;

// Meteor tools use their base stats and cannot link to an ME network.
public class MeteorShovelItem extends ItemSpade {
    public MeteorShovelItem() {
        super(YDreamToolType.METEOR.getToolMaterial());
        setTranslationKey("meteor_shovel");
    }
}
