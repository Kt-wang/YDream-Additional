package ydream_additional.item.pattern;

import ydream_additional.me.part.SimplePatternProviderPart;

public class SimplePatternProviderPartItem extends YDreamPartItem<SimplePatternProviderPart> {

    public SimplePatternProviderPartItem() {
        setMaxStackSize(64);
        setTranslationKey("simple_pattern_provider_part");
    }

    @Override
    public Class<SimplePatternProviderPart> getPartClass() { return SimplePatternProviderPart.class; }

    @Override
    public SimplePatternProviderPart createPart() { return new SimplePatternProviderPart(this); }
}
