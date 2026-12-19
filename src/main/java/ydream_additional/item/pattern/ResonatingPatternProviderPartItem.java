package ydream_additional.item.pattern;

import ydream_additional.me.part.ResonatingPatternProviderPart;

public class ResonatingPatternProviderPartItem extends YDreamPartItem<ResonatingPatternProviderPart> {

    public ResonatingPatternProviderPartItem() {
        setMaxStackSize(64);
        setTranslationKey("resonating_pattern_provider_part");
    }

    @Override
    public Class<ResonatingPatternProviderPart> getPartClass() { return ResonatingPatternProviderPart.class; }

    @Override
    public ResonatingPatternProviderPart createPart() { return new ResonatingPatternProviderPart(this); }
}
