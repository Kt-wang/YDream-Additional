package ydream_additional.core;

import ydream_additional.Tags;
import ydream_additional.block.decoration.BlockFufu;
import ydream_additional.client.render.EnderBroadcasterTESR;
import ydream_additional.client.render.EnderEmitterTESR;
import ydream_additional.tile.ender.TileEnderBroadcaster;
import ydream_additional.tile.ender.TileEnderEmitter;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Client-side proxy for common mod functionality.
 */
public class AppEngClient extends AppEngServer {

    private final EnderBroadcasterTESR broadcasterRenderer = new EnderBroadcasterTESR();

    public void preInit(FMLPreInitializationEvent event) {
        // Register this instance for ModelRegistryEvent (fires after block registrations)
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(broadcasterRenderer);

        // 谐振ME驱动器：自定义 baked model（外壳 + 舱内元件动态渲染），参考 AE2 InitBuiltInModels
        net.minecraftforge.client.model.ModelLoaderRegistry.registerLoader(new ResonatingDriveModelLoader());

        // 部件模型注册必须在 preInit（fork PartModels.registerModels 仅允许预初始化阶段）
        registerPartModels();

        // [P] 查看谐振样板：AE2 的 PatternGuiHandler 按 details 的具体类查表，
        // 自定义样板类型必须自己注册，否则按 P 无反应。
        ae2.client.gui.pattern.PatternGuiHandler.register(
            ydream_additional.me.crafting.ResonatingPatternDetails.class,
            pattern -> {
                net.minecraft.entity.player.InventoryPlayer inv =
                    net.minecraft.client.Minecraft.getMinecraft().player.inventory;
                return new ydream_additional.client.gui.pattern.GuiResonatingPattern(
                    new ydream_additional.container.pattern.ContainerResonatingPattern(inv, pattern), inv);
            });
    }

    /** 谐振驱动器模型加载器：拦截 ydream_additional:builtin/resonating_drive
     *  （AE2 的 BuiltInModelLoader 只接 ae2 域，只能自己注册一个）
     */
    private static class ResonatingDriveModelLoader
        implements net.minecraftforge.client.model.ICustomModelLoader {
        private static final String PATH = "builtin/resonating_drive";
        private final ydream_additional.client.render.model.ResonatingDriveModel model =
            new ydream_additional.client.render.model.ResonatingDriveModel();

        @Override
        public boolean accepts(ResourceLocation modelLocation) {
            return Tags.MOD_ID.equals(modelLocation.getNamespace())
                && modelLocation.getPath().endsWith(PATH);
        }

        @Override
        public net.minecraftforge.client.model.IModel loadModel(ResourceLocation modelLocation) {
            return model;
        }

        @Override
        public void onResourceManagerReload(net.minecraft.client.resources.IResourceManager resourceManager) {
        }
    }

    @SubscribeEvent
    public void onModelRegistry(ModelRegistryEvent event) {
        // Register item models for all blocks
        for (Block block : ForgeRegistries.BLOCKS.getValuesCollection()) {
            ResourceLocation rl = block.getRegistryName();
            if (rl != null && rl.toString().startsWith(Tags.MOD_ID + ":")) {
                Item item = Item.getItemFromBlock(block);
                if (item == null || item == net.minecraft.init.Items.AIR) {
                    continue;  // 无物品的方块（如双台阶）不注册物品模型
                }
                ModelResourceLocation mrl = new ModelResourceLocation(rl, "inventory");
                ModelLoader.setCustomModelResourceLocation(item, 0, mrl);
                // 背包、手持和头盔槽共用表情编号，默认表情使用方块注册名。
                if (block instanceof BlockFufu) {
                    for (int expression = 1; expression < BlockFufu.EXPRESSION_COUNT; expression++) {
                        ResourceLocation model = new ResourceLocation(rl.getNamespace(), rl.getPath() + "_" + expression);
                        ModelLoader.setCustomModelResourceLocation(item, expression, new ModelResourceLocation(model, "inventory"));
                    }
                }
            }
        }
        // Register item models for all standalone items
        for (Item item : ForgeRegistries.ITEMS.getValuesCollection()) {
            ResourceLocation rl = item.getRegistryName();
            if (rl != null && rl.toString().startsWith(Tags.MOD_ID + ":")) {
                ModelResourceLocation mrl = new ModelResourceLocation(rl, "inventory");
                ModelLoader.setCustomModelResourceLocation(item, 0, mrl);
            }
        }
    }

    public void init(FMLInitializationEvent event) {
        // Bind the animated crystal-core renderer for the ender broadcaster.
        ClientRegistry.bindTileEntitySpecialRenderer(TileEnderBroadcaster.class, broadcasterRenderer);
        // Bind the antenna + link-status renderer for the ender emitter.
        ClientRegistry.bindTileEntitySpecialRenderer(TileEnderEmitter.class, new EnderEmitterTESR());
        // 末影接口：范围显示线框
        ClientRegistry.bindTileEntitySpecialRenderer(ydream_additional.tile.ender.TileEnderInterface.class,
            new ydream_additional.client.render.EnderInterfaceTESR());
        // 谐振ME驱动器：舱位填充百分比 LED
        ClientRegistry.bindTileEntitySpecialRenderer(ydream_additional.tile.storage.TileResonatingDrive.class,
            new ydream_additional.client.render.ResonatingDriveLedTESR());
    }

    private static void registerPartModels() {
        Class<?>[] partClasses = {
            ydream_additional.me.part.EnderInterfacePart.class,
            ydream_additional.me.part.ExtendedEnderInterfacePart.class,
            ydream_additional.me.part.IntegratedInterfacePart.class,
            ydream_additional.me.part.ExtendedIntegratedInterfacePart.class,
            ydream_additional.me.part.MeteoritePatternProviderPart.class,
            ydream_additional.me.part.MirrorPatternProviderPart.class,
            ydream_additional.me.part.SimplePatternProviderPart.class,
            ydream_additional.me.part.MERedstoneClockPart.class,
            ydream_additional.me.part.ResonatingPatternProviderPart.class,
            ydream_additional.me.part.ExtendedResonatingPatternProviderPart.class,
            ydream_additional.me.part.ResonantTemplateCodingTerminalPart.class,
        };
        for (Class<?> partClass : partClasses) {
            ae2.api.parts.PartModels.registerModels(
                ae2.items.parts.PartModelsHelper.createModels(partClass));
        }
    }

    public void postInit(FMLPostInitializationEvent event) {
    }
}
