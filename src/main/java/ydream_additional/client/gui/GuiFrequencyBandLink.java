package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.container.ContainerFrequencyBandLink;
import ydream_additional.network.EnderBroadcasterActionPacket;
import ydream_additional.network.FrequencyBandActionPacket;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;

public class GuiFrequencyBandLink extends GuiBandLink {
    static String pendingBand;

    public GuiFrequencyBandLink(InventoryPlayer pi, TileEntity t) {
        super(new ContainerFrequencyBandLink(pi, t), t, pendingBand, false);
        pendingBand = null;
    }

    @Override
    protected void goBack() {
        navigate(EnderBroadcasterActionPacket.OPEN_BAND_VIEW);
    }

    @Override
    protected void connect(String band, String password, boolean sender) {
        YDreamAdditional.NETWORK.sendToServer(FrequencyBandActionPacket.withLink(tilePos, band, password, sender));
    }
}
