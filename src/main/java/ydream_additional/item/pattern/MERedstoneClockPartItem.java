package ydream_additional.item.pattern;

import ydream_additional.me.part.MERedstoneClockPart;

public class MERedstoneClockPartItem extends YDreamPartItem<MERedstoneClockPart> {

    public MERedstoneClockPartItem() {
        setMaxStackSize(64);
        setTranslationKey("me_redstone_clock_part");
    }

    @Override
    public Class<MERedstoneClockPart> getPartClass() { return MERedstoneClockPart.class; }

    @Override
    public MERedstoneClockPart createPart() { return new MERedstoneClockPart(this); }
}
