package ydream_additional.client.gui;

import ydream_additional.Tags;
import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.icon.AdaptedAE2Icon;
import ydream_additional.client.gui.widgets.YDreamIconButton;
import ydream_additional.container.ContainerResonatingDriveSettings;
import ydream_additional.tile.storage.TileResonatingDrive;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class GuiResonatingDriveSettings extends GuiContainer {

    private static final ResourceLocation BG =
        new ResourceLocation(Tags.MOD_ID, "textures/gui/resonating_drive_settings.png");

    private static final int BTN_BACK = 0;
    private static final int BTN_AUTO_PULL = 1;

    private final ContainerResonatingDriveSettings menu;
    private YDreamIconButton autoPullButton;

    public GuiResonatingDriveSettings(InventoryPlayer playerInv, TileResonatingDrive tile) {
        super(new ContainerResonatingDriveSettings(playerInv, tile));
        this.menu = (ContainerResonatingDriveSettings) this.inventorySlots;
        this.xSize = 176;
        this.ySize = 80;
    }

    @Override
    public void initGui() {
        super.initGui();
        addButton(new YDreamIconButton(BTN_BACK, guiLeft + 152, guiTop - 5, AdaptedAE2Icon.BACK,
            Arrays.asList(I18n.format("ydream_additional.gui.back"))));
        this.autoPullButton = new YDreamIconButton(BTN_AUTO_PULL, guiLeft + 17, guiTop + 35,
            MachineSprite.PULL_OFF, autoPullTooltip());
        addButton(this.autoPullButton);
    }

    @Override
    protected void actionPerformed(GuiButton btn) throws IOException {
        if (btn.id == BTN_BACK) {
            this.menu.goBack();
        } else if (btn.id == BTN_AUTO_PULL) {
            this.menu.toggleAutoPull();
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        // 与服务端同步的状态保持一致（@GuiSync 每 tick 广播）
        this.autoPullButton.setIcon(
            this.menu.autoPull ? MachineSprite.PULL_ON : MachineSprite.PULL_OFF);
        this.autoPullButton.setTooltip(autoPullTooltip());
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        for (GuiButton btn : buttonList) {
            if (btn instanceof YDreamIconButton && btn.visible && btn.isMouseOver()) {
                List<String> tt = ((YDreamIconButton) btn).getTooltip();
                if (tt != null && !tt.isEmpty()) {
                    drawHoveringText(tt, mouseX, mouseY);
                    break;
                }
            }
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1, 1, 1, 1);
        this.mc.getTextureManager().bindTexture(BG);
        drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("gui.ydream_additional.resonating_drive_settings"), 21, 5, 0x212c31);
        String label = I18n.format("ydream_additional.gui.resonating_drive.auto_pull");
        int labelHeight = fontRenderer.getWordWrappedHeight(label, 124);
        int top = (90 - labelHeight - 14) / 2;
        fontRenderer.drawSplitString(label, 39, top, 124, 0x273436);
        String state = I18n.format(menu.autoPull
                ? "gui.ydream_additional.side_config.on" : "gui.ydream_additional.side_config.off");
        int y = top + labelHeight + 5;
        drawRect(39, y + 1, 45, y + 7, 0xff44565a);
        drawRect(40, y + 2, 44, y + 6, menu.autoPull ? 0xff45dba2 : 0xffa7b5b9);
        fontRenderer.drawString(state, 48, y, menu.autoPull ? 0x146449 : 0x52666b);
    }

    private List<String> autoPullTooltip() {
        return Arrays.asList(I18n.format(this.menu.autoPull
            ? "ydream_additional.gui.resonating_drive.auto_pull.on"
            : "ydream_additional.gui.resonating_drive.auto_pull.off"));
    }
}
