package ydream_additional.client.gui.icon;

import ae2.client.gui.style.Blitter;
import net.minecraft.util.ResourceLocation;
import ydream_additional.Tags;

/** 机器专用图集，避免覆盖 AE2 或无线设备的公共控件。 */
public enum MachineSprite implements IButtonIcon {
    TOOLBAR_TOP(0, 0, 21, 2),
    TOOLBAR_BODY(0, 2, 21, 20),
    TOOLBAR_BOTTOM(0, 22, 21, 4),
    UPGRADE_TOP(24, 0, 24, 5),
    UPGRADE_SLOT(24, 5, 24, 18),
    UPGRADE_BOTTOM(24, 23, 24, 7),
    EMPTY_CARD(48, 0),
    EMPTY_CELL(64, 0),
    ENCODED_PATTERN(80, 0),
    BLANK_PATTERN(96, 0),
    CONVERT(112, 0),

    BUTTON(0, 32, 18, 20),
    ACTIVE(18, 32, 18, 20),
    BOTH(36, 32, 18, 20),
    INSERT(54, 32, 18, 20),
    EXTRACT(72, 32, 18, 20),
    NONE(90, 32, 18, 20),
    NUMBER_KEY(108, 32, 5, 20),
    SAVE_KEY(113, 32, 5, 20),

    BOTH_ICON(0, 72),
    INSERT_ICON(16, 72),
    EXTRACT_ICON(32, 72),
    NONE_ICON(48, 72),
    CONFIG(0, 96),
    HEAT(16, 96),
    COOL(32, 96),
    IMPORT(48, 96),
    EXPORT(64, 96),
    PULL_OFF(80, 96),
    PULL_ON(96, 96);

    private static final ResourceLocation ATLAS =
            new ResourceLocation(Tags.MOD_ID, "textures/gui/machine_controls.png");
    private final int x, y, w, h;

    MachineSprite(int x, int y) {
        this(x, y, 16, 16);
    }

    MachineSprite(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    @Override
    public Blitter getBlitter() {
        return Blitter.texture(ATLAS, 128, 128).src(x, y, w, h);
    }

    /** 横向平铺键帽中心，保留两侧各两像素的倒角。 */
    public void drawKey(int left, int top, int width, boolean hovered) {
        int v = hovered ? y + h : y;
        var part = getBlitter();
        var batch = part.beginBatch();
        part.src(x, v, 2, h).dest(left, top).appendTo(batch);
        part.src(x + 2, v, 1, h).dest(left + 2, top, width - 4, h).appendTo(batch);
        part.src(x + 3, v, 2, h).dest(left + width - 2, top).appendTo(batch);
        Blitter.endBatch();
    }

    /** 第二行是对应按钮的悬停状态。 */
    public void drawButton(int left, int top, boolean hovered) {
        Blitter.texture(ATLAS, 128, 128).src(x, hovered ? y + h : y, w, h)
                .dest(left, top).zOffset(2).blit();
    }
}
