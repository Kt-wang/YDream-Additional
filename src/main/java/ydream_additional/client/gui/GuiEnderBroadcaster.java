package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.container.ContainerEnderBroadcaster;
import ydream_additional.network.EnderBroadcasterActionPacket;
import ydream_additional.tile.ender.TileEnderBroadcaster;
import ydream_additional.tile.ender.TileEnderBroadcaster.ConnectionType;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;

public class GuiEnderBroadcaster extends GuiEnderDevice {
    private static final String HINT = "ydream_additional.menu.ender_broadcaster.button.";
    private static final Area SEND = new Area(43, 35, 39, 15);
    private static final Area RECEIVE = new Area(84, 35, 58, 15);
    private static final Area REQUEST = new Area(68, 93, 40, 16);
    private static final Area[] STEPS = {
            new Area(13, 93, 29, 16), new Area(42, 93, 26, 16),
            new Area(108, 93, 25, 16), new Area(133, 93, 30, 16)
    };
    private static final int[] DELTAS = {-10, -1, 1, 10};
    private final TileEnderBroadcaster tile;

    public GuiEnderBroadcaster(InventoryPlayer pi, TileEnderBroadcaster tile) {
        super(new ContainerEnderBroadcaster(pi, tile), "ender_broadcaster");
        this.tile = tile;
        option("create", () -> send(EnderBroadcasterActionPacket.OPEN_BAND_CREATE),
                () -> true, false, HINT + "open_frequency_create_menu");
        option("manage", () -> send(EnderBroadcasterActionPacket.OPEN_BAND_MANAGER),
                this::connected, false, HINT + "open_frequency_manager_menu");
        option("leave", () -> send(EnderBroadcasterActionPacket.DISCONNECT),
                this::connected, true, HINT + "clean_linker_connection");
    }

    private boolean connected() {
        return tile.getConnectionType() != ConnectionType.NO_CONNECTION && !tile.getBandName().isEmpty();
    }

    private void send(byte action) {
        YDreamAdditional.NETWORK.sendToServer(new EnderBroadcasterActionPacket(tile.getPos(), action));
    }

    @Override
    protected void openBands() {
        send(EnderBroadcasterActionPacket.OPEN_BAND_VIEW);
    }

    private static int delta(int index) {
        return DELTAS[index] * (isShiftKeyDown() ? 5 : 1);
    }

    @Override
    protected boolean clickControl(int x, int y) {
        if (!connected()) return false;
        // 服务端只提供翻转动作，点击已选标签不能再翻转一次。
        boolean sender = tile.getConnectionType() == ConnectionType.AS_SENDER;
        if ((sender ? RECEIVE : SEND).contains(x, y)) {
            send(EnderBroadcasterActionPacket.TOGGLE_SIDE);
            return true;
        }
        if (!sender && !tile.isControllerlessBand()) {
            for (int i = 0; i < STEPS.length; i++) {
                if (STEPS[i].contains(x, y)) {
                    YDreamAdditional.NETWORK.sendToServer(new EnderBroadcasterActionPacket(
                            tile.getPos(), EnderBroadcasterActionPacket.CHANGE_CHANNELS, delta(i)));
                    return true;
                }
            }
        }
        return false;
    }

    private void role(Area area, String label, boolean selected) {
        if (!selected && hovered(area)) {
            drawRect(area.x(), area.y(), area.x() + area.w(), area.y() + area.h(), 0xff333142);
            hint(I18n.format(HINT + "toggle_band_side.desc"));
        }
        fit(label, area.x() + 4, 38, area.w() - 6, selected ? PURPLE : MUTED);
        if (selected) {
            int start = area.x() + 2;
            drawRect(start, 48, start + Math.min(area.w() - 2, fontRenderer.getStringWidth(label) + 4), 50, 0xff896bb0);
        }
    }

    @Override
    protected void drawPanel() {
        boolean bound = connected();
        header(bound ? tile.getBandName() : "", bound && tile.isActiveForClient());
        if (!bound) {
            fit(I18n.format("ydream_additional.gui.no_connection"), 47, 38, 94, MUTED);
            channels(caption("allocated"), 0, 0, "choose", false);
            fit(caption("choose"), 13, 76, 150, TEXT);
            fit(caption("create_hint"), 13, 97, 150, MUTED);
            return;
        }
        boolean sender = tile.getConnectionType() == ConnectionType.AS_SENDER;
        role(SEND, caption("send"), sender);
        role(RECEIVE, caption("receive"), !sender);
        drawRect(82, 38, 83, 46, 0xff363447);
        int capacity = tile.isEnabledCustomChannel() ? tile.getMaxChannels() : 0;
        if (tile.isControllerlessBand() || (sender && tile.getMaxChannels() == Integer.MAX_VALUE)) {
            channels(caption(sender ? "capacity" : "allocated"), tile.isActiveForClient() ? Integer.MAX_VALUE : 0,
                    Integer.MAX_VALUE, "unlimited_hint", true);
            fit(caption("unlimited_hint"), 13, 76, 150, MUTED);
            fit(caption(sender ? "switch_hint" : "controllerless"), 13, 97, 150, TEXT);
        } else if (sender) {
            channels(caption("sending"), tile.getCouldSendChannels(), capacity, "sent_hint", true);
            metric(caption("capacity"), Integer.toString(capacity), 13, 76, 163, TEXT);
            fit(caption("switch_hint"), 13, 97, 150, MUTED);
        } else {
            int expected = tile.getExpectedChannels();
            channels(caption("allocated"), capacity, expected, "allocation_hint", true);
            metric(caption("expected"), "Shift ×5", 13, 76, 163, MUTED);
            drawRect(68, 93, 108, 109, 0xff12121b);
            centered(Integer.toString(expected), REQUEST, PURPLE);
            for (int i = 0; i < STEPS.length; i++) {
                int step = delta(i);
                stepButton(STEPS[i], (step > 0 ? "+" : "") + step);
            }
            drawRect(42, 96, 43, 106, 0xff4b485d);
            drawRect(133, 96, 134, 106, 0xff4b485d);
        }
    }
}
