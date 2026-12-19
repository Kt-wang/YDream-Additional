package ydream_additional.client.gui.widgets;

import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.icon.IButtonIcon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

import java.util.List;

public class AutoModeToggleButton extends GuiButton {

    private final IButtonIcon icon;
    private boolean enabledState;
    private List<String> tooltip;

    public AutoModeToggleButton(int id, int x, int y, IButtonIcon icon) {
        super(id, x, y, 18, 20, "");
        this.icon = icon;
    }

    public boolean isEnabledState() { return enabledState; }
    public void setEnabledState(boolean enabled) { this.enabledState = enabled; }
    public List<String> getTooltip() { return tooltip; }
    public void setTooltip(List<String> tooltip) { this.tooltip = tooltip; }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        (enabledState ? MachineSprite.ACTIVE : MachineSprite.BUTTON).drawButton(x, y, hovered);
        if (this.icon != null) {
            this.icon.getBlitter().dest(this.x + 1, this.y + 1).zOffset(3).blit();
        }
    }
}
