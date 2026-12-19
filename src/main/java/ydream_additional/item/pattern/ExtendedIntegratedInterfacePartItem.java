package ydream_additional.item.pattern;

import ydream_additional.me.part.ExtendedIntegratedInterfacePart;

public class ExtendedIntegratedInterfacePartItem extends YDreamPartItem<ExtendedIntegratedInterfacePart> {

    public ExtendedIntegratedInterfacePartItem() {
        setMaxStackSize(64);
        setTranslationKey("extended_integrated_interface_part");
    }

    @Override
    public Class<ExtendedIntegratedInterfacePart> getPartClass() {
        return ExtendedIntegratedInterfacePart.class;
    }

    @Override
    public ExtendedIntegratedInterfacePart createPart() {
        return new ExtendedIntegratedInterfacePart(this);
    }
}
