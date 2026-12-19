package ydream_additional.item.tools.meteor;

import ydream_additional.item.tools.YDreamToolType;
import net.minecraft.item.ItemPickaxe;

// Meteor tools use their base stats and cannot link to an ME network.
public class MeteorPickaxeItem extends ItemPickaxe {
    public MeteorPickaxeItem() {
        super(YDreamToolType.METEOR.getToolMaterial());
        setTranslationKey("meteor_pickaxe");
    }
}
