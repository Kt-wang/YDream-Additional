package ydream_additional.util;

/** 机器升级栏的尺寸由容器和客户端共用。槽位坐标指向 16 像素图标的左上角。 */
public final class YDreamUpgradeLayout {
    public static final int SLOT_SIZE = 18;
    public static final int LEFT_PADDING = 3;
    public static final int RIGHT_PADDING = 3;
    public static final int TOP_PADDING = 5;
    public static final int BOTTOM_PADDING = 7;
    public static final int PANEL_WIDTH = LEFT_PADDING + SLOT_SIZE + RIGHT_PADDING;
    public static final int PANEL_X = 1;
    public static final int SLOT_Y = TOP_PADDING + 1;

    public static int slotX(int guiWidth) {
        return guiWidth + PANEL_X + LEFT_PADDING + 1;
    }

    private YDreamUpgradeLayout() {}
}
