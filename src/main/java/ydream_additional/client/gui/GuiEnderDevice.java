package ydream_additional.client.gui;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** 末影设备主屏。面板坐标与弹出菜单坐标均以容器左上角为原点。 */
abstract class GuiEnderDevice extends GuiEnderPanel {
    private static final int MENU_X = 65, MENU_Y = 48, MENU_WIDTH = 102, ROW_HEIGHT = 16;
    private static final Area BAND = new Area(43, 20, 101, 15);
    private static final Area SETTINGS = new Area(147, 23, 19, 23);
    private final String titleKey;
    private final List<Setting> settings = new ArrayList<>();
    private boolean menuOpen;
    private int consumedButtons;

    // 状态由服务端同步的 tile 提供，开关不在本地猜测结果。
    private record Setting(String key, Runnable action, BooleanSupplier visible,
                           BooleanSupplier checked, boolean warning, Supplier<String> hint) {}

    GuiEnderDevice(Container container, String device) {
        super(container, device, 176, 215);
        titleKey = "tile." + device + ".name";
    }

    protected final void toggle(String key, Runnable action, BooleanSupplier checked, Supplier<String> hint) {
        settings.add(new Setting(key, action, () -> true, checked, false, hint));
    }

    protected final void option(String key, Runnable action, BooleanSupplier visible, boolean warning, String hint) {
        settings.add(new Setting(key, action, visible, null, warning, () -> I18n.format(hint)));
    }

    protected abstract void openBands();
    protected abstract boolean clickControl(int x, int y);
    protected abstract void drawPanel();

    @Override
    public void initGui() {
        super.initGui();
        menuOpen = false;
        consumedButtons = 0;
    }

    @Override
    protected final void drawGuiContainerForegroundLayer(int mx, int my) {
        drawPanel();
    }

    @Override
    protected final boolean hovered(Area area) {
        return !menuOpen && super.hovered(area);
    }

    protected final void header(String band, boolean active) {
        String status = caption(active ? "active" : "idle");
        int badge = Math.max(111, 168 - fontRenderer.getStringWidth(status));
        fit(I18n.format(titleKey), 8, 6, badge - 19, TITLE);
        drawRect(badge - 8, 7, badge - 3, 12, 0xff0d0e16);
        drawRect(badge - 7, 8, badge - 4, 11, active ? 0xff66bba8 : 0xff737184);
        fit(status, badge, 6, 168 - badge, TITLE);
        fit(I18n.format("container.inventory"), 8, 118, 90, TITLE);

        String name = band.isEmpty() ? I18n.format("ydream_additional.gui.no_band") : band;
        if (hovered(BAND)) drawRect(43, 20, 144, 35, 0xff333142);
        fit(name, 47, 24, 80, band.isEmpty() ? MUTED : TEXT);
        if (hovered(BAND)) hint(name + "\n" + caption("choose"));
        int arrow = Math.min(132, 53 + fontRenderer.getStringWidth(name));
        for (int i = 0; i < 4; i++) drawRect(arrow + i, 27 + i, arrow + 7 - i, 28 + i, 0xffa4a3b7);
        boolean highlight = hovered(SETTINGS) || menuOpen;
        if (highlight) drawRect(147, 23, 166, 46, 0xff333142);
        if (hovered(SETTINGS)) hint(caption("settings"));
        for (int i = 0; i < 3; i++) {
            int y = 29 + i * 5, x = i == 1 ? 158 : 153;
            drawRect(151, y, 162, y + 1, highlight ? 0xffb89ddb : 0xffa4a3b7);
            drawRect(x, y - 1, x + 2, y + 2, highlight ? 0xffb89ddb : 0xffd0cddd);
        }
    }

    protected final void metric(String label, String value, int x, int y, int right, int color) {
        int valueX = Math.max(x + 30, right - fontRenderer.getStringWidth(value));
        fit(label, x, y, valueX - x - 3, MUTED);
        fit(value, valueX, y, right - valueX, color);
    }

    protected final void channels(String label, int current, int total, String hintKey, boolean connected) {
        String value = current == Integer.MAX_VALUE ? caption("unlimited") : current + " / " + channelLimit(total);
        metric(label, connected ? value : "--", 13, 56, 163, PURPLE);
        if (!menuOpen && mouseX >= 12 && mouseX < 164 && mouseY >= 65 && mouseY < 73) {
            hint(caption(hintKey, channelLimit(current), channelLimit(total)));
        }
        int filled = total <= 0 ? 0 : (int) Math.round(150.0 * Math.min(total, Math.max(0, current)) / total);
        for (int i = 0; i < 15; i++) {
            int x = 13 + 10 * i;
            drawRect(x, 67, x + 9, 70, 0xff343044);
            int width = Math.min(9, filled - 10 * i);
            if (width > 0) drawRect(x, 67, x + width, 70, 0xff896bb0);
        }
    }

