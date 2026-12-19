package ydream_additional.item.pattern;

import ydream_additional.me.part.MeteoritePatternProviderPart;

public class MeteoritePatternProviderPartItem extends YDreamPartItem<MeteoritePatternProviderPart> {

    public MeteoritePatternProviderPartItem() {
        setMaxStackSize(64);
        setTranslationKey("meteorite_pattern_provider_part");
    }

    @Override
    public Class<MeteoritePatternProviderPart> getPartClass() { return MeteoritePatternProviderPart.class; }

    @Override
    public MeteoritePatternProviderPart createPart() { return new MeteoritePatternProviderPart(this); }
}
