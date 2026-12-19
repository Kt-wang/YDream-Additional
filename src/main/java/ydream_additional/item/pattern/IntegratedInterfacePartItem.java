package ydream_additional.item.pattern;

import ydream_additional.me.part.IntegratedInterfacePart;

public class IntegratedInterfacePartItem extends YDreamPartItem<IntegratedInterfacePart> {

    public IntegratedInterfacePartItem() {
        setMaxStackSize(64);
        setTranslationKey("integrated_interface_part");
    }

    @Override
    public Class<IntegratedInterfacePart> getPartClass() { return IntegratedInterfacePart.class; }

    @Override
    public IntegratedInterfacePart createPart() { return new IntegratedInterfacePart(this); }
}
