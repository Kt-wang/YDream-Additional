package ydream_additional.item.pattern;

import ydream_additional.me.part.ExtendedEnderInterfacePart;

public class ExtendedEnderInterfacePartItem extends YDreamPartItem<ExtendedEnderInterfacePart> {

    public ExtendedEnderInterfacePartItem() {
        setMaxStackSize(64);
        setTranslationKey("extended_ender_interface_part");
    }

    @Override
    public Class<ExtendedEnderInterfacePart> getPartClass() {
        return ExtendedEnderInterfacePart.class;
    }

    @Override
    public ExtendedEnderInterfacePart createPart() {
        return new ExtendedEnderInterfacePart(this);
    }
}
