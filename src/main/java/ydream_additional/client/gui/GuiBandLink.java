package ydream_additional.client.gui;

import ydream_additional.client.gui.widgets.YDreamTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;

abstract class GuiBandLink extends GuiBroadcastSubMenu {
    private static final Area SENDER = new Area(13, 87, 81, 18);
    private static final Area RECEIVER = new Area(98, 87, 81, 18);
    private static final Area LINK = new Area(13, 114, 166, 18);
    private final String selected;
    private final boolean receiverOnly;
    private boolean asSender;
    private YDreamTextField password;

    GuiBandLink(Container container, TileEntity tile, String band, boolean receiverOnly) {
        super(container, tile, "frequency_band_link", "frequency_band_link", 192, 144);
        // 仅在构造时接收所选频段，窗口缩放会多次调用 initGui。
        selected = band == null ? "" : band;
        this.receiverOnly = receiverOnly;
        asSender = !receiverOnly;
    }

    protected abstract void connect(String band, String password, boolean sender);

    @Override
    public void initGui() {
        super.initGui();
        password = input(0, 14, 68, 164, "ydream_additional.menu.frequency_band_menu.input_password", true);
    }

    @Override
    protected void submit() {
        if (!selected.isEmpty()) connect(selected, password.getText(), asSender);
    }

    @Override
    protected boolean clickControl(int x, int y) {
        if (LINK.contains(x, y)) submit();
        else if (!receiverOnly && SENDER.contains(x, y)) asSender = true;
        else if (!receiverOnly && RECEIVER.contains(x, y)) asSender = false;
        else return false;
        return true;
    }

    @Override
    protected void drawPanel() {
        boolean linked = !selected.isEmpty() && selected.equals(currentBand());
        fit(caption("name"), 14, 26, 86, MUTED);
        String status = I18n.format("ydream_additional.menu.frequency_band_menu." + (linked ? "connected" : "not_connected"));
        int w = Math.min(74, fontRenderer.getStringWidth(status));
        fit(status, 178 - w, 26, w, linked ? TEAL : MUTED);
        fit(selected, 14, 39, 164, TEXT);
        fit(caption("password"), 14, 56, 164, MUTED);
        if (receiverOnly) {
            centered(caption("receiver_only"), new Area(13, 87, 166, 18), TEAL);
        } else {
            role(SENDER, true);
            role(RECEIVER, false);
        }
        primary(LINK, caption("link"), !selected.isEmpty());
    }

    private void role(Area area, boolean sender) {
        boolean active = sender == asSender;
        if (active || hovered(area)) fill(area, active ? 0xff332b44 : 0xff333142);
        if (active) drawRect(area.x(), area.y() + 16, area.x() + area.w(), area.y() + 18, 0xff896bb0);
        centered(I18n.format("ydream_additional.menu.frequency_band_menu." + (sender ? "as_sender" : "as_receiver")),
                area, active ? PURPLE : MUTED);
    }
}
