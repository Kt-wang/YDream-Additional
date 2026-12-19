package ydream_additional.item.pattern;

import ydream_additional.me.part.EnderInterfacePart;

public class EnderInterfacePartItem extends YDreamPartItem<EnderInterfacePart> {

    public EnderInterfacePartItem() {
        setMaxStackSize(64);
        setTranslationKey("ender_interface_part");
    }

    @Override
    public Class<EnderInterfacePart> getPartClass() { return EnderInterfacePart.class; }

    @Override
    public EnderInterfacePart createPart() { return new EnderInterfacePart(this); }
}
