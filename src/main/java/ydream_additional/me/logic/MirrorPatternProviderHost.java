package ydream_additional.me.logic;

import ae2.helpers.patternprovider.PatternProviderLogicHost;

public interface MirrorPatternProviderHost extends PatternProviderLogicHost {

    MirrorPatternProviderLogic getMirroringLogic();

    void markForLogicClientUpdate();

    @Override
    default boolean isVisibleInTerminal() {
        return false;
    }
}
