package ydream_additional.client.gui.widgets;

import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.machine.SidePolicy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

public class SidePolicyButton extends GuiButton {

    private final EnumFacing side;
    private SidePolicy policy = SidePolicy.ALL;
    private ItemStack overlay = ItemStack.EMPTY;

    public SidePolicyButton(int id, int x, int y, EnumFacing side) {
        super(id, x, y, 18, 20, "");
        this.side = side;
    }

    public EnumFacing getSide() { return side; }
    public SidePolicy getPolicy() { return policy; }
    public void setPolicy(SidePolicy policy) { this.policy = policy; }

    /** 邻居方块物品图标，空 stack 表示不渲染 */
    public void setOverlay(ItemStack stack) { this.overlay = stack == null ? ItemStack.EMPTY : stack; }

    private MachineSprite background() {
        return switch (policy) {
            case ALL -> MachineSprite.BOTH;
            case INSERT -> MachineSprite.INSERT;
            case EXTRACT -> MachineSprite.EXTRACT;
            case NONE -> MachineSprite.NONE;
        };
    }

    private MachineSprite symbol() {
        return switch (policy) {
            case ALL -> MachineSprite.BOTH_ICON;
            case INSERT -> MachineSprite.INSERT_ICON;
            case EXTRACT -> MachineSprite.EXTRACT_ICON;
            case NONE -> MachineSprite.NONE_ICON;
        };
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        // 彩色背景（18x20）
        background().drawButton(x, y, hovered);

        // 邻居方块物品图标（16x16 居中）
        if (overlay.isEmpty()) {
            symbol().getBlitter().dest(x + 1, y + 1).zOffset(3).blit();
        } else {
            GlStateManager.pushMatrix();
            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.enableRescaleNormal();
            mc.getRenderItem().renderItemIntoGUI(this.overlay, this.x + 1, this.y + 2);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
