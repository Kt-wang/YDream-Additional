package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.container.ContainerEnderEmitter;
import ydream_additional.network.EnderEmitterActionPacket;
import ydream_additional.tile.ender.TileEnderEmitter;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;

public class GuiEnderEmitter extends GuiEnderDevice {
    private static final String HINT = "ydream_additional.menu.ender_emitter.button.";
    private static final Area EYE = new Area(144, 72, 21, 16);
    private static final Area MINUS = new Area(68, 93, 21, 16);
    private static final Area RADIUS = new Area(89, 93, 53, 16);
    private static final Area PLUS = new Area(142, 93, 21, 16);
    private final TileEnderEmitter tile;

    public GuiEnderEmitter(InventoryPlayer pi, TileEnderEmitter tile) {
        super(new ContainerEnderEmitter(pi, tile), "ender_emitter");
        this.tile = tile;
        toggle("show_links", this::toggleLinks, tile::isShowLinkStatus, this::linkHint);
        toggle("auto", () -> send(EnderEmitterActionPacket.TOGGLE_AUTO_MODE), tile::isAutoMode,
                () -> modeHint("auto_link_mode", tile.isAutoMode()));
        toggle("cables", () -> send(EnderEmitterActionPacket.TOGGLE_AUTO_LINK_CABLE), tile::allowAutoLinkCableLike,
                () -> modeHint("auto_link_cable_mode", tile.allowAutoLinkCableLike()));
        option("scan", () -> send(EnderEmitterActionPacket.SCAN_ALL), () -> true, false, HINT + "try_sacn_all");
        option("unlink_all", () -> send(EnderEmitterActionPacket.DESTROY_ALL), () -> true, true, HINT + "destroy_all");
        option("leave", () -> send(EnderEmitterActionPacket.CLEAN_BAND_CONNECTION),
                tile::isConnectedToBand, true, HINT + "clean_band_connection");
    }

    private void send(byte action) {
        YDreamAdditional.NETWORK.sendToServer(new EnderEmitterActionPacket(tile.getPos(), action));
    }

    @Override
    protected void openBands() {
        send(EnderEmitterActionPacket.OPEN_BAND_MENU);
    }

    private void toggleLinks() {
        send(EnderEmitterActionPacket.TOGGLE_SHOW_RANGE);
    }

    private String linkHint() {
        String key = "ydream_additional.machine_settings.emitter_links.";
        return String.join("\n", I18n.format(key + "title"),
                I18n.format(key + (tile.isShowLinkStatus() ? "shown" : "hidden")),
                I18n.format(key + "linked"), I18n.format(key + "pending"));
    }

    private static String modeHint(String mode, boolean enabled) {
        String key = "ydream_additional.machine_settings." + mode + ".";
        return I18n.format(key + "title") + "\n" + I18n.format(key + (enabled ? "enable.desc" : "disable.desc"));
    }

    @Override
    protected boolean clickControl(int x, int y) {
        if (EYE.contains(x, y)) {
            toggleLinks();
            return true;
        }
        if (!MINUS.contains(x, y) && !PLUS.contains(x, y)) return false;
        int delta = (PLUS.contains(x, y) ? 1 : -1) * (isShiftKeyDown() ? 5 : 1);
        YDreamAdditional.NETWORK.sendToServer(new EnderEmitterActionPacket(
                tile.getPos(), EnderEmitterActionPacket.CHANGE_DISTANCE, delta));
        return true;
    }

    @Override
    protected void drawPanel() {
        boolean connected = tile.isConnectedToBand();
        header(tile.getBandName(), tile.isActive());
        boolean adHoc = connected && tile.isControllerlessBandForClient();
        if (adHoc) fit(caption("controllerless"), 47, 38, 94, TEAL);
        else metric(caption("local"), Integer.toString(tile.getUsedChannelsForClient()), 47, 38, 139, TEXT);
        channels(caption(adHoc ? "network_usage" : "band_usage"), connected ? tile.getBandUsedChannelsForClient() : 0,
                connected ? tile.getBandTotalChannelsForClient() : 0, adHoc ? "network_hint" : connected ? "usage_hint" : "local_hint", connected);
        metric(caption("linked"), Integer.toString(tile.getLinkedCount()), 13, 76, 66, TEAL);
        drawRect(70, 76, 71, 84, 0xff363447);
        metric(caption("pending"), Integer.toString(tile.getPendingLinkCount()), 76, 76, 141, AMBER);
        if (hovered(EYE)) {
            drawRect(144, 72, 165, 88, 0xff333142);
            hint(linkHint());
        }
        // 开关与世界连线读取同一状态，关闭时图标带斜线。
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(background);
        drawTexturedModalRect(149, 75, tile.isShowLinkStatus() ? 176 : 188, 0, 11, 9);
        fit(caption("radius"), 13, 97, 53, MUTED);
        stepButton(MINUS, "-");
        stepButton(PLUS, "+");
        drawRect(89, 93, 142, 109, 0xff12121b);
        centered(tile.getLinkDistance() + " / " + tile.getMaxLinkDistanceForClient(), RADIUS, TEXT);
        if (hovered(MINUS)) hint(I18n.format(HINT + "reduce_distance"));
        if (hovered(PLUS)) hint(I18n.format(HINT + "add_distance"));
    }
}
