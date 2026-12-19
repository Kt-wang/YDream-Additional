package ydream_additional;

import ydream_additional.client.gui.GuiHandler;
import ydream_additional.me.AEPlugin;
import ydream_additional.network.EnderBroadcasterActionPacket;
import ydream_additional.network.EnderEmitterActionPacket;
import ydream_additional.network.EntropyModeTogglePacket;
import ydream_additional.network.FrequencyBandActionPacket;
import ydream_additional.network.FrequencyBandSyncPacket;
import ydream_additional.network.MirrorLinkerBatchApplyPacket;
import ydream_additional.network.OpenGuiPacket;
import ydream_additional.network.ScrollResonatingPatternSelectPacket;
import ydream_additional.network.SideConfigActionPacket;
import ydream_additional.network.SideConfigSyncPacket;
import ydream_additional.core.AppEngServer;
import ydream_additional.recipe.YDreamRecipeRegistry;
import ydream_additional.registry.RegistryHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID,
     name = Tags.MOD_NAME,
     version = Tags.VERSION,
     dependencies = "required-after:ae2@[1.2.0,);after:crafttweaker")
public final class YDreamAdditional {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);

    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);

    @Mod.Instance(Tags.MOD_ID)
    public static YDreamAdditional INSTANCE;

    @SuppressWarnings("unused")
    @SidedProxy(clientSide = "ydream_additional.core.AppEngClient", serverSide = "ydream_additional.core.AppEngServer")
    private static AppEngServer runtime;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("{} preInit", Tags.MOD_NAME);
        MinecraftForge.EVENT_BUS.register(RegistryHandler.class);
        RegistryHandler.preInit();
        ydream_additional.me.part.YDreamPartModelRegistration.register();
        net.minecraftforge.fml.common.registry.GameRegistry.registerWorldGenerator(new ydream_additional.world.YDreamOreWorldGen(), 0);
        if (event.getSide().isClient()) {
            runtime.preInit(event);
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LOGGER.info("{} init", Tags.MOD_NAME);
        RegistryHandler.init();       // Register ore dicts FIRST — recipes may reference them
        // 升级槽的放入校验也在客户端执行；连接专服的客户端不会收到本地 ServerTickEvent。
        AEPlugin.onCommonSetup();
        YDreamRecipeRegistry.init();
        // Apply CraftTweaker actions queued during preInit (scripts run before our recipes are loaded)
        ydream_additional.integration.crafttweaker.CrTBridge.applyPending();
        runCrTSelfTestIfPresent();
        NetworkRegistry.INSTANCE.registerGuiHandler(INSTANCE, new GuiHandler());
        registerPackets();
        runtime.init(event);
    }

    /**
     * 开发自测入口（CraftTweaker 集成回归）。
     * 自测类放在 src/test/java，不会打进发布 jar，所以只能反射调用；ClassNotFoundException 属正常情况。
     * 实际只在环境变量 YDREAM_ADDITIONAL_CRT_SELFTEST=1 时才真正执行（判断在被调用方里）。
     */
    private static void runCrTSelfTestIfPresent() {
        try {
            Class.forName("ydream_additional.integration.crafttweaker.CrTSelfTest")
                .getMethod("runIfRequested")
                .invoke(null);
        } catch (ClassNotFoundException ignored) {
            // 发布 jar（或未编译 test 源集）：没有自测类
        } catch (Throwable t) {
            LOGGER.warn("[CrT-TEST] self-test entry failed: {}", t.toString());
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        LOGGER.info("{} postInit", Tags.MOD_NAME);
        runtime.postInit(event);
    }

    private void registerPackets() {
        int id = 0;
        NETWORK.registerMessage(MirrorLinkerBatchApplyPacket.Handler.class, MirrorLinkerBatchApplyPacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(ScrollResonatingPatternSelectPacket.Handler.class, ScrollResonatingPatternSelectPacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(EntropyModeTogglePacket.Handler.class, EntropyModeTogglePacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(EnderBroadcasterActionPacket.Handler.class, EnderBroadcasterActionPacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(EnderEmitterActionPacket.Handler.class, EnderEmitterActionPacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(FrequencyBandActionPacket.Handler.class, FrequencyBandActionPacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(FrequencyBandSyncPacket.Handler.class, FrequencyBandSyncPacket.class, id++, Side.CLIENT);
        NETWORK.registerMessage(OpenGuiPacket.Handler.class, OpenGuiPacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(SideConfigActionPacket.Handler.class, SideConfigActionPacket.class, id++, Side.SERVER);
        NETWORK.registerMessage(SideConfigSyncPacket.Handler.class, SideConfigSyncPacket.class, id++, Side.CLIENT);
    }

    public static YDreamAdditional instance() {
        return INSTANCE;
    }
}