/*
 * 扩展版集成接口方块，提供 36 个槽位。
 */
package ydream_additional.block.integrated;

import ydream_additional.tile.integrated.TileExtendedIntegratedInterface;

import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class ExtendedIntegratedInterfaceBlock extends IntegratedInterfaceBlock {

    public ExtendedIntegratedInterfaceBlock() {
        super();
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World w, IBlockState s) {
        return new TileExtendedIntegratedInterface();
    }
}
