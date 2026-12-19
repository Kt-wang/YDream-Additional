package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.container.ContainerEnderEmitterFrequencyBandLink;
import ydream_additional.network.EnderEmitterActionPacket;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;

public class GuiEnderEmitterFrequencyBandLink extends GuiBandLink {
    static String pendingBand;

    public GuiEnderEmitterFrequencyBandLink(InventoryPlayer pi, TileEntity t) {
        super(new ContainerEnderEmitterFrequencyBandLink(pi, t), t, pendingBand, true);
        pendingBand = null;
    }

    @Override
    protected void goBack() {
        YDreamAdditional.NETWORK.sendToServer(new EnderEmitterActionPacket(tilePos, EnderEmitterActionPacket.OPEN_BAND_MENU));
    }

    @Override
    protected void connect(String band, String password, boolean sender) {
        YDreamAdditional.NETWORK.sendToServer(new EnderEmitterActionPacket(
                tilePos, EnderEmitterActionPacket.CONNECT_BAND, band, password));
    }
}
