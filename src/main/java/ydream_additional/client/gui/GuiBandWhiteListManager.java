package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.api.networking.ServerPlayerInfo;
import ydream_additional.container.ContainerBandWhiteListManager;
import ydream_additional.network.EnderBroadcasterActionPacket;
import ydream_additional.network.FrequencyBandActionPacket;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GuiBandWhiteListManager extends GuiBroadcastSubMenu {
    private final Column members = new Column(10, true);
    private final Column others = new Column(155, false);

    public GuiBandWhiteListManager(InventoryPlayer pi, TileEntity t) {
        super(new ContainerBandWhiteListManager(pi, t), t, "band_white_list_manager", "band_white_list_manager", 304, 222);
    }

    @Override
    public void initGui() {
        super.initGui();
        requestData(FrequencyBandActionPacket.REQUEST_WHITELIST);
    }

    @Override
    protected void goBack() {
        navigate(EnderBroadcasterActionPacket.OPEN_BAND_MANAGER);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (tick % 20 == 0) requestData(FrequencyBandActionPacket.REQUEST_WHITELIST);
    }

    public void acceptWhitelist(ServerPlayerInfo wl, ServerPlayerInfo otherPlayers) {
        members.update(wl);
        others.update(otherPlayers);
    }

    @Override
    protected boolean clickControl(int x, int y) {
        return members.click(x, y) || others.click(x, y);
    }

    @Override
    protected void drawPanel() {
        members.draw();
        others.draw();
    }

    private final class Column {
        private final Rows rows;
        private final boolean member;
        private final List<Map.Entry<UUID, String>> players = new ArrayList<>();

        Column(int x, boolean member) {
            rows = new Rows(x, 36, 139, 11, 16);
            this.member = member;
        }

        void update(ServerPlayerInfo info) {
            players.clear();
            if (info != null && info.getPlayerInfo() != null) players.addAll(info.getPlayerInfo().entrySet());
            rows.size(players.size());
        }

        boolean click(int x, int y) {
            int index = rows.index(x, y);
            if (index < 0) return false;
            YDreamAdditional.NETWORK.sendToServer(FrequencyBandActionPacket.withUuid(
                    tilePos, FrequencyBandActionPacket.WHITELIST_TOGGLE, players.get(index).getKey()));
            requestData(FrequencyBandActionPacket.REQUEST_WHITELIST);
            return true;
        }

        void draw() {
            int x = rows.bounds.x();
            int color = member ? TEAL : PURPLE;
            fit(I18n.format("ydream_additional.menu.band_whitelist." + (member ? "whitelist" : "other")), x + 4, 24, 102, color);
            centered(Integer.toString(players.size()), new Area(x + 107, 21, 30, 14), MUTED);
            rows.draw(caption("no_players"), (index, row) -> {
                String name = players.get(index).getValue();
                fit(name, x + 4, row.y() + 4, 111, TEXT);
                centered(member ? "-" : "+", new Area(x + 116, row.y(), 16, 16), member ? WARNING : TEAL);
                if (hovered(row)) hint(caption(member ? "remove_player" : "add_player", name));
            });
        }
    }
}
