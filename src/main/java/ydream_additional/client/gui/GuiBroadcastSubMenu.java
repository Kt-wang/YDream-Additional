package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;
import ydream_additional.client.gui.widgets.YDreamTextField;
import ydream_additional.network.EnderBroadcasterActionPacket;
import ydream_additional.network.FrequencyBandActionPacket;
import ydream_additional.tile.ender.TileEnderBroadcaster;
import ydream_additional.tile.ender.TileEnderEmitter;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** 频段子菜单没有背包槽。列表、输入框和内嵌按钮共用同一套命中区域。 */
public abstract class GuiBroadcastSubMenu extends GuiEnderPanel {
    private static final ResourceLocation FIELD = new ResourceLocation(Tags.MOD_ID, "textures/gui/ender_text_field.png");
    private final List<Input> inputs = new ArrayList<>();
    private final List<Rows> lists = new ArrayList<>();
    private final Area back;
    private final String titleKey;
    protected final TileEntity tile;
    protected final BlockPos tilePos;
    protected int tick;

    protected GuiBroadcastSubMenu(Container container, TileEntity tile, String menu, String title, int w, int h) {
        super(container, menu + "_menu", w, h);
        this.tile = tile;
        tilePos = tile != null ? tile.getPos() : BlockPos.ORIGIN;
        titleKey = "ydream_additional.menu.title." + title;
        back = new Area(w - 49, 4, 42, 13);
    }

    protected final String currentBand() {
        if (tile instanceof TileEnderBroadcaster broadcaster) return broadcaster.getBandName();
        if (tile instanceof TileEnderEmitter emitter) return emitter.getBandName();
        return "";
    }

    protected final void requestData(byte action) {
        YDreamAdditional.NETWORK.sendToServer(new FrequencyBandActionPacket(tilePos, action));
    }

    protected final void navigate(byte action) {
        YDreamAdditional.NETWORK.sendToServer(new EnderBroadcasterActionPacket(tilePos, action));
    }

    protected void goBack() {
        navigate(EnderBroadcasterActionPacket.OPEN_MAIN);
    }

    protected abstract void drawPanel();
    protected abstract boolean clickControl(int x, int y);
    protected void inputChanged() {}
    protected void submit() {}

    private record Input(Area area, YDreamTextField field, String placeholder, boolean password) {}

    // 在 initGui 中按声明顺序调用；缩放时只移动控件，保留文本、光标和焦点。
    protected final YDreamTextField input(int id, int x, int y, int w, String placeholder, boolean password) {
        if (id == inputs.size()) {
            YDreamTextField field = new YDreamTextField(id, fontRenderer, 0, 0, w, 12, FIELD);
            field.setMaxStringLength(64);
            field.setTextColor(TEXT);
            inputs.add(new Input(new Area(x, y, w, 12), field, placeholder, password));
        }
        YDreamTextField field = inputs.get(id).field;
        field.x = guiLeft + x + 2;
        field.y = guiTop + y + 2;
        return field;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        tick++;
        for (Input input : inputs) input.field.updateCursorCounter();
    }

    @Override
    protected final void keyTyped(char ch, int code) throws IOException {
        for (int i = 0; i < inputs.size(); i++) {
            YDreamTextField field = inputs.get(i).field;
            if (!field.isFocused()) continue;
            if (code == Keyboard.KEY_ESCAPE) {
                field.setFocused(false);
            } else if (code == Keyboard.KEY_TAB) {
                field.setFocused(false);
                inputs.get((i + 1) % inputs.size()).field.setFocused(true);
            } else if (code == Keyboard.KEY_RETURN || code == Keyboard.KEY_NUMPADENTER) {
                submit();
            } else if (field.textboxKeyTyped(ch, code)) {
                inputChanged();
            }
            return;
        }
        super.keyTyped(ch, code);
    }

    @Override
    protected final void mouseClicked(int mx, int my, int button) {
        int x = mx - guiLeft, y = my - guiTop;
        for (Input input : inputs) {
            input.field.mouseClicked(mx, my, button);
            input.field.setFocused(input.area.contains(x, y));
        }
        if (button != 0) return;
        for (Rows rows : lists) {
            if (rows.track.contains(x, y)) {
                rows.dragging = true;
                rows.drag(y);
                return;
            }
        }
        if (back.contains(x, y)) goBack();
        else if (!clickControl(x, y)) return;
        clickSound();
    }

