package ydream_additional.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import ydream_additional.YDreamAdditional;
import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.widgets.YDreamIconButton;
import ydream_additional.container.ContainerEntropyVariationChamber;
import ydream_additional.network.EntropyModeTogglePacket;
import ydream_additional.tile.entropy.TileEntropyVariationChamber;

import java.util.List;

public class GuiEntropyVariationChamber extends GuiMachine<ContainerEntropyVariationChamber, TileEntropyVariationChamber> implements IUpgradePanelGui {
    public GuiEntropyVariationChamber(InventoryPlayer playerInv, TileEntropyVariationChamber tile) {
        super(new ContainerEntropyVariationChamber(playerInv, tile), tile, "entropy_variation_reaction_chamber_menu", 178);
        upgradePanel(menu.getUpgradeSlots(), true);
    }

    private static final int TANK_CAPACITY = 8000;
    private static final int TANK_LEFT = 8, TANK_RIGHT = 150, TANK_TOP = 20, TANK_WIDTH = 18, TANK_HEIGHT = 60;
    private YDreamIconButton modeButton;

    @Override
    protected int sideButtonRow() {
        return 1;
    }

    @Override
    public void initGui() {
        super.initGui();
        modeButton = addButton(new YDreamIconButton(0, YDreamToolbar.iconButtonX(guiLeft),
                YDreamToolbar.buttonY(guiTop, 0), MachineSprite.HEAT, List.of()));
        updateMode();
    }

    private void updateMode() {
        boolean heat = tile.getField(2) == 0;
        modeButton.setIcon(heat ? MachineSprite.HEAT : MachineSprite.COOL);
        String key = "ydream_additional.machine_settings.entropy_change_mode.";
        modeButton.setTooltip(List.of(I18n.format(key + "title"), I18n.format(key + (heat ? "increase.desc" : "decrease.desc"))));
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        updateMode();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == modeButton) {
            YDreamAdditional.NETWORK.sendToServer(new EntropyModeTogglePacket(tile.getPos()));
        } else {
            super.actionPerformed(button);
        }
    }

    @Override
    protected int progressPercent() {
        return tile.getClientProgressPct();
    }

    @Override
    protected int energyPercent() {
        return tile.getField(1);
    }

    @Override
    protected void drawProcess(int progress, int energy) {
        drawHorizontal(75, 43, 179, 18, 16, 15, progress);
        drawEnergy(135, 40, energy);
        drawTank(TANK_LEFT, tile.getField(3), tile.getField(4));
        drawTank(TANK_RIGHT, tile.getField(5), 1);
    }

    private void drawTank(int x, int amount, int type) {
        if (amount <= 0) return;
        // 裁剪带刻度的液体贴图，刻度位置不随液位移动。
        int h = Math.clamp(amount * (TANK_HEIGHT - 2) / TANK_CAPACITY, 1, TANK_HEIGHT - 2);
        int top = TANK_HEIGHT - 2 - h;
        drawTexturedModalRect(guiLeft + x + 1, guiTop + TANK_TOP + 1 + top, type == 2 ? 192 : 176,
                60 + top, TANK_WIDTH - 2, h);
    }

    @Override
    protected void renderHoveredToolTip(int mx, int my) {
        super.renderHoveredToolTip(mx, my);
        drawTankTooltip(mx, my, TANK_LEFT, tile.getField(3), tile.getField(4));
        drawTankTooltip(mx, my, TANK_RIGHT, tile.getField(5), 1);
    }

    private void drawTankTooltip(int mx, int my, int x, int amount, int type) {
        if (!isPointInRegion(x, TANK_TOP, TANK_WIDTH, TANK_HEIGHT, mx, my)) return;
        drawHoveringText(List.of(
                I18n.format(type == 2 ? "gui.ydream_additional.entropy.fluid.lava" : "gui.ydream_additional.entropy.fluid.water"),
                I18n.format("gui.ydream_additional.entropy.fluid.amount", amount, TANK_CAPACITY)), mx, my);
    }
}
