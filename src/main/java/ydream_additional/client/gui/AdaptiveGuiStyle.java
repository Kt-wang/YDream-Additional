package ydream_additional.client.gui;

import ae2.client.gui.style.Blitter;
import ae2.client.gui.style.Color;
import ae2.client.gui.style.GeneratedBackground;
import ae2.client.gui.style.GuiStyle;
import ae2.client.gui.style.GuiStyleManager;
import ae2.client.gui.style.PaletteColor;
import ae2.client.gui.style.SlotPosition;
import ae2.client.gui.style.TerminalStyle;
import ae2.client.gui.style.Text;
import ae2.client.gui.style.TooltipArea;
import ae2.client.gui.style.WidgetStyle;

import java.util.Map;

/** AEBaseGui 和 WidgetContainer 都持有同一个固定的样式引用。只切换当前窗口的委托，
 * 不修改 AE2 的全局样式缓存，也不缩放 GL 或鼠标坐标。 */
final class AdaptiveGuiStyle extends GuiStyle {
    private final String path;
    private final GuiStyle normal;
    private GuiStyle current;

    AdaptiveGuiStyle(String path) {
        this.path = path;
        this.current = this.normal = GuiStyleManager.loadStyleDoc(path);
    }

    boolean isCompact() {
        return current != normal;
    }

    Blitter fit(int height, int topInset) {
        int normalHeight = normal.getBackground().getSrcHeight();
        current = normalHeight > 235 && normalHeight + topInset > height
                ? GuiStyleManager.loadStyleDoc(path.replace("/screens/", "/screens/compact/")) : normal;
        return current.getBackground();
    }

    // 优先级和合成状态标签比背景向上伸出 5px；空间充足时仍按原背景居中。
    static int tabInset(int height, int panelHeight) {
        return height < panelHeight + 10 ? 5 : 0;
    }

    @Override public Color getColor(PaletteColor color) { return current.getColor(color); }
    @Override public Map<String, SlotPosition> getSlots() { return current.getSlots(); }
    @Override public Map<String, Text> getText() { return current.getText(); }
    @Override public Map<String, TooltipArea> getTooltips() { return current.getTooltips(); }
    @Override public Blitter getBackground() { return current.getBackground(); }
    @Override public GeneratedBackground getGeneratedBackground() { return current.getGeneratedBackground(); }
    @Override public WidgetStyle getWidget(String id) { return current.getWidget(id); }
    @Override public Blitter getImage(String id) { return current.getImage(id); }
    @Override public TerminalStyle getTerminalStyle() { return current.getTerminalStyle(); }
    @Override public void validate() { current.validate(); }
}
