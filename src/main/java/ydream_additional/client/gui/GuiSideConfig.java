package ydream_additional.client.gui;

import ydream_additional.YDreamAdditional;
import ydream_additional.Tags;
import ydream_additional.client.gui.icon.AdaptedAE2Icon;
import ydream_additional.client.gui.icon.MachineSprite;
import ydream_additional.client.gui.widgets.AutoModeToggleButton;
import ydream_additional.client.gui.widgets.SidePolicyButton;
import ydream_additional.client.gui.widgets.YDreamIconButton;
import ydream_additional.container.ContainerSideConfig;
import ydream_additional.machine.ISideConfigHost;
import ydream_additional.machine.SideConfigData;
import ydream_additional.machine.SidePolicy;
import ydream_additional.network.OpenGuiPacket;
import ydream_additional.network.SideConfigActionPacket;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GuiSideConfig extends GuiContainer {

    private static final ResourceLocation BG = new ResourceLocation(Tags.MOD_ID, "textures/gui/side_config_menu.png");

    // 六个方向的按钮编号为 0..5。
    private static final int BTN_AUTO_IMPORT = 6;
    private static final int BTN_AUTO_EXPORT = 7;
    private static final int BTN_CLEAR = 8;
    private static final int BTN_BACK = 9;

    private final TileEntity tile;
    private AutoModeToggleButton autoImportBtn;
    private AutoModeToggleButton autoExportBtn;

    public GuiSideConfig(InventoryPlayer playerInv, TileEntity tile) {
        super(new ContainerSideConfig(playerInv, tile));
        this.tile = tile;
        this.xSize = 176;
        this.ySize = 132;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();

        // 六面十字布局，每行给中英文方向名留出独立空间。
        addSideButton(0, 47, 23, EnumFacing.UP);
        addSideButton(1, 14, 56, EnumFacing.WEST);
        addSideButton(2, 47, 56, EnumFacing.NORTH);
        addSideButton(3, 80, 56, EnumFacing.EAST);
        addSideButton(4, 14, 89, EnumFacing.SOUTH);
        addSideButton(5, 47, 89, EnumFacing.DOWN);

        // 左侧工具栏：自动输入 / 自动输出 / 清空
        // 自动开关按钮：启用=亮色背景、禁用=暗色背景
        // 位置：紧贴面板左缘的贴条工具栏（YDreamToolbar，复刻 VerticalButtonBar）
        autoImportBtn = new AutoModeToggleButton(BTN_AUTO_IMPORT,
            YDreamToolbar.buttonX(guiLeft), YDreamToolbar.buttonY(guiTop, 0),
            MachineSprite.IMPORT);
        autoExportBtn = new AutoModeToggleButton(BTN_AUTO_EXPORT,
            YDreamToolbar.buttonX(guiLeft), YDreamToolbar.buttonY(guiTop, 1),
            MachineSprite.EXPORT);
        this.buttonList.add(autoImportBtn);
        this.buttonList.add(autoExportBtn);
        this.buttonList.add(new YDreamIconButton(BTN_CLEAR,
            YDreamToolbar.iconButtonX(guiLeft), YDreamToolbar.buttonY(guiTop, 2),
            AdaptedAE2Icon.CLEAR,
            Collections.singletonList(I18n.format("gui.ydream_additional.side_config.clear"))));

        // 返回按钮位于面板右上角外侧。
        this.buttonList.add(new YDreamIconButton(BTN_BACK, guiLeft + xSize - 24, guiTop - 5,
            AdaptedAE2Icon.BACK,
            Collections.singletonList(I18n.format("gui.ydream_additional.side_config.back"))));
        refreshState();
    }

    private void addSideButton(int id, int x, int y, EnumFacing side) {
        this.buttonList.add(new SidePolicyButton(id, guiLeft + x, guiTop + y, side));
    }

    private ISideConfigHost host() {
        return tile instanceof ISideConfigHost ? (ISideConfigHost) tile : null;
    }

    /** 每帧从客户端副本刷新按钮状态与邻居方块图标（同步包到达后自动生效） */
    private void refreshState() {
        ISideConfigHost host = host();
        if (host == null) return;
        SideConfigData cfg = host.getSideConfig();
        for (GuiButton b : this.buttonList) {
            if (b instanceof SidePolicyButton) {
                SidePolicyButton sb = (SidePolicyButton) b;
                sb.setPolicy(cfg.get(sb.getSide()));
                sb.setOverlay(neighborStack(sb.getSide()));
            }
        }
        // 启用/禁用切换亮暗背景 + tooltip 状态行
        autoImportBtn.setEnabledState(cfg.isAutoImport());
        autoExportBtn.setEnabledState(cfg.isAutoExport());
        autoImportBtn.setTooltip(Arrays.asList(
            I18n.format("gui.ydream_additional.side_config.auto_import"), onOff(cfg.isAutoImport())));
        autoExportBtn.setTooltip(Arrays.asList(
            I18n.format("gui.ydream_additional.side_config.auto_export"), onOff(cfg.isAutoExport())));
    }

    /**
     * 显示相邻方块的物品图标，空气不显示图标。
     * 用 getPickBlock（创造中键选取语义）拿展示用物品，避免 getMetaFromState 造出
     * 无物品模型的 stack 而渲染成丢失贴图棋盘格；模型仍缺失的兜底不渲染。
     */
    private ItemStack neighborStack(EnumFacing side) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || tile == null) return ItemStack.EMPTY;
        BlockPos np = tile.getPos().offset(side);
        IBlockState state = mc.world.getBlockState(np);
        ItemStack stack;
        try {
            stack = state.getBlock().getPickBlock(state,
                new net.minecraft.util.math.RayTraceResult(
                    net.minecraft.util.math.RayTraceResult.Type.BLOCK,
                    new net.minecraft.util.math.Vec3d(np.getX() + 0.5, np.getY() + 0.5, np.getZ() + 0.5),
                    side.getOpposite(), np),
                mc.world, np, mc.player);
        } catch (Exception e) {
            Item item = Item.getItemFromBlock(state.getBlock());
            stack = item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
        }
        if (stack.isEmpty()) return ItemStack.EMPTY;
        // 模型缺失的方块不渲染图标（防止紫黑棋盘格）
        net.minecraft.client.renderer.block.model.IBakedModel model =
            mc.getRenderItem().getItemModelMesher().getItemModel(stack);
        if (model == mc.getRenderItem().getItemModelMesher().getModelManager().getMissingModel()) {
            return ItemStack.EMPTY;
        }
        return stack;
    }

    private static String onOff(boolean v) {
        return I18n.format(v ? "gui.ydream_additional.side_config.on" : "gui.ydream_additional.side_config.off");
    }

    private static String policyName(SidePolicy p) {
        switch (p) {
            case INSERT: return I18n.format("gui.ydream_additional.side_config.policy.insert");
            case EXTRACT: return I18n.format("gui.ydream_additional.side_config.policy.extract");
            case NONE: return I18n.format("gui.ydream_additional.side_config.policy.none");
            default: return I18n.format("gui.ydream_additional.side_config.policy.all");
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        ISideConfigHost host = host();
        if (host == null) return;
        int id = button.id;
        if (id >= 0 && id < 6) {
            EnumFacing side = ((SidePolicyButton) button).getSide();
            YDreamAdditional.NETWORK.sendToServer(SideConfigActionPacket.cycleSide(tile.getPos(), side));
        } else if (id == BTN_AUTO_IMPORT) {
            YDreamAdditional.NETWORK.sendToServer(SideConfigActionPacket.toggleAutoImport(tile.getPos()));
        } else if (id == BTN_AUTO_EXPORT) {
            YDreamAdditional.NETWORK.sendToServer(SideConfigActionPacket.toggleAutoExport(tile.getPos()));
        } else if (id == BTN_CLEAR) {
            YDreamAdditional.NETWORK.sendToServer(SideConfigActionPacket.clearSides(tile.getPos()));
        } else if (id == BTN_BACK) {
            YDreamAdditional.NETWORK.sendToServer(new OpenGuiPacket(tile.getPos(), host.getMachineGuiId()));
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        refreshState();
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(BG);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        // 左侧工具栏贴条背景（3 个按钮高）
        YDreamToolbar.draw(guiLeft, guiTop, 3);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("ydream_additional.menu.title.side_config_menu"), 21, 5, 0x212c31);
        SidePolicy highlighted = null;
        for (GuiButton button : buttonList) {
            if (button instanceof SidePolicyButton side) {
                if (side.isMouseOver()) highlighted = side.getPolicy();
                String dir = I18n.format("gui.ydream_additional.side_config.dir." + side.getSide().getName());
                fontRenderer.drawString(dir, side.x - guiLeft + (side.width - fontRenderer.getStringWidth(dir)) / 2,
                        side.y - guiTop + 21, side.isMouseOver() ? 0x82f5dc : 0xeaf2f2);
            }
        }

        // 指向某一面时直接标记对应图例，避免屏幕中心的悬浮框遮住相邻按钮。
        for (SidePolicy policy : SidePolicy.values()) {
            int y = 34 + policy.ordinal() * 22;
            if (policy == highlighted) {
                drawRect(109, y - 4, 111, y + 11, 0xff20343a);
                drawRect(129, y + 10, 129 + fontRenderer.getStringWidth(policyName(policy)), y + 11, 0xff20343a);
            }
            fontRenderer.drawString(policyName(policy), 129, y, 0x273436);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        for (GuiButton btn : this.buttonList) {
            if (!btn.visible || !btn.isMouseOver()) continue;
            List<String> tooltip = switch (btn) {
                case AutoModeToggleButton auto -> auto.getTooltip();
                case YDreamIconButton icon -> icon.getTooltip();
                default -> null;
            };
            if (tooltip != null && !tooltip.isEmpty()) {
                drawHoveringText(tooltip, mouseX, mouseY);
                break;
            }
        }
    }
}
