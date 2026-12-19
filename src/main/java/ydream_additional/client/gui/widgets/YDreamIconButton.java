package ydream_additional.client.gui.widgets;

import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.icon.IButtonIcon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

import java.util.List;

public class YDreamIconButton extends GuiButton {

    private IButtonIcon icon;
    private List<String> tooltip;
    private boolean armed;

    public YDreamIconButton(int id, int x, int y, IButtonIcon icon, List<String> tooltip) {
        super(id, x, y, 16, 16, "");
        this.icon = icon;
        this.tooltip = tooltip;
    }

    public void setIcon(IButtonIcon icon) {
        this.icon = icon;
    }

    public void setTooltip(List<String> tooltip) {
        this.tooltip = tooltip;
    }

    /** Forces the hover ("lit") visual even when not hovered, e.g. for a pending confirm. */
    public void setArmed(boolean armed) {
        this.armed = armed;
    }

    public List<String> getTooltip() {
        return tooltip;
    }

    public void setVisibility(boolean vis) {
        this.visible = vis;
        this.enabled = vis;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) {
            return;
        }
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        boolean highlighted = this.hovered || this.armed;
        MachineSprite.BUTTON.drawButton(this.x - 1, this.y, highlighted);

        // 16x16 icon
        if (this.icon != null) {
            this.icon.getBlitter()
                    .dest(this.x, this.y + 1)
                    .zOffset(3)
                    .blit();
        }
    }
}
