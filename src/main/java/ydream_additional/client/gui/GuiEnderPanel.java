package ydream_additional.client.gui;

import ydream_additional.Tags;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** 主屏和频段子菜单共用的暮紫面板。命中区域和前景绘制都使用容器相对坐标。 */
abstract class GuiEnderPanel extends GuiContainer {
    protected static final int TEXT = 0xd0cddd, MUTED = 0xa4a3b7, PURPLE = 0xb89ddb;
    protected static final int TEAL = 0x78c4b3, AMBER = 0xd9ae78, BUTTON = 0xc8c6d8;
    protected static final int TITLE = 0xc4c3d1, WARNING = 0xd99196;
    protected final ResourceLocation background;
    protected int mouseX, mouseY;
    protected String tooltip;

    protected record Area(int x, int y, int w, int h) {
        boolean contains(int px, int py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    GuiEnderPanel(Container container, String texture, int width, int height) {
        super(container);
        xSize = width;
        ySize = height;
        background = new ResourceLocation(Tags.MOD_ID, "textures/gui/" + texture + ".png");
    }

    protected static String channelLimit(long value) {
        return value >= Integer.MAX_VALUE ? "∞" : Long.toString(value);
    }

    protected static String caption(String key, Object... args) {
        return I18n.format("ydream_additional.gui.ender." + key, args);
    }

    @Override
    protected final void drawGuiContainerBackgroundLayer(float partialTicks, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(background);
        if (xSize > 256) {
            drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, xSize, ySize, 512, 256);
        } else {
            drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        }
    }

    protected boolean hovered(Area area) {
        return area.contains(mouseX, mouseY);
    }

    protected final void hint(String text) {
        tooltip = text;
    }

    protected final void fit(String text, int x, int y, int width, int color) {
        if (fontRenderer.getStringWidth(text) > width) {
            if (hovered(new Area(x, y, width, 10))) hint(text);
            text = fontRenderer.trimStringToWidth(text, Math.max(0, width - fontRenderer.getStringWidth("..."))) + "...";
        }
        fontRenderer.drawString(text, x, y, color);
    }

    protected final void centered(String text, Area area, int color) {
        int width = Math.min(area.w - 2, fontRenderer.getStringWidth(text));
        fit(text, area.x + (area.w - width) / 2, area.y + (area.h - 8) / 2, width, color);
    }

    protected final void stepButton(Area area, String text) {
        int x = area.x, y = area.y, right = x + area.w, bottom = y + area.h;
        boolean hover = hovered(area);
        drawRect(x, y, right, bottom, hover ? 0xff48415d : 0xff333142);
        drawRect(x, y, right, y + 1, hover ? 0xff896bb0 : 0xff4b485d);
        centered(text, area, hover ? TEXT : BUTTON);
    }

    protected final void drawSwitch(int x, int y, boolean on) {
        int track = on ? 0xff735992 : 0xff464454;
        drawRect(x + 1, y, x + 14, y + 8, track);
        drawRect(x, y + 1, x + 15, y + 7, track);
        int thumb = x + (on ? 8 : 1);
        drawRect(thumb, y + 1, thumb + 6, y + 7, on ? 0xffd0cddd : 0xffa4a3b7);
    }

    protected final void clickSound() {
        mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    protected final void beginFrame(int mx, int my) {
        mouseX = mx - guiLeft;
        mouseY = my - guiTop;
        tooltip = null;
        drawDefaultBackground();
    }

    protected final void drawHint(int mx, int my) {
        if (tooltip == null) return;
        List<String> lines = new ArrayList<>();
        for (String part : tooltip.replace("\\n", "\n").split("\n")) {
            lines.addAll(fontRenderer.listFormattedStringToWidth(part, Math.min(220, width - 32)));
        }
        drawHoveringText(lines, mx, my);
    }
}
