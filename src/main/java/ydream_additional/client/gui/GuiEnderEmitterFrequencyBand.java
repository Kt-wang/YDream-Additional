package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.container.ContainerEnderEmitterFrequencyBand;
import ydream_additional.network.EnderEmitterActionPacket;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;

public class GuiEnderEmitterFrequencyBand extends GuiBandList {
    public GuiEnderEmitterFrequencyBand(InventoryPlayer pi, TileEntity t) {
        super(new ContainerEnderEmitterFrequencyBand(pi, t), t);
    }

    @Override
    protected void goBack() {
        YDreamAdditional.NETWORK.sendToServer(new EnderEmitterActionPacket(tilePos, EnderEmitterActionPacket.OPEN_MAIN));
    }

    @Override
    protected void select(String name) {
        GuiEnderEmitterFrequencyBandLink.pendingBand = name;
        YDreamAdditional.NETWORK.sendToServer(new EnderEmitterActionPacket(tilePos, EnderEmitterActionPacket.OPEN_LINK_MENU, name));
    }
}
