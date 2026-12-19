package ydream_additional.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import ydream_additional.Tags;
import ydream_additional.YDreamAdditional;
import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.widgets.YDreamIconButton;
import ydream_additional.network.OpenGuiPacket;
import ydream_additional.tile.base.AENetworkedPoweredTile;

import java.awt.Rectangle;
import java.util.List;

/** 机器面板的绘制顺序、读数和侧栏。所有精灵均以当前机器的 256×256 贴图为基准。 */
abstract class GuiMachine<C extends Container, T extends AENetworkedPoweredTile & IInventory> extends GuiContainer {
    private static final int SIDE_CONFIG = 100;
    private final ResourceLocation background;
    protected final C menu;
    protected final T tile;
    private List<Slot> upgrades = List.of();
    private boolean acceptsOverload;

    GuiMachine(C menu, T tile, String texture, int height) {
        super(menu);
        this.menu = menu;
        this.tile = tile;
        background = new ResourceLocation(Tags.MOD_ID, "textures/gui/" + texture + ".png");
        xSize = 176;
        ySize = height;
    }

    protected final void upgradePanel(List<Slot> slots, boolean acceptsOverload) {
        this.upgrades = slots;
        this.acceptsOverload = acceptsOverload;
    }

    public final Rectangle getUpgradePanelArea() {
        return YDreamUpgradePanel.getPanelBounds(guiLeft, guiTop, xSize, upgrades.size());
    }

    protected int sideButtonRow() {
        return 0;
    }

    @Override
    public void initGui() {
        super.initGui();
        addButton(new YDreamIconButton(SIDE_CONFIG, YDreamToolbar.iconButtonX(guiLeft),
                YDreamToolbar.buttonY(guiTop, sideButtonRow()), MachineSprite.CONFIG,
                List.of(I18n.format("container.side_config"), I18n.format("gui.ydream_additional.side_config.tooltip"))));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == SIDE_CONFIG) {
            YDreamAdditional.NETWORK.sendToServer(new OpenGuiPacket(tile.getPos(), GuiHandler.GUI_SIDE_CONFIG));
        }
    }

    /** 磨具和催生仓同步实际储能，其余机器同步百分比。 */
    protected int energyPercent() {
        return (int) (tile.getCurrentPower() * 100 / tile.getMaxPower());
    }

    protected int progressPercent() {
        return 0;
    }

    protected String activityText() {
        return progressPercent() + "%";
    }

    protected String activityKey() {
        return "progress";
    }

    protected void drawProcess(int progress, int energy) {
    }

    protected final void drawEnergy(int x, int y, int energy) {
        drawVertical(x, y, 176, 34, 6, 18, energy);
    }

    protected final void drawVertical(int x, int y, int u, int v, int w, int h, int percent) {
        if (percent <= 0) return;
        int fill = Math.clamp(percent * h / 100, 1, h);
        drawTexturedModalRect(guiLeft + x, guiTop + y + h - fill, u, v + h - fill, w, fill);
    }

    protected final void drawHorizontal(int x, int y, int u, int v, int w, int h, int percent) {
        if (percent <= 0) return;
        drawTexturedModalRect(guiLeft + x, guiTop + y, u, v, Math.clamp(percent * w / 100, 1, w), h);
    }

    @Override
    protected final void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(background);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        // 先完成本图集内的动态绘制。侧栏会绑定自己的贴图。
        if (fontRenderer.getStringWidth(tile.getDisplayName().getUnformattedText()) <= 128) {
            drawTexturedModalRect(guiLeft + 153, guiTop + 6, 200, 46, 16, 4);
        }
        drawProcess(progressPercent(), energyPercent());
        YDreamToolbar.draw(guiLeft, guiTop, sideButtonRow() + 1);
        YDreamUpgradePanel.draw(guiLeft, guiTop, xSize, upgrades);
    }

    @Override
    protected final void drawGuiContainerForegroundLayer(int mx, int my) {
        String name = tile.getDisplayName().getUnformattedText();
        fontRenderer.drawString(fontRenderer.trimStringToWidth(name, 149), 21, 4, 0x212c31);
        int y = ySize - 95;
        fontRenderer.drawString(I18n.format("container.inventory"), 8, y, 0x344147);
        fontRenderer.drawString(activityText(), 102, y, 0x234f5b);
        fontRenderer.drawString(energyPercent() + "%", 144, y, 0x754710);
    }

    @Override
    protected void renderHoveredToolTip(int mx, int my) {
        super.renderHoveredToolTip(mx, my);
        if (YDreamUpgradePanel.getHoveredUpgradeSlot(upgrades, guiLeft, guiTop, mx, my) != null) {
            drawHoveringText(YDreamUpgradePanel.getCompatibleUpgradesTooltip(acceptsOverload), mx, my);
        } else if (isPointInRegion(91, ySize - 95, 41, 9, mx, my)) {
            drawHoveringText(I18n.format("gui.ydream_additional.machine." + activityKey(), activityText()), mx, my);
        } else if (isPointInRegion(135, ySize - 95, 34, 9, mx, my)) {
            drawHoveringText(I18n.format("gui.ydream_additional.machine.energy", energyPercent() + "%"), mx, my);
        }
        for (GuiButton button : buttonList) {
            if (button instanceof YDreamIconButton icon && icon.visible && icon.isMouseOver()) {
                drawHoveringText(icon.getTooltip(), mx, my);
                break;
            }
        }
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
    }
}