    private void drawSettings() {
        int rows = 0;
        for (Setting entry : settings) if (entry.visible.getAsBoolean()) rows++;
        int x = MENU_X, right = x + MENU_WIDTH, bottom = MENU_Y + rows * ROW_HEIGHT + 8;
        drawRect(x + 2, MENU_Y + 2, right + 2, bottom + 2, 0xff0a0b11);
        drawRect(x, MENU_Y, right, bottom, 0xff0d0e16);
        drawRect(x + 1, MENU_Y + 1, right - 1, bottom - 1, 0xff4b485d);
        drawRect(x + 2, MENU_Y + 2, right - 2, bottom - 2, 0xff252431);
        int y = MENU_Y + 4;
        boolean warnings = false;
        for (Setting entry : settings) {
            if (!entry.visible.getAsBoolean()) continue;
            if (entry.warning && !warnings) {
                drawRect(x + 6, y - 1, right - 6, y, 0xff4b485d);
                warnings = true;
            }
            boolean hover = inRow(mouseX, mouseY, y);
            if (hover) {
                drawRect(x + 3, y, right - 3, y + ROW_HEIGHT, entry.warning ? 0xff462c39 : 0xff3c354e);
                hint(entry.hint.get());
            }
            int textWidth = entry.checked != null ? 68 : entry.warning ? 86 : 76;
            String label = caption(entry.key);
            if (fontRenderer.getStringWidth(label) > textWidth && hover) hint(label + "\n" + tooltip);
            fit(label, x + 8, y + 4, textWidth, entry.warning ? WARNING : TEXT);
            if (entry.checked != null) {
                drawSwitch(143, y + 4, entry.checked.getAsBoolean());
            } else if (!entry.warning) {
                centered(">", new Area(150, y, 10, ROW_HEIGHT), MUTED);
            }
            y += ROW_HEIGHT;
        }
    }

    private static boolean inRow(int px, int py, int y) {
        return px >= MENU_X + 3 && px < MENU_X + MENU_WIDTH - 3 && py >= y && py < y + ROW_HEIGHT;
    }

    private void clickSetting(int x, int y, int button) {
        int row = MENU_Y + 4;
        for (Setting entry : settings) {
            if (!entry.visible.getAsBoolean()) continue;
            if (button == 0 && inRow(x, y, row)) {
                if (entry.checked == null) menuOpen = false;
                entry.action.run();
                clickSound();
                return;
            }
            row += ROW_HEIGHT;
        }
        menuOpen = false;
    }

    @Override
    protected final void mouseClicked(int mx, int my, int button) throws IOException {
        int x = mx - guiLeft, y = my - guiTop;
        if (menuOpen) {
            clickSetting(x, y, button);
        } else if (button == 0 && SETTINGS.contains(x, y)) {
            menuOpen = true;
            clickSound();
        } else if (button == 0 && BAND.contains(x, y)) {
            openBands();
            clickSound();
        } else if (button == 0 && clickControl(x, y)) {
            clickSound();
        } else {
            super.mouseClicked(mx, my, button);
            return;
        }
        // 菜单可能在按下时已关闭，随后的松开仍不能交给下层背包。
        consumedButtons |= 1 << button;
    }

    @Override
    protected final void mouseReleased(int mx, int my, int button) {
        boolean consumed = (consumedButtons & (1 << button)) != 0;
        consumedButtons &= ~(1 << button);
        if (!consumed && !menuOpen) super.mouseReleased(mx, my, button);
    }

    @Override
    protected final void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (!menuOpen && (consumedButtons & (1 << button)) == 0) super.mouseClickMove(mx, my, button, elapsed);
    }

    @Override
    protected final void keyTyped(char ch, int keyCode) throws IOException {
        if (menuOpen) {
            if (keyCode == Keyboard.KEY_ESCAPE || mc.gameSettings.keyBindInventory.isActiveAndMatches(keyCode)) {
                menuOpen = false;
            }
            return;
        }
        super.keyTyped(ch, keyCode);
    }

    @Override
    public final void drawScreen(int mx, int my, float partialTicks) {
        beginFrame(mx, my);
        // 让 GuiContainer 绘制槽位时跳过悬停检测，避免弹层下面出现高亮或快捷键目标。
        super.drawScreen(menuOpen ? -10000 : mx, menuOpen ? -10000 : my, partialTicks);
        if (menuOpen) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(guiLeft, guiTop, 0);
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            try {
                tooltip = null;
                drawSettings();
            } finally {
                GlStateManager.enableDepth();
                GlStateManager.enableLighting();
                GlStateManager.popMatrix();
            }
        } else {
            renderHoveredToolTip(mx, my);
        }
        drawHint(mx, my);
    }
}
