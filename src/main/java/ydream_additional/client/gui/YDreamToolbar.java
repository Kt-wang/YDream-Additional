package ydream_additional.client.gui;

import ydream_additional.client.gui.icon.MachineSprite;

/** 按 AE2 的间距排列，左侧贴条与外壳重合两像素。 */
public final class YDreamToolbar {
    public static final int SPACING = 22;

    private YDreamToolbar() {}

    public static int buttonX(int guiLeft) { return guiLeft - 16; }
    public static int iconButtonX(int guiLeft) { return buttonX(guiLeft) + 1; }
    public static int buttonY(int guiTop, int index) { return guiTop + 3 + index * SPACING; }

    public static void draw(int guiLeft, int guiTop, int buttonCount) {
        if (buttonCount <= 0) return;
        drawStrip(guiLeft - 19, guiTop, SPACING * buttonCount);
    }

    static void drawStrip(int x, int guiTop, int height) {
        MachineSprite.TOOLBAR_TOP.getBlitter().dest(x, guiTop).blit();
        MachineSprite.TOOLBAR_BODY.getBlitter().dest(x, guiTop + 2, 21, height).blit();
        MachineSprite.TOOLBAR_BOTTOM.getBlitter().dest(x, guiTop + 2 + height).blit();
    }
}
