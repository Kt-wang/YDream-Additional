package ydream_additional.item.pattern;

import ydream_additional.me.part.MirrorPatternProviderPart;

public class MirrorPatternProviderPartItem extends YDreamPartItem<MirrorPatternProviderPart> {

    public MirrorPatternProviderPartItem() {
        setMaxStackSize(64);
        setTranslationKey("mirror_pattern_provider_part");
    }

    @Override
    public Class<MirrorPatternProviderPart> getPartClass() { return MirrorPatternProviderPart.class; }

    @Override
    public MirrorPatternProviderPart createPart() { return new MirrorPatternProviderPart(this); }
}
