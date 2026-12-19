package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.client.gui.widgets.YDreamTextField;
import ydream_additional.container.ContainerFrequencyBandCreate;
import ydream_additional.network.FrequencyBandActionPacket;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;

public class GuiFrequencyBandCreate extends GuiBroadcastSubMenu {
    private static final Area PUBLIC = new Area(11, 88, 170, 18);
    private static final Area COPY = new Area(11, 106, 170, 18);
    private static final Area CREATE = new Area(13, 134, 166, 18);
    private YDreamTextField name, password;
    private boolean isPublic, allowCopy;

    public GuiFrequencyBandCreate(InventoryPlayer pi, TileEntity t) {
        super(new ContainerFrequencyBandCreate(pi, t), t, "frequency_band_create", "frequency_band_create", 192, 164);
    }

    @Override
    public void initGui() {
        super.initGui();
        name = input(0, 14, 38, 164, "ydream_additional.menu.frequency_band_create_menu.input_band_name", false);
        password = input(1, 14, 68, 164, "ydream_additional.gui.ender.optional", true);
    }

    @Override
    protected void submit() {
        String band = name.getText().trim();
        if (band.isEmpty()) {
            password.setFocused(false);
            name.setFocused(true);
            return;
        }
        YDreamAdditional.NETWORK.sendToServer(FrequencyBandActionPacket.withCreate(
                tilePos, band, password.getText(), isPublic, allowCopy));
    }

    @Override
    protected boolean clickControl(int x, int y) {
        if (PUBLIC.contains(x, y)) isPublic = !isPublic;
        else if (COPY.contains(x, y)) allowCopy = !allowCopy;
        else if (CREATE.contains(x, y)) submit();
        else return false;
        return true;
    }

    @Override
    protected void drawPanel() {
        fit(caption("name"), 14, 26, 164, PURPLE);
        fit(caption("password"), 14, 56, 164, MUTED);
        toggle(PUBLIC, isPublic, false);
        toggle(COPY, allowCopy, true);
        boolean valid = !name.getText().trim().isEmpty();
        primary(CREATE, caption("create"), valid);
        if (!valid && hovered(CREATE)) hint(I18n.format("ydream_additional.msg.band_create.no_name"));
    }
}
