package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.api.linker.broadcast.BroadcastFrequencyBand;
import ydream_additional.api.linker.broadcast.networking.FrequencyBandDetailInfo;
import ydream_additional.api.util.GlobalPos;
import ydream_additional.client.gui.widgets.YDreamTextField;
import ydream_additional.container.ContainerFrequencyBandManager;
import ydream_additional.network.EnderBroadcasterActionPacket;
import ydream_additional.network.FrequencyBandActionPacket;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GuiFrequencyBandManager extends GuiBroadcastSubMenu {
    private static final Area APPLY = new Area(144, 167, 60, 16);
    private static final Area PUBLIC = new Area(12, 185, 86, 17);
    private static final Area COPY = new Area(100, 185, 104, 17);
    private static final Area WHITELIST = new Area(12, 204, 94, 16);
    private static final Area DELETE = new Area(110, 204, 94, 16);
    private final Rows rows = new Rows(10, 57, 196, 7, 15);
    private record Entry(GlobalPos pos, boolean sender) {}
    private final List<Entry> entries = new ArrayList<>();
    private YDreamTextField password;
    private FrequencyBandDetailInfo detail;
    private long usable, used;
    private int removeTicks;

    public GuiFrequencyBandManager(InventoryPlayer pi, TileEntity t) {
        super(new ContainerFrequencyBandManager(pi, t), t, "frequency_band_manager", "frequency_band_manager", 216, 232);
    }

    @Override
    public void initGui() {
        super.initGui();
        password = input(0, 12, 169, 128, "ydream_additional.menu.frequency_manager_menu.input_password_field", true);
        requestData(FrequencyBandActionPacket.REQUEST_BAND_DETAIL);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (removeTicks > 0) removeTicks--;
        if (tick % 10 == 0) requestData(FrequencyBandActionPacket.REQUEST_BAND_DETAIL);
    }

    public void acceptDetail(FrequencyBandDetailInfo info, long usable, long used) {
        if (info == null) return;
        if (detail != null && !detail.getName().equals(info.getName())) {
            removeTicks = 0;
            password.setText("");
            rows.scroll(0);
        }
        detail = info;
        this.usable = usable;
        this.used = used;
        entries.clear();
        for (GlobalPos pos : info.getSenderList()) entries.add(new Entry(pos, true));
        for (GlobalPos pos : info.getReceiverList()) entries.add(new Entry(pos, false));
        rows.size(entries.size());
    }

    private boolean connected() {
        return detail != null && !detail.getName().isEmpty();
    }

    @Override
    protected void submit() {
        // 留空代表清除原密码，只允许显式点击按钮，避免误按回车清空。
        if (connected() && !password.getText().isEmpty()) applyPassword();
    }

    private void applyPassword() {
        YDreamAdditional.NETWORK.sendToServer(FrequencyBandActionPacket.withStrings(
                tilePos, FrequencyBandActionPacket.CHANGE_PASSWORD, password.getText(), ""));
        password.setText("");
        password.setFocused(false);
    }

    private void changeFlag(byte action, boolean value) {
        YDreamAdditional.NETWORK.sendToServer(FrequencyBandActionPacket.withFlag(tilePos, action, value));
        requestData(FrequencyBandActionPacket.REQUEST_BAND_DETAIL);
    }

    @Override
    protected boolean clickControl(int x, int y) {
        if (!connected()) return false;
        if (DELETE.contains(x, y)) {
            if (removeTicks > 0) {
                removeTicks = 0;
                requestData(FrequencyBandActionPacket.REMOVE_BAND);
            } else {
                removeTicks = 60;
            }
            return true;
        }
        removeTicks = 0;
        if (APPLY.contains(x, y)) applyPassword();
        else if (PUBLIC.contains(x, y)) changeFlag(FrequencyBandActionPacket.CHANGE_PUBLIC, !detail.isPublic());
        else if (COPY.contains(x, y)) changeFlag(FrequencyBandActionPacket.CHANGE_MEMORY_CARD, !detail.isAllowedMemoryCardCopy());
        else if (WHITELIST.contains(x, y)) navigate(EnderBroadcasterActionPacket.OPEN_WHITELIST);
        else {
            int index = rows.index(x, y);
            if (index < 0) return false;
            GlobalPos target = entries.get(index).pos;
            // 仅最右 16 像素断开，行内其余位置保留管理员传送操作。
            byte action = x >= rows.track.x() - 16 ? FrequencyBandActionPacket.DISCONNECT_BROADCASTER
                    : FrequencyBandActionPacket.TAP_BROADCASTER;
            YDreamAdditional.NETWORK.sendToServer(FrequencyBandActionPacket.withTarget(
                    tilePos, action, target.getDimension(), target.getPos()));
        }
        return true;
    }

    @Override
    protected void drawPanel() {
        if (!connected()) {
            centered(detail == null ? caption("loading") : I18n.format("ydream_additional.gui.no_band"), rows.bounds, MUTED);
            return;
        }
        fit(detail.getName(), 13, 26, 111, TEXT);
        String usage = used + " / " + channelLimit(usable);
        int w = Math.min(74, fontRenderer.getStringWidth(usage));
        fit(usage, 203 - w, 26, w, PURPLE);
        if (hovered(new Area(128, 23, 76, 15))) {
            boolean adHoc = tile instanceof ydream_additional.tile.ender.TileEnderBroadcaster broadcaster && broadcaster.isControllerlessBand();
            hint(caption(adHoc ? "network_hint" : "usage_hint", used, channelLimit(usable)));
        }
        var error = detail.getErrorState();
        String message = I18n.format("ydream_additional.menu.frequency_manager_menu.band_error." + error.name().toLowerCase(Locale.ROOT));
        fit(message, 13, 41, 190, error == BroadcastFrequencyBand.BandError.FINE ? TEAL : AMBER);
        rows.draw(caption("no_devices"), this::drawDevice);
        stepButton(APPLY, I18n.format("ydream_additional.menu.frequency_manager_menu.confirm_password_button"));
        if (hovered(APPLY)) hint(caption("change_hint"));
        toggle(PUBLIC, detail.isPublic(), false);
        toggle(COPY, detail.isAllowedMemoryCardCopy(), true);
        stepButton(WHITELIST, caption("whitelist") + " >");
        fill(DELETE, removeTicks > 0 ? 0xff653644 : hovered(DELETE) ? 0xff462c39 : 0xff352732);
        centered(caption(removeTicks > 0 ? "confirm_delete" : "delete"), DELETE, removeTicks > 0 ? TEXT : WARNING);
        if (hovered(DELETE)) hint(I18n.format(removeTicks > 0 ? "ydream_additional.menu.frequency_manager_menu.click_again"
                : "ydream_additional.menu.frequency_manager.button.remove_band"));
    }

    private void drawDevice(int index, Area row) {
        Entry entry = entries.get(index);
        BlockPos pos = entry.pos.getPos();
        String coords = entry.pos.getDimension() + " : " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
        int y = row.y() + 3;
        fit(caption(entry.sender ? "send" : "receive"), 14, y, 45, entry.sender ? PURPLE : TEAL);
        fit(coords, 62, y, 118, TEXT);
        Area disconnect = new Area(rows.track.x() - 16, row.y(), 16, row.h());
        if (hovered(disconnect)) fill(disconnect, 0xff462c39);
        centered("x", disconnect, WARNING);
        if (hovered(row)) hint(coords + "\n" + caption(hovered(disconnect) ? "disconnect" : "teleport"));
    }
}
