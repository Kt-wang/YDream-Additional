package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.container.ContainerFrequencyBand;
import ydream_additional.network.FrequencyBandActionPacket;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.tileentity.TileEntity;

public class GuiFrequencyBand extends GuiBandList {
    public GuiFrequencyBand(InventoryPlayer pi, TileEntity t) {
        super(new ContainerFrequencyBand(pi, t), t);
    }

    @Override
    protected void select(String name) {
        GuiFrequencyBandLink.pendingBand = name;
        YDreamAdditional.NETWORK.sendToServer(FrequencyBandActionPacket.withStrings(
                tilePos, FrequencyBandActionPacket.TRY_CONNECT, name, ""));
    }
}
