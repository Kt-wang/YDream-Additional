package ydream_additional.client.gui;

import ae2.client.Point;
import ae2.client.gui.AEBaseGui;
import ae2.client.gui.ICompositeWidget;
import ae2.client.gui.Rects;
import ae2.client.gui.style.Blitter;
import ae2.client.gui.widgets.IconButton;
import ae2.client.gui.widgets.TabButton;
import ae2.client.gui.widgets.UpgradesPanel;
import ae2.container.SlotSemantics;
import ae2.container.slot.AppEngSlot;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.inventory.Slot;
import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.widgets.BlitterIconButton;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** 只绘制本模组 AE2 菜单的底图。控件本身仍由 AE2 定位、绘制前景并处理输入。 */
final class MachinePanel implements ICompositeWidget {
    private record Hint(AppEngSlot slot, Blitter icon) {}

    private final List<Hint> hints = new ArrayList<>();
    private final List<GuiButton> buttons;
    private final List<GuiButton> framed = new ArrayList<>();
    private final ICompositeWidget toolbar;
    private final List<Slot> upgrades;

    static void addTo(AEBaseGui<?> screen, List<GuiButton> buttons) {
        screen.getWidgets().add("machinePanel", new MachinePanel(screen, buttons));
    }

    private MachinePanel(AEBaseGui<?> screen, List<GuiButton> buttons) {
        this.buttons = buttons;
        var widgets = screen.getWidgets();
        toolbar = widgets.getComposite("verticalToolbar");
        var menu = screen.getContainer();
        // 仅普通的固定升级栏与本模组共用间距。滚动升级栏保留自身的裁切和槽位。
        upgrades = widgets.getComposite("upgrades") instanceof UpgradesPanel
                ? menu.getSlots(SlotSemantics.UPGRADE) : List.of();
        for (Slot slot : menu.inventorySlots) {
            if (!(slot instanceof AppEngSlot ae)) continue;
            if (upgrades.contains(slot)) {
                ae.setBackgroundIcon(null);
                continue;
            }
            MachineSprite sprite = switch (ae.getBackgroundIcon()) {
                case STORAGE_CELL -> MachineSprite.EMPTY_CELL;
                case ENCODED_PATTERN -> MachineSprite.ENCODED_PATTERN;
                case BLANK_PATTERN -> MachineSprite.BLANK_PATTERN;
                case null, default -> null;
            };
            if (screen instanceof GuiResonatingPatternConverter
                    && (menu.getSlotSemantic(slot) == SlotSemantics.MACHINE_INPUT
                    || menu.getSlotSemantic(slot) == SlotSemantics.MACHINE_OUTPUT)) {
                sprite = MachineSprite.ENCODED_PATTERN;
            }
            if (sprite != null) {
                ae.setBackgroundIcon(null);
                hints.add(new Hint(ae, sprite.getBlitter()));
            }
        }
    }

    @Override
    public void populateScreen(Consumer<GuiButton> addWidget, Rectangle bounds, AEBaseGui<?> screen) {
        // 分辨率改变时 AE2 会重新填充按钮列表，部分按钮实例会被复用。
        framed.retainAll(buttons);
        for (GuiButton button : buttons) {
            if (button instanceof BlitterIconButton) continue;
            if (button instanceof IconButton icon && !icon.isDisableBackground()
                    && !icon.isHalfSize() && icon.width == 16 && icon.height == 16) {
                icon.setDisableBackground(true);
                framed.add(icon);
            } else if (button instanceof TabButton tab && !tab.isDisableBackground()
                    && tab.getStyle() != TabButton.Style.HORIZONTAL && tab.width == 20 && tab.height == 20) {
                tab.setDisableBackground(true);
                framed.add(tab);
            }
        }
    }

    @Override
    public void drawBackgroundLayer(Rectangle bounds, Point mouse) {
        if (toolbar != null) {
            Rectangle bar = toolbar.getBounds();
            if (bar.width == 20 && bar.height > 2) {
                YDreamToolbar.drawStrip(bounds.x + bar.x - 2, bounds.y + bar.y - 1, bar.height - 2);
            }
        }
        YDreamUpgradePanel.draw(bounds.x, bounds.y, bounds.width, upgrades);
        drawSlotHints(bounds);
        int x = bounds.x + mouse.x(), y = bounds.y + mouse.y();
        for (GuiButton button : framed) {
            if (!button.visible) continue;
            boolean hover = x >= button.x && x < button.x + button.width
                    && y >= button.y && y < button.y + button.height;
            if (button instanceof IconButton icon) {
                MachineSprite.BUTTON.drawButton(icon.x - 1, icon.y, hover || icon.isFocused());
            } else if (button instanceof TabButton tab) {
                int inset = tab.getStyle() == TabButton.Style.CORNER ? 0 : 1;
                MachineSprite.BUTTON.drawButton(tab.x + inset, tab.y, hover || tab.isFocused());
            }
        }
    }

    private void drawSlotHints(Rectangle bounds) {
        // 一次提交整页空槽。读取实时位置，避免翻页或切换紧凑布局后图标滞留。
        BufferBuilder batch = null;
        for (Hint hint : hints) {
            var slot = hint.slot();
            if (!slot.isEnabled() || !slot.getRawStack().isEmpty()) continue;
            if (batch == null) batch = hint.icon().beginBatch();
            hint.icon().dest(bounds.x + slot.xPos, bounds.y + slot.yPos).appendTo(batch);
        }
        if (batch != null) Blitter.endBatch();
    }

    // 装饰层本身不参与鼠标命中或 JEI 排除区域计算。
    @Override public void setPosition(Point position) {}
    @Override public void setSize(int width, int height) {}
    @Override public Rectangle getBounds() { return Rects.ZERO; }
}
