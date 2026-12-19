/*
 * Renders the rotating antenna (on_top / off_top) on top of the emitter's base,
 * and — when link status is enabled — the pending and linked beams, target markers
 * and the two Chebyshev range wireframes.
 */
package ydream_additional.client.render;

import ae2.api.orientation.IOrientableBlock;
import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;
import ydream_additional.tile.ender.TileEnderEmitter;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.common.model.TRSRTransformation;

import org.lwjgl.opengl.GL11;

import java.util.List;

public class EnderEmitterTESR extends TileEntitySpecialRenderer<TileEnderEmitter> {

    private static final ResourceLocation ON_TOP =
            new ResourceLocation(Tags.MOD_ID, "block/me_ender_emitter/on_top");
    private static final ResourceLocation OFF_TOP =
            new ResourceLocation(Tags.MOD_ID, "block/me_ender_emitter/off_top");

    private static final int MAX_BEAMS_PER_SET = 512;

    // 星环中心在下半格局部坐标 (8, 24, 8)，不随天线绕 Y 轴旋转。
    private static final Vec3d RING = new Vec3d(0.5, 1.5, 0.5);
    private static final int LINKED = 0x48F2D0;
    private static final int PENDING = 0xFFAB42;
    private static final int PULSE_TICKS = 40;

    // 自动连接范围（偏青绿）
    private static final float AUTO_R = 0.20f, AUTO_G = 0.95f, AUTO_B = 0.75f;
    // 最大连接范围（偏黄橙）
    private static final float MAX_R = 1.00f, MAX_G = 0.85f, MAX_B = 0.15f;

    private IBakedModel onTop;
    private IBakedModel offTop;

    private IBakedModel getOnTop() {
        if (this.onTop == null) this.onTop = bake(ON_TOP);
        return this.onTop;
    }

    private IBakedModel getOffTop() {
        if (this.offTop == null) this.offTop = bake(OFF_TOP);
        return this.offTop;
    }

    private static IBakedModel bake(ResourceLocation modelId) {
        try {
            return ModelLoaderRegistry.getModel(modelId)
                    .bake(TRSRTransformation.identity(), DefaultVertexFormats.BLOCK,
                            texture -> Minecraft.getMinecraft().getTextureMapBlocks()
                                    .getAtlasSprite(texture.toString()));
        } catch (Exception e) {
            YDreamAdditional.LOGGER.error("Failed to bake ender emitter top model {}", modelId, e);
            return null;
        }
    }

    @Override
    public void render(TileEnderEmitter tile, double x, double y, double z, float partialTicks,
                       int destroyStage, float alpha) {
        World world = tile.getWorld();
        if (world == null) return;

        renderTopModel(tile, world, x, y, z, partialTicks);

        if (tile.isShowLinkStatus()) {
            renderLinkStatus(tile, x, y, z, partialTicks);
        }
    }

    // ---- 顶部旋转天线模型 ----
    private void renderTopModel(TileEnderEmitter tile, World world, double x, double y, double z, float partialTicks) {
        IBakedModel model = tile.isActive() ? getOnTop() : getOffTop();
        if (model == null) return;

        IBlockState blockState = world.getBlockState(tile.getPos());
        BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableBlend();
        GlStateManager.disableCull();

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        // 朝向旋转（把默认 NORTH 对齐到方块 facing）
        EnumFacing facing = EnumFacing.NORTH;
        if (blockState.getBlock() instanceof IOrientableBlock) {
            facing = ((IOrientableBlock) blockState.getBlock()).getOrientationStrategy().getFacing(blockState);
        }
        GlStateManager.translate(0.5f, 0.5f, 0.5f);
        applyFacingRotation(facing);
        GlStateManager.translate(-0.5f, -0.5f, -0.5f);

        if (tile.isActive()) {
            float angleDeg = ((world.getTotalWorldTime() + partialTicks) * 6.0f) % 360.0f;
            GlStateManager.translate(0.5f, 0.5f, 0.5f);
            GlStateManager.rotate(angleDeg, 0.0f, 1.0f, 0.0f);
            GlStateManager.translate(-0.5f, -0.5f, -0.5f);
        }

        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
        buffer.setTranslation(-tile.getPos().getX(), -tile.getPos().getY(), -tile.getPos().getZ());
        dispatcher.getBlockModelRenderer().renderModel(world, model, blockState, tile.getPos(), buffer, false);
        buffer.setTranslation(0, 0, 0);
        tessellator.draw();

        GlStateManager.popMatrix();
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        RenderHelper.enableStandardItemLighting();
    }