    @Override
    protected final void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (button != 0) return;
        for (Rows rows : lists) {
            if (rows.dragging) rows.drag(my - guiTop);
        }
    }

    @Override
    protected final void mouseReleased(int mx, int my, int button) {
        if (button != 0) return;
        for (Rows rows : lists) rows.dragging = false;
    }

    @Override
    public final void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int x = Mouse.getEventX() * width / mc.displayWidth - guiLeft;
        int y = height - Mouse.getEventY() * height / mc.displayHeight - 1 - guiTop;
        for (Rows rows : lists) {
            if (rows.bounds.contains(x, y)) rows.scroll(rows.first - Integer.signum(wheel));
        }
    }

    @Override
    protected final void drawGuiContainerForegroundLayer(int mx, int my) {
        fit(I18n.format(titleKey), 9, 7, xSize - 85, TITLE);
        if (hovered(back)) fill(back, 0xff48415d);
        centered("< " + I18n.format("ydream_additional.gui.back"), back, hovered(back) ? TEXT : PURPLE);
        drawPanel();
        for (Rows rows : lists) rows.drawTrack();
    }

    @Override
    public final void drawScreen(int mx, int my, float partialTicks) {
        beginFrame(mx, my);
        super.drawScreen(mx, my, partialTicks);
        // YDreamTextField 与占位文字均使用屏幕绝对坐标，提示最后绘制，避免被输入框盖住。
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        try {
            for (Input input : inputs) {
                YDreamTextField field = input.field;
                GlStateManager.color(1, 1, 1, 1);
                if (input.password && !field.isFocused() && !field.getText().isEmpty()) {
                    // 失焦只遮盖显示，不替换输入框内容或改变光标位置。
                    field.drawFieldBackground();
                    String mask = "*".repeat(field.getText().length());
                    fontRenderer.drawString(fontRenderer.trimStringToWidth(mask, input.area.w() - 4), field.x, field.y, TEXT);
                    continue;
                }
                field.drawTextBox();
                if (field.getText().isEmpty() && !field.isFocused()) {
                    String placeholder = I18n.format(input.placeholder);
                    fontRenderer.drawString(fontRenderer.trimStringToWidth(placeholder, input.area.w() - 4), field.x, field.y, MUTED);
                }
            }
        } finally {
            GlStateManager.enableDepth();
            GlStateManager.enableLighting();
        }
        drawHint(mx, my);
    }

    protected static void fill(Area area, int color) {
        drawRect(area.x(), area.y(), area.x() + area.w(), area.y() + area.h(), color);
    }

    protected final void primary(Area area, String label, boolean enabled) {
        boolean hover = enabled && hovered(area);
        fill(area, enabled ? hover ? 0xff695385 : 0xff513f69 : 0xff302e3e);
        drawRect(area.x(), area.y(), area.x() + area.w(), area.y() + 1, enabled ? 0xff896bb0 : 0xff464454);
        centered(label, area, enabled ? 0xfff1ebfb : MUTED);
    }

    protected final void toggle(Area area, boolean on, boolean copy) {
        if (hovered(area)) fill(area, 0xff333142);
        int y = area.y() + (area.h() - 8) / 2;
        fit(caption(copy ? "copy" : "public"), area.x() + 4, y, area.w() - 28, on ? TEXT : MUTED);
        drawSwitch(area.x() + area.w() - 19, y, on);
        if (hovered(area)) hint(I18n.format("ydream_additional.menu.frequency_manager.button."
                + (copy ? "change_allow_memory_card" : "change_public") + ".desc"));
    }

    /** 滚动条和列表分区，避免拖拽时误点右侧断开按钮。 */
    protected final class Rows {
        final Area bounds, track;
        final int visible, rowHeight;
        private int count, first;
        private boolean dragging;

        Rows(int x, int y, int width, int visible, int rowHeight) {
            this.visible = visible;
            this.rowHeight = rowHeight;
            bounds = new Area(x, y, width, visible * rowHeight);
            track = new Area(x + width - 7, y, 7, bounds.h());
            lists.add(this);
        }

        void size(int count) {
            this.count = count;
            scroll(first);
        }

        void scroll(int value) {
            first = Math.max(0, Math.min(value, count - visible));
        }

        int index(int x, int y) {
            if (!bounds.contains(x, y) || track.contains(x, y)) return -1;
            int index = first + (y - bounds.y()) / rowHeight;
            return index < count ? index : -1;
        }

        void draw(String empty, BiConsumer<Integer, Area> drawRow) {
            if (count == 0) centered(empty, bounds, MUTED);
            for (int row = 0; row < visible && first + row < count; row++) {
                Area area = new Area(bounds.x(), bounds.y() + row * rowHeight, bounds.w() - 7, rowHeight);
                if (hovered(area)) fill(area, 0xff38324a);
                else if (row % 2 == 0) fill(area, 0xff201f2c);
                drawRow.accept(first + row, area);
            }
        }

        private int thumbHeight() {
            return Math.max(10, bounds.h() * visible / Math.max(count, visible));
        }

        private void drag(int y) {
            if (count <= visible) return;
            float fraction = (y - track.y() - thumbHeight() / 2f) / (track.h() - thumbHeight());
            scroll(Math.round(fraction * (count - visible)));
        }

        private void drawTrack() {
            if (count <= visible) return;
            int x = track.x() + 2, h = thumbHeight();
            int y = track.y() + Math.round((track.h() - h) * (float) first / (count - visible));
            drawRect(x, track.y(), x + 3, track.y() + track.h(), 0xff343044);
            drawRect(x, y, x + 3, y + h, dragging || hovered(track) ? 0xffb89ddb : 0xff896bb0);
        }
    }
}
