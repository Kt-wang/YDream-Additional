package ydream_additional.block.decoration;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFufu extends BlockHorizontal {

    public static final int EXPRESSION_COUNT = 4;
    public static final PropertyInteger EXPRESSION = PropertyInteger.create("expression", 0, EXPRESSION_COUNT - 1);

    private final AxisAlignedBB northSouth;
    private final AxisAlignedBB eastWest;

    /** 尺寸采用方块模型的 0–16 坐标，底面中心固定在 (8, 0, 8)。 */
    public BlockFufu(MapColor color, double width, double depth, double height) {
        super(Material.CLOTH, color);
        northSouth = bounds(width, depth, height);
        eastWest = bounds(depth, width, height);
        setSoundType(SoundType.CLOTH);
        setHardness(0.4F);
        useNeighborBrightness = true;
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.SOUTH).withProperty(EXPRESSION, 0));
    }

    protected static AxisAlignedBB bounds(double width, double depth, double height) {
        double x = (16 - width) / 32;
        double z = (16 - depth) / 32;
        return new AxisAlignedBB(x, 0, z, 1 - x, height / 16, 1 - z);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, EXPRESSION);
    }

    // 方块高两位保存水平朝向，低两位与物品共用表情编号。
    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(FACING).getHorizontalIndex() << 2) | state.getValue(EXPRESSION);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
            .withProperty(FACING, EnumFacing.byHorizontalIndex((meta >> 2) & 3))
            .withProperty(EXPRESSION, meta & 3);
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing,
                                            float hitX, float hitY, float hitZ, int meta,
                                            EntityLivingBase placer, EnumHand hand) {
        EnumFacing front = placer == null ? EnumFacing.SOUTH : placer.getHorizontalFacing().getOpposite();
        return getDefaultState().withProperty(FACING, front).withProperty(EXPRESSION, meta & 3);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            int next = (state.getValue(EXPRESSION) + 1) % EXPRESSION_COUNT;
            world.setBlockState(pos, state.withProperty(EXPRESSION, next), 2);
        }
        return true;
    }

    @Override
    public int damageDropped(IBlockState state) {
        return state.getValue(EXPRESSION);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withProperty(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.getValue(FACING).getAxis() == EnumFacing.Axis.Z ? northSouth : eastWest;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }
}