    // ---- 光束与范围线框 ----
    private void renderLinkStatus(TileEnderEmitter tile, double x, double y, double z, float partialTicks) {
        World world = tile.getWorld();
        if (world == null) return;

        BlockPos bePos = tile.getPos();

        List<BlockPos> pending = visibleTargets(world, tile.getPendingRenderPositionsSnapshot());
        List<BlockPos> linked = visibleTargets(world, tile.getLinkedRenderPositionsSnapshot());
        Vec3d toCamera = new Vec3d(-x - RING.x, -y - RING.y, -z - RING.z);
        double phase = (world.getTotalWorldTime() % PULSE_TICKS + partialTicks) / PULSE_TICKS;
        int autoR = clampRange(tile.getLinkDistance());
        int maxR = Math.max(autoR, clampRange(tile.getMaxLinkDistanceForClient()));
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, z);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.depthMask(false);
            GlStateManager.shadeModel(GL11.GL_SMOOTH);

            buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
            if (maxR > 0) drawLineBox(buffer, 0, 0, 0, 1, 1, 1, maxR, MAX_R, MAX_G, MAX_B, 0.55f);
            if (autoR > 0) drawLineBox(buffer, 0, 0, 0, 1, 1, 1, autoR, AUTO_R, AUTO_G, AUTO_B, 0.55f);
            for (BlockPos target : pending) markTarget(buffer, bePos, target, PENDING);
            for (BlockPos target : linked) markTarget(buffer, bePos, target, LINKED);
            tessellator.draw();

            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            for (BlockPos target : pending) drawLink(buffer, bePos, target, toCamera, phase, false);
            for (BlockPos target : linked) drawLink(buffer, bePos, target, toCamera, phase, true);
            tessellator.draw();
        } finally {
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.depthMask(true);
            GlStateManager.disableBlend();
            GlStateManager.enableCull();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.popMatrix();
        }
    }

    private static List<BlockPos> visibleTargets(World world, List<BlockPos> snapshot) {
        // 仅过滤客户端快照，两遍绘制共用同一组目标。
        List<BlockPos> targets = snapshot.subList(0, Math.min(snapshot.size(), MAX_BEAMS_PER_SET));
        targets.removeIf(pos -> !world.isBlockLoaded(pos));
        return targets;
    }

    private static void applyFacingRotation(EnumFacing facing) {
        switch (facing) {
            case NORTH: break;
            case SOUTH: GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f); break;
            case EAST:  GlStateManager.rotate(-90.0f, 0.0f, 1.0f, 0.0f); break;
            case WEST:  GlStateManager.rotate(90.0f, 0.0f, 1.0f, 0.0f); break;
            default: break;
        }
    }

    private static int clampRange(int v) {
        return Math.max(0, Math.min(v, 512));
    }

    // ---- 线框立方体（以 base 方块为 [0..1]，向四周膨胀 radius）----
    private static void drawLineBox(BufferBuilder buffer, double bx1, double by1, double bz1,
                                    double bx2, double by2, double bz2, double radius,
                                    float r, float g, float b, float a) {
        double x1 = bx1 - radius, y1 = by1 - radius, z1 = bz1 - radius;
        double x2 = bx2 + radius, y2 = by2 + radius, z2 = bz2 + radius;

        // 8 个角
        double[][] c = {
                {x1, y1, z1}, {x2, y1, z1}, {x2, y1, z2}, {x1, y1, z2},
                {x1, y2, z1}, {x2, y2, z1}, {x2, y2, z2}, {x1, y2, z2}
        };
        int[][] edges = {
                {0, 1}, {1, 2}, {2, 3}, {3, 0}, // 下
                {4, 5}, {5, 6}, {6, 7}, {7, 4}, // 上
                {0, 4}, {1, 5}, {2, 6}, {3, 7}  // 竖直
        };
        for (int[] e : edges) {
            buffer.pos(c[e[0]][0], c[e[0]][1], c[e[0]][2]).color(r, g, b, a).endVertex();
            buffer.pos(c[e[1]][0], c[e[1]][1], c[e[1]][2]).color(r, g, b, a).endVertex();
        }
    }

    // 只描角，避免相邻的机器连成一整片线框。略微外扩以免与方块表面闪烁。
    private static void markTarget(BufferBuilder buffer, BlockPos origin, BlockPos target, int color) {
        double cx = target.getX() - origin.getX() + 0.5;
        double cy = target.getY() - origin.getY() + 0.5;
        double cz = target.getZ() - origin.getZ() + 0.5;
        for (int i = 0; i < 8; i++) {
            int sx = (i & 1) == 0 ? -1 : 1;
            int sy = (i & 2) == 0 ? -1 : 1;
            int sz = (i & 4) == 0 ? -1 : 1;
            double x = cx + sx * 0.508, y = cy + sy * 0.508, z = cz + sz * 0.508;
            vertex(buffer, x, y, z, color, 220);
            vertex(buffer, x - sx * 0.20, y, z, color, 220);
            vertex(buffer, x, y, z, color, 220);
            vertex(buffer, x, y - sy * 0.20, z, color, 220);
            vertex(buffer, x, y, z, color, 220);
            vertex(buffer, x, y, z - sz * 0.20, color, 220);
        }
    }

    private static void drawLink(BufferBuilder buffer, BlockPos origin, BlockPos target,
                                 Vec3d toCamera, double phase, boolean linked) {
        Vec3d delta = new Vec3d(target.getX() - origin.getX(), target.getY() - origin.getY() - 1,
                target.getZ() - origin.getZ());
        double length = delta.length();
        if (length < 1.0e-6) return;
        Vec3d direction = delta.scale(1.0 / length);
        Vec3d side = direction.crossProduct(toCamera);
        if (side.lengthSquared() < 1.0e-6) {
            // 沿连线观察时相机向量与方向平行，换用不平行的参考轴。
            side = direction.crossProduct(Math.abs(direction.y) < 0.99 ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0));
        }
        side = side.normalize();

        if (!linked) {
            // 远距离限制虚线段数，避免大量待连接目标拖慢渲染。
            int count = Math.min(24, Math.max(3, (int) Math.ceil(length * 2)));
            for (int i = 0; i < count; i++) {
                ribbon(buffer, delta, side, i / (double) count, (i + 0.6) / count, 0.021, PENDING, 205, 205);
            }
            return;
        }

        ribbon(buffer, delta, side, 0, 1, 0.047, LINKED, 42, 65);
        ribbon(buffer, delta, side, 0, 1, 0.015, LINKED, 170, 220);
        // 按目标错开相位，密集连接不会在同一帧一起闪亮。
        double head = (phase + Math.floorMod(target.hashCode(), 97) / 97.0) % 1.0;
        double tail = Math.max(0, head - Math.min(0.24, 0.6 / length));
        if (head > tail) ribbon(buffer, delta, side, tail, head, 0.032, 0xE5FFFC, 28, 255);
    }

    // GL_QUADS 每段恰好四个顶点，宽度沿相机平面展开。
    private static void ribbon(BufferBuilder buffer, Vec3d delta, Vec3d side, double start, double end,
                               double halfWidth, int color, int startAlpha, int endAlpha) {
        double x = RING.x + delta.x * start, y = RING.y + delta.y * start, z = RING.z + delta.z * start;
        double dx = side.x * halfWidth, dy = side.y * halfWidth, dz = side.z * halfWidth;
        vertex(buffer, x + dx, y + dy, z + dz, color, startAlpha);
        vertex(buffer, x - dx, y - dy, z - dz, color, startAlpha);
        x = RING.x + delta.x * end;
        y = RING.y + delta.y * end;
        z = RING.z + delta.z * end;
        vertex(buffer, x - dx, y - dy, z - dz, color, endAlpha);
        vertex(buffer, x + dx, y + dy, z + dz, color, endAlpha);
    }

    private static void vertex(BufferBuilder buffer, double x, double y, double z, int color, int alpha) {
        buffer.pos(x, y, z).color(color >> 16, (color >> 8) & 255, color & 255, alpha).endVertex();
    }
}
