package ydream_additional.item.pattern;

import ydream_additional.me.part.ResonantTemplateCodingTerminalPart;

public class ResonantTemplateCodingTerminalPartItem extends YDreamPartItem<ResonantTemplateCodingTerminalPart> {

    public ResonantTemplateCodingTerminalPartItem() {
        setMaxStackSize(64);
        setTranslationKey("resonant_template_coding_terminal_part");
    }

    @Override
    public Class<ResonantTemplateCodingTerminalPart> getPartClass() { return ResonantTemplateCodingTerminalPart.class; }

    @Override
    public ResonantTemplateCodingTerminalPart createPart() { return new ResonantTemplateCodingTerminalPart(this); }
}
