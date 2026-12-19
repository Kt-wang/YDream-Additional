package ydream_additional.tile.ender;

import ydream_additional.api.ids.YDreamConstants;

import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = YDreamConstants.MODID)
public final class EnderEmitterLinkEvents {

    private EnderEmitterLinkEvents() {}

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getWorld().isRemote) return;
        // 同一刻拆掉又重放时，发信器还没来得及清理旧坐标。部件变动和重复扫描仍保留原归属。
        var snapshot = event.getBlockSnapshot();
        boolean newBlock = snapshot.getReplacedBlock().getBlock() != snapshot.getCurrentBlock().getBlock();
        TileEnderEmitter.addPosToRecentEmitter(event.getWorld(), event.getPos(), newBlock);
    }
}
