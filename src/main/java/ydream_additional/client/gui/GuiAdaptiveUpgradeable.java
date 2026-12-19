package ydream_additional.client.gui;

import ae2.client.gui.implementations.GuiUpgradeable;
import ae2.container.SlotSemantic;
import ae2.container.implementations.UpgradeableContainer;
import net.minecraft.entity.player.InventoryPlayer;

import java.util.HashMap;
import java.util.Map;

/** 在 AE2 定位槽、工具栏和复合控件之前选择布局，缩放窗口时也会重新执行。 */
abstract class GuiAdaptiveUpgradeable<T extends UpgradeableContainer<?>> extends GuiUpgradeable<T> {
    private final int tabHeight;
    private final Map<SlotSemantic, String> compactLabels = new HashMap<>();

    GuiAdaptiveUpgradeable(T container, InventoryPlayer inventory, String stylePath, boolean hasTab) {
        super(container, inventory, new AdaptiveGuiStyle(stylePath));
        tabHeight = hasTab ? 5 : 0;
    }

    protected final boolean isCompact() {
        return ((AdaptiveGuiStyle) style).isCompact();
    }

    // 紧凑模式把独占一行的标题移至空槽提示，已放物品时仍由 AE2 显示原有提示。
    protected final void compactLabel(SlotSemantic slots, String textId) {
        compactLabels.put(slots, textId);
    }

    @Override
    public void initGui() {
        var background = ((AdaptiveGuiStyle) style).fit(height, tabHeight);
        xSize = background.getSrcWidth();
        ySize = background.getSrcHeight();
        for (String id : compactLabels.values()) setTextHidden(id, isCompact());
        super.initGui();
    }

    @Override
    protected void renderHoveredToolTip(int mouseX, int mouseY) {
        var slot = getSlotUnderMouse();
        if (isCompact() && !compactLabels.isEmpty() && slot != null && !slot.getHasStack()
                && playerInventory.getItemStack().isEmpty()) {
            String id = compactLabels.get(getContainer().getSlotSemantic(slot));
            if (id != null) {
                drawHoveringText(style.getText().get(id).getText().getFormattedText(), mouseX, mouseY);
                return;
            }
        }
        super.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected int getGuiVisualTopOutset() {
        return tabHeight == 0 ? 0 : AdaptiveGuiStyle.tabInset(height, ySize);
    }
}
