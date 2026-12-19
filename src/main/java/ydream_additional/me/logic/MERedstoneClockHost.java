package ydream_additional.me.logic;

import ae2.api.upgrades.IUpgradeableObject;
import net.minecraft.util.EnumFacing;

import java.util.EnumSet;

public interface MERedstoneClockHost extends IUpgradeableObject {

    MERedstoneClockLogic getLogic();

    net.minecraft.tileentity.TileEntity getTileEntity();

    EnumSet<EnumFacing> getTargets();

    void saveChanges();

    void setPulseActive(boolean active);

    boolean isPulseActive();
}
