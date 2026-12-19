/*
 * ME红石钟：按间隔+脉宽输出红石脉冲。红石卡解锁红石控制模式。
 */
package ydream_additional.tile.clock;

import ae2.api.networking.IGridNodeListener;
import ae2.api.util.IConfigManager;
import ae2.api.util.IConfigurableObject;
import ae2.api.upgrades.IUpgradeInventory;
import ae2.api.upgrades.IUpgradeableObject;
import ae2.tile.grid.AENetworkedTile;
import ydream_additional.block.clock.MERedstoneClockBlock;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.me.logic.MERedstoneClockHost;
import ydream_additional.me.logic.MERedstoneClockLogic;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.EnumSet;
import java.util.List;

public class TileMERedstoneClock extends AENetworkedTile
    implements MERedstoneClockHost, IConfigurableObject, IUpgradeableObject {

    private final MERedstoneClockLogic logic = createLogic();

    protected MERedstoneClockLogic createLogic() {
        return new MERedstoneClockLogic(getMainNode(), this,
            Item.getItemFromBlock(YDreamBlocks.ME_REDSTONE_CLOCK));
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return getLogic().getUpgrades();
    }

    @Override
    public IConfigManager getConfigManager() {
        return getLogic().getConfigManager();
    }

    @Override
    public MERedstoneClockLogic getLogic() {
        return this.logic;
    }

    @Override
    public TileEntity getTileEntity() {
        return this;
    }

    @Override
    public EnumSet<EnumFacing> getTargets() {
        return EnumSet.allOf(EnumFacing.class);
    }

    @Override
    public void saveChanges() {
        markDirty();
    }

    @Override
    public void setPulseActive(boolean active) {
        if (world == null || world.isRemote) {
            return;
        }

        IBlockState state = getBlockState();
        if (!(state.getBlock() instanceof MERedstoneClockBlock)) {
            return;
        }

        boolean old = state.getValue(MERedstoneClockBlock.ACTIVE);
        if (old == active) {
            return;
        }

        ydream_additional.util.MachineActiveState.write(world, pos, this, MERedstoneClockBlock.ACTIVE, active);

        BlockPos p = getPos();
        Block block = state.getBlock();
        world.notifyNeighborsOfStateChange(p, block, false);
        for (EnumFacing dir : getTargets()) {
            world.notifyNeighborsOfStateChange(p.offset(dir), block, false);
        }

        markDirty();
    }

    @Override
    public boolean isPulseActive() {
        IBlockState state = getBlockState();
        if (!(state.getBlock() instanceof MERedstoneClockBlock)) {
            return false;
        }
        return state.getValue(MERedstoneClockBlock.ACTIVE);
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        // 节点状态变化无需额外处理（逻辑自带 Ticker）
    }

    @Override
    public ItemStack getItemFromTile() {
        return new ItemStack(YDreamBlocks.ME_REDSTONE_CLOCK);
    }

    @Override
    public void saveAdditional(NBTTagCompound data) {
        super.saveAdditional(data);
        this.logic.writeToNBT(data);
    }

    @Override
    public void loadTag(NBTTagCompound data) {
        super.loadTag(data);
        this.logic.readFromNBT(data);
    }

    @Override
    public void addAdditionalDrops(List<ItemStack> drops) {
        super.addAdditionalDrops(drops);
        this.logic.addDrops(drops);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.logic.clearContent();
    }
}
