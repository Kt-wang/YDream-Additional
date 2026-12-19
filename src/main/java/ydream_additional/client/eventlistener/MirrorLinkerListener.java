package ydream_additional.client.eventlistener;

import ydream_additional.YDreamAdditional;
import ydream_additional.api.ids.YDreamConstants;
import ydream_additional.item.linker.MirrorLinkerItem;
import ydream_additional.network.MirrorLinkerBatchApplyPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = YDreamConstants.MODID, value = Side.CLIENT)
public class MirrorLinkerListener {

    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null || mc.currentScreen != null || mc.objectMouseOver == null) return;
        if (mc.objectMouseOver.typeOfHit != RayTraceResult.Type.BLOCK) return;

        if (!(mc.player.getHeldItemMainhand().getItem() instanceof MirrorLinkerItem)
            && !(mc.player.getHeldItemOffhand().getItem() instanceof MirrorLinkerItem)) return;
        if (mc.player.isSneaking()) return;
        // Let Minecraft use the loader's active keyboard backend. Some mods also
        // fire KeyInputEvent for mouse input, so validate the context first.
        if (!GuiScreen.isCtrlKeyDown()) return;

        BlockPos pos = mc.objectMouseOver.getBlockPos();
        Vec3d hit = mc.objectMouseOver.hitVec;
        boolean mainHand = mc.player.getHeldItemMainhand().getItem() instanceof MirrorLinkerItem;

        YDreamAdditional.NETWORK.sendToServer(new MirrorLinkerBatchApplyPacket(pos, mainHand, hit));
    }
}
