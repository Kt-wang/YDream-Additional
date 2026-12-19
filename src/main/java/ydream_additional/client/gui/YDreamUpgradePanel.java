package ydream_additional.client.gui;

import ydream_additional.Tags;
import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.util.YDreamUpgradeLayout;
import net.minecraft.inventory.Slot;

import java.awt.Rectangle;
import java.util.List;

public final class YDreamUpgradePanel {

    /**
     * Returns the empty upgrade slot under the mouse, or null.
     */
    public static Slot getHoveredUpgradeSlot(List<Slot> upgradeSlots, int guiLeft, int guiTop, int mouseX, int mouseY) {
        for (Slot slot : upgradeSlots) {
            if (slot.getHasStack()) continue;
            int x = guiLeft + slot.xPos - 1;
            int y = guiTop + slot.yPos - 1;
            if (mouseX >= x && mouseX < x + YDreamUpgradeLayout.SLOT_SIZE
                && mouseY >= y && mouseY < y + YDreamUpgradeLayout.SLOT_SIZE) {
                return slot;
            }
        }
        return null;
    }

    /**
     * Tooltip lines shown when hovering an empty upgrade slot:
     * "Compatible Upgrades" header + supported cards (speed card only).
     */
    public static List<String> getCompatibleUpgradesTooltip() {
        return getCompatibleUpgradesTooltip(false);
    }

    /**
     * @param withOverload also list the Meteorite Overclock Card (etcher / entropy chamber)
     */
    public static List<String> getCompatibleUpgradesTooltip(boolean withOverload) {
        List<String> lines = new java.util.ArrayList<>();
        lines.add(ae2.core.localization.GuiText.CompatibleUpgrades.text().getFormattedText());
        lines.add(new net.minecraft.item.ItemStack(ae2.core.definitions.AEItems.SPEED_CARD.item()).getDisplayName());
        if (withOverload) {
            net.minecraft.item.Item overload = net.minecraft.item.Item.REGISTRY.getObject(
                new net.minecraft.util.ResourceLocation(Tags.MOD_ID, "overload_card"));
            if (overload != null) lines.add(new net.minecraft.item.ItemStack(overload).getDisplayName());
        }
        return lines;
    }

    /**
     * Screen-space bounds of the upgrade panel (for JEI exclusion areas etc.).
     */
    public static Rectangle getPanelBounds(int guiLeft, int guiTop, int guiWidth, int slotCount) {
        int height = YDreamUpgradeLayout.TOP_PADDING + slotCount * YDreamUpgradeLayout.SLOT_SIZE
            + YDreamUpgradeLayout.BOTTOM_PADDING;
        return new Rectangle(guiLeft + guiWidth + YDreamUpgradeLayout.PANEL_X, guiTop, YDreamUpgradeLayout.PANEL_WIDTH, height);
    }

    private YDreamUpgradePanel() {}

    public static void draw(int guiLeft, int guiTop, int guiWidth, List<Slot> upgradeSlots) {
        if (upgradeSlots.isEmpty()) return;
        Rectangle panel = getPanelBounds(guiLeft, guiTop, guiWidth, upgradeSlots.size());
        MachineSprite.UPGRADE_TOP.getBlitter().dest(panel.x, panel.y).blit();
        for (Slot slot : upgradeSlots) {
            int y = guiTop + slot.yPos;
            MachineSprite.UPGRADE_SLOT.getBlitter().dest(panel.x, y - 1).blit();
            if (!slot.getHasStack()) {
                MachineSprite.EMPTY_CARD.getBlitter().dest(guiLeft + slot.xPos, y).blit();
            }
        }
        MachineSprite.UPGRADE_BOTTOM.getBlitter()
                .dest(panel.x, panel.y + panel.height - YDreamUpgradeLayout.BOTTOM_PADDING).blit();
    }
}
