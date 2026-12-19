package ydream_additional.block.ender;

import ydream_additional.tile.ender.TileExtendedEnderInterface;

import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class ExtendedEnderInterfaceBlock extends EnderInterfaceBlock {

    @Nullable
    @Override
    public TileEntity createTileEntity(World w, IBlockState s) {
        return new TileExtendedEnderInterface();
    }
}
