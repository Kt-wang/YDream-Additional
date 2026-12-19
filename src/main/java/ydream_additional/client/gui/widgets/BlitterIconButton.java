/*
 * fork IconButton 的变体：图标来自任意 Blitter（如 本模组的图标图集），
 * 而非 fork Icon 图集（fork Icon.register 不支持 UV 子区域）。
 * 底图沿用机器的按键样式，也允许由紧凑布局直接提供。
 */
package ydream_additional.client.gui.widgets;

import ae2.client.gui.Icon;
import ae2.client.gui.style.Blitter;
import ae2.client.gui.widgets.IconButton;
import ydream_additional.client.gui.icon.MachineSprite;

import net.minecraft.client.Minecraft;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class BlitterIconButton extends IconButton {

    private final Supplier<Blitter> iconSupplier;

    public BlitterIconButton(Runnable onPress, Supplier<Blitter> iconSupplier) {
        super(onPress);
        this.iconSupplier = iconSupplier;
    }

    @Nullable
    @Override
    protected Icon getIcon() {
        return null; // 绘制已在本类 drawButton 中处理
    }

    @Nullable
    protected Blitter getBlitterIcon() {
        return iconSupplier.get();
    }

    @Override
    public void drawButton(Minecraft minecraft, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) {
            return;
        }

        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width
            && mouseY < this.y + this.height;

        int yOffset = this.hovered ? 1 : 0;

        if (!isDisableBackground()) {
            MachineSprite.BUTTON.drawButton(x - 1, y, hovered || isFocused());
        }

        Blitter icon = getBlitterIcon();
        if (icon != null) {
            icon.dest(this.x, this.y + 1 + yOffset).zOffset(3).blit();
        }
    }
}
