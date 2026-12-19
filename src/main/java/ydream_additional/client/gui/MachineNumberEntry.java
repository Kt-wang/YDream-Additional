package ydream_additional.client.gui;

import ae2.client.gui.AEBaseGui;
import ae2.client.gui.NumberEntryType;
import ae2.client.gui.style.GuiStyle;
import ae2.client.gui.widgets.AE2Button;
import ae2.client.gui.widgets.NumberEntryWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.text.ITextComponent;
import ydream_additional.client.gui.icon.MachineSprite;

import java.awt.Rectangle;
import java.util.function.Consumer;

/** 保留 AE2 的数值解析、修饰键、取整和确认回调，只替换按键外观。 */
final class MachineNumberEntry extends NumberEntryWidget {
    MachineNumberEntry(GuiStyle style) {
        super(style, NumberEntryType.UNITLESS);
    }

    @Override
    public void populateScreen(Consumer<GuiButton> addWidget, Rectangle bounds, AEBaseGui<?> screen) {
        super.populateScreen(button -> addWidget.accept(
                button instanceof AE2Button key ? new Key(key) : button), bounds, screen);
    }

    static final class Key extends AE2Button {
        private final AE2Button original;

        Key(ITextComponent message, Runnable onPress) {
            super(message, onPress);
            this.original = null;
        }

        private Key(AE2Button original) {
            super(original.x, original.y, original.width, original.height, original.getMessageComponent(), null);
            this.original = original;
        }

        @Override
        public void mouseReleased(int mouseX, int mouseY) {
            if (original == null) super.mouseReleased(mouseX, mouseY);
            else original.mouseReleased(mouseX, mouseY);
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            if (original != null) {
                enabled = original.enabled;
                visible = original.visible;
            }
            if (!visible) return;
            hovered = enabled && mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
            boolean save = original == null;
            var sprite = save ? MachineSprite.SAVE_KEY : MachineSprite.NUMBER_KEY;
            sprite.drawKey(x, y, width, hovered);
            ITextComponent label = save ? getMessageComponent() : original.getMessageComponent();
            AE2Button.renderButtonText(mc.fontRenderer, label, x + 2, y, x + width - 2, y + height,
                    hovered ? 0 : 1, !enabled ? 0x65747a : save ? 0xffffff : 0x22363d);
        }
    }
}
