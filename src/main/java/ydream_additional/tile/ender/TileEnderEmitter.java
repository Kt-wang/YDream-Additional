/*
 * 自动连接附近的 ME 网络节点，也可作为接收端加入频段。
 */
package ydream_additional.tile.ender;

import ae2.api.networking.*;
import ae2.api.networking.pathing.ControllerState;
import ae2.api.parts.IPart;
import ae2.api.util.IConfigManager;
import ae2.api.util.IConfigurableObject;
import ae2.me.GridNode;
import ae2.me.pathfinding.IPathItem;
import ae2.parts.CableBusContainer;
import ae2.tile.networking.TileCableBus;
import ae2.tile.networking.TileController;
import ydream_additional.api.CustomChannelProviderHost;
import ydream_additional.api.linker.broadcast.*;
import ydream_additional.api.render.ICustomRenderBounding;
import ydream_additional.api.util.GlobalChunkPos;
import ydream_additional.api.util.GlobalPos;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.tile.base.AENetworkedTileBase;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.common.FMLCommonHandler;

import javax.annotation.Nullable;
import java.util.*;

public class TileEnderEmitter extends AENetworkedTileBase
        implements IConfigurableObject, ICustomRenderBounding,
                   CustomChannelProviderHost, BroadcastReceiverHost {

    /** 自动搜索半径由 enderEmitterAutoAreaFactor 控制。 */
    public static int autoAreaFactor() {
        return Math.max(1, ydream_additional.YDreamConfig.enderEmitterAutoAreaFactor);
    }

    /**
     * 以全局区块坐标为索引的发信器位置表，每个区块 key 对应周围 3x3 区块范围内所有发信器
     */
    public static final Map<GlobalChunkPos, Set<BlockPos>> EMITTER_CHUNK_POSITIONS = new HashMap<>();

    private static MinecraftServer boundServer = null;

    public static int maxLinkDistance() { return 16 * autoAreaFactor(); }

    private boolean autoMode = false; // 默认关闭自动连接，需玩家在 GUI 中手动开启或用末影连接器手动链接
    private boolean allowAutoLinkCableLike = false;
    private boolean showLinkStatus = false;
    private int linkDistance = 8;
    private final Set<BlockPos> pendingLinkPositions = new HashSet<>();
    private final Set<BlockPos> linkedPositions = new HashSet<>();
    private final Map<BlockPos, List<IGridConnection>> linkedConnections = new HashMap<>();
    private int recentAddedPosCountdown = 2;
    // AE2S 在服务端刻末才开始寻路，getUsedChannels 在寻路完成前仍是上一轮的值。
    private boolean awaitingChannels;
    private boolean pendingReady;
    private List<IGridConnection> lastConnections;
    /** 标记节点将被(重新)创建；onGridReady 据此区分「区块重载重建节点」与「机器加入触发的 grid re-boot」。 */
    private boolean nodeRecreated = false;

    // 客户端显示字段
    private boolean active = false;
    private String bandId = "";
    private int bandUsedChannelsForClient = 0;
    private int bandTotalChannelsForClient = 0;
    private int usedChannelsForClient = 0;
    private boolean controllerlessBandForClient;
    private int maxLinkDistanceForClient = maxLinkDistance();
    private int customMaxChannels = 0;
    private boolean enabledCustomChannel = false;

    public TileEnderEmitter() { super(); }

    @Override protected ItemStack getMachineRepresentation() { return new ItemStack(YDreamBlocks.ENDER_EMITTER); }

    // 主节点使用 DENSE_CAPACITY，才能把频段分配的 customMaxChannels 个频道传给下游设备。
    @Override protected GridFlags[] getMainNodeFlags() { return new GridFlags[]{GridFlags.DENSE_CAPACITY}; }

    // ---- 状态 getters ----
    public boolean isActive() { return active; }
    public boolean isAutoMode() { return autoMode; }
    public int getLinkDistance() { return linkDistance; }
    public boolean allowAutoLinkCableLike() { return allowAutoLinkCableLike; }
    public boolean isShowLinkStatus() { return showLinkStatus; }
    public boolean isConnectedToBand() { return bandId != null && !bandId.isEmpty(); }
    @Override public String getBandName() { return bandId == null ? "" : bandId; }
    public int getBandUsedChannelsForClient() { return bandUsedChannelsForClient; }
    public int getBandTotalChannelsForClient() { return bandTotalChannelsForClient; }
    public int getMaxLinkDistanceForClient() { return maxLinkDistanceForClient; }

    // 主屏只读取已同步的位置数，避免每帧复制两个坐标集合。
    public int getPendingLinkCount() { return pendingLinkPositions.size(); }
    public int getLinkedCount() { return linkedPositions.size(); }

    public List<BlockPos> getPendingRenderPositionsSnapshot() { return new ArrayList<>(pendingLinkPositions); }
    public List<BlockPos> getLinkedRenderPositionsSnapshot() { return new ArrayList<>(linkedPositions); }

    public int getUsedChannelsForClient() { return usedChannelsForClient; }
    public boolean isControllerlessBandForClient() { return controllerlessBandForClient; }

    public int getMaxLinkChannels() { IGridNode n = getMainNode().getNode(); return n == null ? 0 : n.getMaxChannels(); }
    public int getUsedLinkChannels() { IGridNode n = getMainNode().getNode(); return n == null ? 0 : n.getUsedChannels(); }

    // ---- ICustomRenderBounding ----
    @Override public boolean enableCustomRenderBounding() { return showLinkStatus; }
    @Override public int getRange() { return maxLinkDistanceForClient * 2; }
    @Override public AxisAlignedBB getCustomBoundingBox(BlockPos cp) {
        if (enableCustomRenderBounding()) return ICustomRenderBounding.super.getCustomBoundingBox(cp);
        else return new AxisAlignedBB(cp).grow(0, 1, 0);
    }

    // ---- 渲染包围盒与 TESR 裁剪距离 ----
    @Override public AxisAlignedBB getRenderBoundingBox() {
        return getCustomBoundingBox(getPos());
    }

    @Override public double getMaxRenderDistanceSquared() {
        return 96.0 * 96.0;
    }

    // ---- 配置开关直接读写本地字段 ----
    @Override public IConfigManager getConfigManager() { return null; }

    // ---- CustomChannelProviderHost ----
    @Override public int getMaxChannels() { return Math.max(0, customMaxChannels); }
    @Override public void setMaxChannels(int v) { customMaxChannels = Math.max(0, v); }
    @Override public boolean isEnabledCustomChannel() { return enabledCustomChannel; }
    @Override public void setEnabledCustomChannel(boolean v) { enabledCustomChannel = v; }

    // ---- BroadcastReceiverHost ----
    @Override public int getExpectedChannels() {
        // 返回已用频道数，有 pending 时额外 +1 用于建连。
        int usedChannels = Math.max(0, getUsedLinkChannels());
        if (usedChannels == Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        // 配额被更早声明的接收端挤占后，边仍在，但部分设备不再有频道。
        // 将这类设备也视为等待建连，每轮最多多申请一个，不按位置数直接预占。
        boolean waiting = hasReadyTarget() || hasUnservedLink();
        int demand = waiting ? usedChannels + 1 : usedChannels;
        return awaitingChannels ? Math.max(demand, customMaxChannels) : demand;
    }

    @Override public boolean requiresIdleConnection() {
        // 保留已链接分支的控制器路由。配额为零时下游仍须等待，不能退回自组网的频道。
        return !linkedConnections.isEmpty();
    }

    private static boolean isRelay(IGridNode node) {
        return node.getOwner() instanceof TileEnderEmitter emitter && !emitter.isConnectedToBand();
    }

    private boolean hasUnservedLink() {
        IGridNode self = getMainNode().getNode();
        if (self == null || linkedConnections.isEmpty()) return false;
        // 只沿已结算的控制器路由向下检查，不能把同网其他分支缺少的频道算到本机头上。
        // 断开频段后本地网络可能还在离线等待额度，此时只能检查直连目标。
        boolean routed = self.hasGridBooted()
                && self.grid().getPathingService().getControllerState() == ControllerState.CONTROLLER_ONLINE;
        // 拓扑变化时可能仍读到上一轮的路由，避免环形链接重复入队。
        Set<IGridNode> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        visited.add(self);
        Deque<IGridNode> children = new ArrayDeque<>();
        for (var connections : linkedConnections.values()) {
            for (var connection : connections) {
                IGridNode target = connection.getOtherSide(self);
                if ((!routed || isChild(self, connection, target)) && visited.add(target)) children.add(target);
            }
        }
        while (!children.isEmpty()) {
            IGridNode target = children.removeFirst();
            if (target.hasFlag(GridFlags.REQUIRE_CHANNEL) && !target.meetsChannelRequirements()) return true;
            if (!routed || target.getUsedChannels() >= target.getMaxChannels()) continue;
            // 中继发信器到机器或下一跳也是虚拟连接。只沿 AE2 选中的下游路由查找，
            // 不累加各跳的已用量，同一个频道会同时经过上游和下游发信器。
            boolean relay = isRelay(target);
            for (IGridConnection edge : target.getConnections()) {
                if (!edge.isInWorld() && !relay) continue;
                IGridNode child = edge.getOtherSide(target);
                if (isChild(target, edge, child) && visited.add(child)) children.addLast(child);
            }
        }
        return false;
    }

    private static boolean isChild(IGridNode parent, IGridConnection edge, IGridNode child) {
        return edge instanceof IPathItem route && route.getControllerRoute() == parent
                && child instanceof GridNode node && !node.getConnections().isEmpty() && node.getControllerRoute() == edge;
    }

    private static int clampChannelCount(long c) { return c <= 0 ? 0 : c >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) c; }

    // ---- 连接 / 断开频段 ----
    public void connectToBand(String id) {
        if (world == null || world.isRemote) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;
        BroadcastFrequencyBand newBand = FrequencyBandManager.getBand(id);
        if (newBand == null) return;
        GlobalPos gp = new GlobalPos(world.provider.getDimension(), pos);
        if (!bandId.isEmpty()) {
            BroadcastFrequencyBand oldBand = FrequencyBandManager.getBand(bandId);
            if (oldBand != null) {
                oldBand.onReceiverOffline(server, gp);
                if (oldBand != newBand) oldBand.undeclareReceiver(gp);
            }
        }
        bandId = newBand.getName();
        awaitingChannels = false;
        IGridNode node = getMainNode().getNode();
        if (node != null) suspendIncomingRelays(node);
        updateExposedSides();
        newBand.declareReceiver(gp);
        setEnabledCustomChannel(true);
        setMaxChannels(0);
        if (node != null) newBand.onReceiverOnline(server, gp, node, this);
        markDirty();
        markForClientUpdate();
    }

    private void suspendIncomingRelays(IGridNode node) {
        // 关闭物理面不会拆掉 A → B 的无线边。只暂停由上游创建的边，保留 B → C 和机器。
        for (IGridConnection edge : node.getConnections()) {
            if (edge.isInWorld()) continue;
            IGridNode other = edge.getOtherSide(node);
            if (!(other.getOwner() instanceof TileEnderEmitter upstream)) continue;
            var links = upstream.linkedConnections.get(pos);
            if (links != null && links.contains(edge)) {
                edge.destroy();
                // 复用卸载重连流程，配对仍写入上游的 pending_positions，连接器也可正常取消。
                upstream.pruneDetachedLinks(other);
            }
        }
    }

    @Override public void cleanConnectionPermanent() {
        leaveBand(true);
    }

    private void leaveBand(boolean restoreLocal) {
        if (world == null || world.isRemote) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;
        if (!bandId.isEmpty()) {
            BroadcastFrequencyBand band = FrequencyBandManager.getBand(bandId);
            if (band != null) {
                GlobalPos gp = new GlobalPos(world.provider.getDimension(), pos);
                band.onReceiverOffline(server, gp);
                band.undeclareReceiver(gp);
            }
        }
        bandId = "";
        awaitingChannels = false;
        setEnabledCustomChannel(false);
        setMaxChannels(0);
        // 方块正在销毁时不能重新暴露物理面，否则邻居会连到即将消失的节点。
        if (!restoreLocal) return;
        if (world.getBlockState(pos).getBlock() == YDreamBlocks.ENDER_EMITTER) {
            releaseAdjacentWirelessLinks();
            updateExposedSides();
        }
        markDirty();
        markForClientUpdate();
    }

    /**
     * 绑定频段后关闭物理连接面，避免相邻的无电线缆抢占频道和供电路径。
     * 退出频段后重新开放所有面，让 AE2 自动查找相邻节点。
     */
    private void updateExposedSides() {
        if (getMainNode() == null) return;
        getMainNode().setExposedOnSides(isConnectedToBand()
                ? EnumSet.noneOf(EnumFacing.class)
                : EnumSet.allOf(EnumFacing.class));
    }

    /** 恢复物理面会让 AE2S 立即寻找邻居。同一对节点不能同时存在无线边和物理边。 */
    private void releaseAdjacentWirelessLinks() {
        IGridNode self = getMainNode().getNode();
        if (self == null || linkedConnections.isEmpty()) return;
        for (EnumFacing side : EnumFacing.VALUES) {
            BlockPos neighbor = pos.offset(side);
            var links = linkedConnections.get(neighbor);
            if (links == null || !world.isBlockLoaded(neighbor)) continue;
            IGridNode exposed = GridHelper.getExposedNode(world, neighbor, side.getOpposite());
            if (exposed == null) continue;
            // 线缆总线上可有多个节点，只释放即将由物理连接接管的那一个。
            links.removeIf(connection -> {
                if (connection.getOtherSide(self) != exposed) return false;
                connection.destroy();
                return true;
            });
            if (links.isEmpty()) {
                linkedConnections.remove(neighbor);
                linkedPositions.remove(neighbor);
            }
        }
    }

    // ---- 距离 / 模式调整（由 action packet 服务端调用）----
    public void setLinkDistance(int d) {
        int n = Math.max(0, Math.min(d, maxLinkDistance()));
        if (n != linkDistance) { linkDistance = n; markDirty(); markForClientUpdate(); }
    }

    public void toggleAutoMode() { autoMode = !autoMode; markDirty(); markForClientUpdate(); }
    public void toggleShowRange() { showLinkStatus = !showLinkStatus; markDirty(); markForClientUpdate(); }
    public void toggleAutoLinkCableLike() { allowAutoLinkCableLike = !allowAutoLinkCableLike; markDirty(); markForClientUpdate(); }

    // ---- Tick ----
    @Override public void update() {
        if (world == null || world.isRemote) return;
        IGridNode selfNode = getMainNode().getNode();
        if (selfNode == null) return;
        pruneDetachedLinks(selfNode);
        pruneMissingPendingTargets();
        if (isRecentAddedPos()) return;
        refreshClientDisplayState();
        if (active != selfNode.isActive()) {
            active = selfNode.isActive();
            markForClientUpdate();
        }
        // 下游退出独立频段或重新加载区块时，两端之间还没有边，不会收到 AE2 的频道回调。
        // 即使上游已退还全部配额并离线，也要能重新申请建连频道。
        boolean ready = hasReadyTarget();
        if (pendingReady != ready) {
            pendingReady = ready;
            markBandRuntimeDirty();
        }
        if (!ready || !active || awaitingChannels) return;
        // 全部满载时，新放的机器已在最近的发信器排队。手动指定的目标也应保留到有空位。
        if (selfNode.getUsedChannels() >= getMaxLinkChannels()) return;
        if (!isConnectedToBand()) {
            var pathing = selfNode.grid().getPathingService();
            if (pathing.getControllerState() == ControllerState.NO_CONTROLLER
                    && pathing.getUsedChannels() >= pathing.channelMode().getAdHocNetworkChannels()) return;
        }

        int pendingSize = pendingLinkPositions.size();
        Iterator<BlockPos> it = pendingLinkPositions.iterator();
        while (it.hasNext()) {
            BlockPos tp = it.next();
            if (!canResumeLink(tp)) continue;

            List<IGridConnection> old = linkedConnections.remove(tp);
            if (old != null) for (IGridConnection c : old) { if (c != null) c.destroy(); }

            List<IGridNode> targetNodes = getConnectableNodes(world, tp);
            if (targetNodes.isEmpty()) { it.remove(); continue; }

            List<IGridConnection> newConns = new ArrayList<>();
            for (IGridNode tn : targetNodes) {
                if (!(tn instanceof GridNode) || !(selfNode instanceof GridNode)) continue;
                IGrid tg;
                IGrid sg;
                try {
                    tg = ((GridNode) tn).grid();
                    sg = ((GridNode) selfNode).grid();
                } catch (IllegalStateException destroyed) {
                    continue;
                }
                if (tg != null && sg != null && tg.getPathingService().getControllerState() != ControllerState.NO_CONTROLLER) {
                    if (tg != sg) continue; // 不连接导致冲突的网络
                    else if (tn.meetsChannelRequirements()) continue; // 同一网络内对方已有频道则不连
                }
                try { newConns.add(GridHelper.createConnection(selfNode, tn)); } catch (IllegalStateException ignored) {}
            }

            if (newConns.isEmpty()) { it.remove(); continue; }

            linkedConnections.put(tp, newConns);
            it.remove();
            linkedPositions.add(tp);
            // 一个临时额度只能用于一次建连。等待实际用量结算，不能拿旧用量继续建连或提前退还额度。
            awaitingChannels = isConnectedToBand();
            break;
        }

        if (pendingSize != pendingLinkPositions.size()) {
            // 无效目标不会触发 CHANNEL 回调，也要归还为建连临时申请的频道。
            markBandRuntimeDirty();
            markDirty();
            markForClientUpdate();
        }
    }

    private boolean hasReadyTarget() {
        for (BlockPos target : pendingLinkPositions) {
            if (canResumeLink(target)) return true;
        }
        return false;
    }

    private static boolean isLinkTarget(TileEntity target) {
        return target instanceof IInWorldGridNodeHost && !(target instanceof TileController);
    }

    private boolean canResumeLink(BlockPos target) {
        if (!world.isBlockLoaded(target)) return false;
        TileEntity tile = world.getTileEntity(target);
        // 暂停的中继不占建连配额，读档后也不能因目标已经有频道而丢弃配对。
        return isLinkTarget(tile) && (!(tile instanceof TileEnderEmitter relay) || !relay.isConnectedToBand());
    }

    private void pruneMissingPendingTargets() {
        if (pendingLinkPositions.isEmpty()) return;
        // 多目标满载时错开检查，每秒清一次列表。实际选点时会立即核对新放置的方块和可用频道。
        if (pendingLinkPositions.size() > 1 && (world.getTotalWorldTime() + pos.hashCode()) % 20 != 0) return;
        // 待链接目标没有虚拟边，满载或断电时也要清掉已拆的机器。区块卸载和中继暂停都保留。
        if (pendingLinkPositions.removeIf(target ->
                world.isBlockLoaded(target) && !isLinkTarget(world.getTileEntity(target)))) {
            markBandRuntimeDirty();
            markDirty();
            markForClientUpdate();
        }
    }

    // BreakEvent 之后仍可能被保护模组取消。以实际虚拟边消失为准，避免机器没拆却丢了链接。
    private void pruneDetachedLinks(IGridNode node) {
        List<IGridConnection> current = node.getConnections();
        // fork 在拓扑变化时才替换连接快照，不需要逐刻轮询所有目标方块。
        if (current == lastConnections) return;
        lastConnections = current;
        if (linkedConnections.isEmpty()) return;
        Set<IGridConnection> live = new HashSet<>(current);
        boolean changed = false;
        var it = linkedConnections.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            entry.getValue().removeIf(c -> !live.contains(c));
            if (!entry.getValue().isEmpty()) continue;
            BlockPos target = entry.getKey();
            it.remove();
            linkedPositions.remove(target);
            // 卸载不是拆除，保留位置，等目标再次加载后重连。
            if (!world.isBlockLoaded(target) || isLinkTarget(world.getTileEntity(target))) {
                pendingLinkPositions.add(target);
            }
            changed = true;
        }
        if (changed) {
            markBandRuntimeDirty();
            markDirty();
            markForClientUpdate();
        }
    }

    private boolean isRecentAddedPos() {
        if (recentAddedPosCountdown > 0) { recentAddedPosCountdown--; return true; }
        return false;
    }

    private void addPosToPending(BlockPos pos) {
        pendingLinkPositions.add(pos);
        recentAddedPosCountdown = 2;
        markBandRuntimeDirty();
    }

    private void addListPosToPending(Collection<BlockPos> posList) {
        pendingLinkPositions.addAll(posList);
        recentAddedPosCountdown = 2;
        markBandRuntimeDirty();
    }

    /** 通知频段本发信器需求已变化，触发下一 tick 重新分配额度。 */
    private void markBandRuntimeDirty() {
        if (world == null || world.isRemote || bandId.isEmpty()) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) FrequencyBandManager.markRuntimeDirty(server, bandId);
    }

    private void refreshClientDisplayState() {
        BroadcastFrequencyBand band = bandId.isEmpty() ? null : FrequencyBandManager.getBand(bandId);
        boolean adHoc = band != null && band.isControllerless();
        int nu = band == null ? 0 : clampChannelCount(band.getUsedChannels());
        int nt = band == null ? 0 : clampChannelCount(band.getUsableChannels());
        // 发送端离线后，AE2S 会把孤立分支的自组网用量写回每个节点，不能显示成频段用量。
        int nuu = isConnectedToBand() && nt == 0 ? 0 : getUsedLinkChannels();
        if (controllerlessBandForClient != adHoc || bandUsedChannelsForClient != nu
                || bandTotalChannelsForClient != nt || usedChannelsForClient != nuu) {
            controllerlessBandForClient = adHoc;
            bandUsedChannelsForClient = nu;
            bandTotalChannelsForClient = nt;
            usedChannelsForClient = nuu;
            markForClientUpdate();
        }
    }

    private void markForClientUpdate() {
        World w = getWorld();
        BlockPos p = getPos();
        if (w != null && !w.isRemote && w.isBlockLoaded(p)) {
            IBlockState s = w.getBlockState(p);
            w.notifyBlockUpdate(p, s, s, 3);
        }
    }

    // ---- 获取可被无线连接的目标节点 ----
    public static List<IGridNode> getConnectableNodes(World level, BlockPos pos) {
        List<IGridNode> nodes = new ArrayList<>();
        TileEntity te = level.getTileEntity(pos);
        if (!(te instanceof IInWorldGridNodeHost)) return nodes;
        IInWorldGridNodeHost nodeHost = (IInWorldGridNodeHost) te;

        // 无线连接拒绝控制器
        if (nodeHost instanceof TileController) return nodes;
        else if (nodeHost instanceof TileCableBus) {
            CableBusContainer cableBus = ((TileCableBus) nodeHost).getCableBus();
            IPart center = cableBus.getPart(null);
            if (center != null) {
                IGridNode n = center.getGridNode(); if (n != null) nodes.add(n);
            } else {
                for (EnumFacing d : EnumFacing.VALUES) {
                    IPart part = cableBus.getPart(d);
                    if (part != null) { IGridNode n = part.getGridNode(); if (n != null) nodes.add(n); }
                }
            }
        } else {
            for (EnumFacing d : EnumFacing.VALUES) {
                IGridNode node = nodeHost.getGridNode(d);
                if (node != null) { nodes.add(node); break; }
            }
        }
        return nodes;
    }

    // ---- 自动链接 helpers（服务端）----
    public static boolean addPosToEmitter(TileEnderEmitter emitter, BlockPos pos, boolean byManual, boolean forceAuto) {
        if (emitter.getPos().equals(pos) || emitter.world == null || !emitter.world.isBlockLoaded(pos)) return false;
        TileEntity targetTe = emitter.world.getTileEntity(pos);
        if (!isLinkTarget(targetTe)) return false;
        // 重复扫描不能拆掉有效连接再重建，否则重寻路期间的频道数会暂时下降。
        if (emitter.linkedPositions.contains(pos) || emitter.pendingLinkPositions.contains(pos)) return true;
        if (targetTe instanceof TileEnderEmitter relay && relay.isConnectedToBand()) return false;

        // 手动链接使用 maxLinkDistance()（16 × autoAreaFactor，默认 32），
        // 不受 GUI 设定的 linkDistance 限制（linkDistance 仅约束自动链接）。
        if (byManual) {
            if (!closerThanChebyshev(emitter.getPos(), pos, maxLinkDistance())) return false;
        } else {
            // 缺频道的机器仍归原发信器管理。只有连接器显式换绑才允许转给另一台。
            if (!emitter.canAutoLink(targetTe, forceAuto) || emitter.claimedByOtherEmitter(pos)) return false;
        }
        emitter.addPosToPending(pos);
        emitter.markForClientUpdate();
        emitter.markDirty();
        return true;
    }

    private boolean canAutoLink(TileEntity target, boolean force) {
        if ((!force && !autoMode) || (target instanceof TileCableBus && !allowAutoLinkCableLike)
                || !closerThanChebyshev(pos, target.getPos(), Math.min(linkDistance, maxLinkDistance()))) return false;
        IGridNode node = getMainNode().getNode();
        // 空闲频段发信器可能已交还全部配额，仍允许收集新目标。
        return node != null && (node.isActive() || isConnectedToBand());
    }

    /** 仅在放置时选点，不在试探候选时改动频段分配或机器归属。 */
    private boolean hasRoomForNewLink() {
        IGridNode node = getMainNode().getNode();
        long waiting = 0;
        Set<IGridNode> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        // 本地中继还受上游线缆或发信器限制。沿 AE2 已选路由检查，拓扑切换时防止回环。
        while (node instanceof GridNode current && visited.add(current)) {
            if (current.getOwner() instanceof TileController) return true;
            if (current.getOwner() instanceof TileEnderEmitter emitter) {
                // 同一刻连续放置时，前面的机器还没有计入已用量。已暂停的中继不占位。
                if (emitter.awaitingChannels) waiting++;
                for (BlockPos target : emitter.pendingLinkPositions) {
                    if (emitter.canResumeLink(target)) waiting++;
                }
                if (emitter.isConnectedToBand()) {
                    var band = FrequencyBandManager.getBand(emitter.bandId);
                    if (band == null || band.getUsableChannels() <= 0) return false;
                    // 配额按需增长，2/2 仍能向有余量的频段申请第三个频道。
                    long spare = emitter.enabledCustomChannel
                            ? Math.max(0, emitter.getMaxChannels() - current.getUsedChannels()) : 0;
                    return spare + band.getUsableChannels() - band.getUsedChannels() > waiting;
                }
            }
            if (current.getUsedChannels() + waiting >= current.getMaxChannels()) return false;
            var pathing = current.grid().getPathingService();
            if (pathing.getControllerState() == ControllerState.NO_CONTROLLER) {
                return pathing.getUsedChannels() + waiting < pathing.channelMode().getAdHocNetworkChannels();
            }
            if (current.getConnections().isEmpty()
                    || !(current.getControllerRoute().getControllerRoute() instanceof IGridNode parent)) return false;
            node = parent;
        }
        return false;
    }

    private boolean claimedByOtherEmitter(BlockPos target) {
        var chunk = new GlobalChunkPos(world.provider.getDimension(), target);
        var candidates = EMITTER_CHUNK_POSITIONS.get(chunk);
        if (candidates == null) return false;
        for (BlockPos source : candidates) {
            if (pos.equals(source) || !world.isBlockLoaded(source)) continue;
            if (world.getTileEntity(source) instanceof TileEnderEmitter other
                    && (other.linkedPositions.contains(target) || other.pendingLinkPositions.contains(target))) {
                return true;
            }
        }
        return false;
    }

    public static void removePosFromEmitter(TileEnderEmitter emitter, BlockPos targetPos) {
        emitter.pendingLinkPositions.remove(targetPos);
        emitter.linkedPositions.remove(targetPos);
        List<IGridConnection> conns = emitter.linkedConnections.remove(targetPos);
        if (conns != null && !conns.isEmpty()) {
            for (IGridConnection c : conns) { if (c != null) c.destroy(); }
        }
        emitter.markDirty();
        emitter.markForClientUpdate();
        emitter.markBandRuntimeDirty();
    }

    /**
     * 自动将当前位置添加到最近一个可用发信器（通过全局索引快速定位）
     */
    public static void addPosToRecentEmitter(World world, BlockPos targetPos) {
        addPosToRecentEmitter(world, targetPos, false);
    }

    static void addPosToRecentEmitter(World world, BlockPos targetPos, boolean newBlock) {
        TileEntity te = world.getTileEntity(targetPos);
        if (!isLinkTarget(te)) return;

        GlobalChunkPos targetChunk = new GlobalChunkPos(world.provider.getDimension(), targetPos);
        Set<BlockPos> positions = EMITTER_CHUNK_POSITIONS.get(targetChunk);
        if (positions == null || positions.isEmpty()) return;

        List<TileEnderEmitter> available = new ArrayList<>(positions.size());
        for (BlockPos p : positions) {
            if (p.equals(targetPos) || !world.isBlockLoaded(p)
                    || !(world.getTileEntity(p) instanceof TileEnderEmitter emitter)) continue;
            if (emitter.linkedPositions.contains(targetPos) || emitter.pendingLinkPositions.contains(targetPos)) {
                if (!newBlock) return;
                removePosFromEmitter(emitter, targetPos);
            }
            if (emitter.canAutoLink(te, false)) available.add(emitter);
        }
        if (available.isEmpty()) return;

        // 只有重叠区才需要查询路由和频段。都满载时留在最近的一台排队。
        if (available.size() > 1) {
            available.sort(Comparator.comparingDouble((TileEnderEmitter e) -> e.pos.distanceSq(targetPos))
                    .thenComparing(TileEnderEmitter::getPos));
            for (var emitter : available) {
                if (emitter.hasRoomForNewLink()) {
                    addPosToEmitter(emitter, targetPos, false, false);
                    return;
                }
            }
        }
        addPosToEmitter(available.getFirst(), targetPos, false, false);
    }

    public static void removePosFromRecentEmitter(World world, BlockPos targetPos) {
        TileEntity te = world.getTileEntity(targetPos);
        if (!(te instanceof IInWorldGridNodeHost)) return;

        GlobalChunkPos targetChunk = new GlobalChunkPos(world.provider.getDimension(), targetPos);
        Set<BlockPos> positions = EMITTER_CHUNK_POSITIONS.get(targetChunk);
        if (positions == null || positions.isEmpty()) return;
        for (BlockPos p : positions) {
            if (world.getTileEntity(p) instanceof TileEnderEmitter emitter) {
                removePosFromEmitter(emitter, targetPos);
            }
        }
    }

    /**
     * 主动将附近已加载区块的所有 BE 加入发信器（scan all）
     */
    public static void addAllRecentBEtoEmitter(TileEnderEmitter emitter) {
        World level = emitter.world;
        if (level == null) return;
        int centerX = emitter.pos.getX() >> 4, centerZ = emitter.pos.getZ() >> 4;
        for (int ox = -autoAreaFactor(); ox <= autoAreaFactor(); ox++) {
            for (int oz = -autoAreaFactor(); oz <= autoAreaFactor(); oz++) {
                Chunk chunk = level.getChunkProvider().getLoadedChunk(centerX + ox, centerZ + oz);
                if (chunk == null) continue;
                for (TileEntity be : chunk.getTileEntityMap().values()) {
                    if (be != null) addPosToEmitter(emitter, be.getPos(), false, true);
                }
            }
        }
    }

    /**
     * 手动显式清除所有连接（destroy all）
     */
    public static void removeAllLinkedFromEmitter(TileEnderEmitter emitter) {
        for (List<IGridConnection> conns : emitter.linkedConnections.values()) {
            for (IGridConnection c : conns) { if (c != null) c.destroy(); }
        }
        emitter.linkedConnections.clear();
        emitter.linkedPositions.clear();
        emitter.pendingLinkPositions.clear();
        emitter.markBandRuntimeDirty();
        emitter.markDirty();
        emitter.markForClientUpdate();
    }

    private static boolean closerThanChebyshev(BlockPos a, BlockPos b, int maxDistance) {
        int dx = Math.abs(a.getX() - b.getX());
        if (dx > maxDistance) return false;
        int dy = Math.abs(a.getY() - b.getY());
        if (dy > maxDistance) return false;
        int dz = Math.abs(a.getZ() - b.getZ());
        return dz <= maxDistance;
    }

    // ---- 全局索引生命周期 ----
    public static void ensureBound(@Nullable MinecraftServer server) {
        if (server == null) { EMITTER_CHUNK_POSITIONS.clear(); boundServer = null; return; }
        if (boundServer != server) { EMITTER_CHUNK_POSITIONS.clear(); boundServer = server; }
    }

    private void registerToIndex() {
        if (world == null || world.isRemote) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        ensureBound(server);
        ChunkPos center = new ChunkPos(pos);
        int dim = world.provider.getDimension();
        for (int ox = -autoAreaFactor(); ox <= autoAreaFactor(); ox++) {
            for (int oz = -autoAreaFactor(); oz <= autoAreaFactor(); oz++) {
                EMITTER_CHUNK_POSITIONS
                        .computeIfAbsent(new GlobalChunkPos(dim, center.x + ox, center.z + oz), k -> new HashSet<>())
                        .add(pos);
            }
        }
    }

    private void removeFromIndex(World w, BlockPos p) {
        if (w == null || w.isRemote) return;
        ChunkPos center = new ChunkPos(p);
        int dim = w.provider.getDimension();
        for (int ox = -autoAreaFactor(); ox <= autoAreaFactor(); ox++) {
            for (int oz = -autoAreaFactor(); oz <= autoAreaFactor(); oz++) {
                GlobalChunkPos key = new GlobalChunkPos(dim, center.x + ox, center.z + oz);
                Set<BlockPos> set = EMITTER_CHUNK_POSITIONS.get(key);
                if (set != null) {
                    set.remove(p);
                    if (set.isEmpty()) EMITTER_CHUNK_POSITIONS.remove(key);
                }
            }
        }
    }

    @Override public void onLoad() {
        // 节点将被(重新)创建：区块重载后 onGridReady 需要做 linked→pending 迁移重连。
        nodeRecreated = true;
        // 读档后先应用频段的物理面限制，不能在首次寻路前短暂连入旁边的控制器网络。
        if (isConnectedToBand()) updateExposedSides();
        super.onLoad();
    }

    @Override public void invalidate() {
        World w = world;
        BlockPos p = pos;
        // 有些移除流程会先移除方块实体，之后 breakBlock 就拿不到它了。
        // 正常区块卸载已经在 onChunkUnload 下线并销毁了节点，仍应保留频段声明。
        if (w != null && !w.isRemote && w.isBlockLoaded(p) && isConnectedToBand() && getGridNode(EnumFacing.DOWN) != null) {
            leaveBand(false);
        }
        super.invalidate();
        removeFromIndex(w, p);
    }

    // ---- Grid 生命周期 ----
    @Override protected void onGridReady() {
        // 节点准备好后加入缓存表
        registerToIndex();
        // 节点重建后按当前频段连接状态恢复物理线缆连接策略
        updateExposedSides();

        // 仅在节点真正重建(区块重载)时，把 linked 转入 pending 等待重连。
        // 机器加入导致的 grid re-boot 也会触发 onGridReady，此时绝不能清空 pending。
        if (nodeRecreated) {
            nodeRecreated = false;
            addListPosToPending(linkedPositions);
            linkedPositions.clear();
        }

        if (world == null || world.isRemote || bandId.isEmpty()) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;
        BroadcastFrequencyBand band = FrequencyBandManager.getBand(bandId);
        if (band == null) { setEnabledCustomChannel(false); return; }
        GlobalPos gp = new GlobalPos(world.provider.getDimension(), pos);
        band.declareReceiver(gp);
        setEnabledCustomChannel(true);
        IGridNode node = getMainNode().getNode();
        if (node != null) band.onReceiverOnline(server, gp, node, this);
    }

    @Override public void onChunkUnload() {
        removeFromIndex(world, pos);
        lastConnections = null;
        awaitingChannels = false;
        linkedConnections.clear();
        if (world != null && !world.isRemote && !bandId.isEmpty()) {
            MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
            BroadcastFrequencyBand band = FrequencyBandManager.getBand(bandId);
            if (server != null && band != null) {
                band.onReceiverOffline(server, new GlobalPos(world.provider.getDimension(), pos));
            }
        }
        super.onChunkUnload();
    }

    @Override public void onStateChanged(AENetworkedTileBase owner, IGridNode node, State state) {
        super.onStateChanged(owner, node, state);
        if (state == State.GRID_BOOT && node.hasGridBooted()) awaitingChannels = false;
        if (state == State.CHANNEL || state == State.GRID_BOOT) {
            if (world != null && !world.isRemote && !bandId.isEmpty()) {
                MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
                if (server != null) FrequencyBandManager.markRuntimeDirty(server, bandId);
            }
        }
    }

    // ---- NBT ----
    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        linkDistance = tag.getInteger("link_distance");
        bandId = tag.getString("band_id");
        enabledCustomChannel = tag.getBoolean("enabled_custom_channel");
        customMaxChannels = tag.getInteger("custom_max_channels");
        autoMode = tag.getBoolean("auto_mode");
        allowAutoLinkCableLike = tag.getBoolean("auto_link_cable");
        showLinkStatus = tag.getBoolean("show_range");
        readPositions(tag.getTagList("linked_positions", 10), linkedPositions);
        readPositions(tag.getTagList("pending_positions", 10), pendingLinkPositions);
    }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("link_distance", linkDistance);
        tag.setString("band_id", bandId);
        tag.setBoolean("enabled_custom_channel", enabledCustomChannel);
        tag.setInteger("custom_max_channels", customMaxChannels);
        tag.setBoolean("auto_mode", autoMode);
        tag.setBoolean("auto_link_cable", allowAutoLinkCableLike);
        tag.setBoolean("show_range", showLinkStatus);
        tag.setTag("linked_positions", writePositions(linkedPositions));
        // 区块刚加载时旧链接会先移到等待队列。寻路完成前再次保存，目标也不能丢。
        tag.setTag("pending_positions", writePositions(pendingLinkPositions));
        return tag;
    }

    private static NBTTagList writePositions(Collection<BlockPos> positions) {
        NBTTagList list = new NBTTagList();
        for (BlockPos p : positions) {
            NBTTagCompound pt = new NBTTagCompound();
            pt.setInteger("x", p.getX()); pt.setInteger("y", p.getY()); pt.setInteger("z", p.getZ());
            list.appendTag(pt);
        }
        return list;
    }

    private static void readPositions(NBTTagList list, Set<BlockPos> positions) {
        positions.clear();
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound pt = list.getCompoundTagAt(i);
            positions.add(new BlockPos(pt.getInteger("x"), pt.getInteger("y"), pt.getInteger("z")));
        }
    }

    // ---- 客户端同步 ----
    @Override public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = super.getUpdateTag();
        writeClientState(tag);
        return tag;
    }

    @Override public void handleUpdateTag(NBTTagCompound tag) {
        super.handleUpdateTag(tag);
        applyClientState(tag);
    }

    @Override public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        applyClientState(pkt.getNbtCompound());
        // 重新渲染方块模型，使 getActualState 派生的 active 属性(off_form→on_form)及时切换
        World w = getWorld();
        if (w != null && w.isRemote) w.markBlockRangeForRenderUpdate(getPos(), getPos());
    }

    private void writeClientState(NBTTagCompound tag) {
        tag.setBoolean("c_auto_mode", autoMode);
        tag.setBoolean("c_active", active);
        tag.setBoolean("c_show_range", showLinkStatus);
        tag.setBoolean("c_auto_link_cable", allowAutoLinkCableLike);
        tag.setString("c_band_id", bandId);
        tag.setInteger("c_band_used", bandUsedChannelsForClient);
        tag.setInteger("c_band_total", bandTotalChannelsForClient);
        tag.setBoolean("c_controllerless_band", controllerlessBandForClient);
        tag.setInteger("c_used", usedChannelsForClient);
        tag.setInteger("c_max_distance", maxLinkDistanceForClient);
        tag.setInteger("c_link_distance", linkDistance);

        tag.setTag("c_pending", writePositions(pendingLinkPositions));
        tag.setTag("c_linked", writePositions(linkedPositions));
    }

    private void applyClientState(NBTTagCompound tag) {
        if (tag.hasKey("c_auto_mode")) autoMode = tag.getBoolean("c_auto_mode");
        if (tag.hasKey("c_active")) active = tag.getBoolean("c_active");
        if (tag.hasKey("c_show_range")) showLinkStatus = tag.getBoolean("c_show_range");
        if (tag.hasKey("c_auto_link_cable")) allowAutoLinkCableLike = tag.getBoolean("c_auto_link_cable");
        if (tag.hasKey("c_band_id")) bandId = tag.getString("c_band_id");
        if (tag.hasKey("c_band_used")) bandUsedChannelsForClient = tag.getInteger("c_band_used");
        if (tag.hasKey("c_band_total")) bandTotalChannelsForClient = tag.getInteger("c_band_total");
        controllerlessBandForClient = tag.getBoolean("c_controllerless_band");
        if (tag.hasKey("c_used")) usedChannelsForClient = tag.getInteger("c_used");
        if (tag.hasKey("c_max_distance")) maxLinkDistanceForClient = tag.getInteger("c_max_distance");
        if (tag.hasKey("c_link_distance")) linkDistance = tag.getInteger("c_link_distance");

        if (tag.hasKey("c_pending")) readPositions(tag.getTagList("c_pending", 10), pendingLinkPositions);
        if (tag.hasKey("c_linked")) readPositions(tag.getTagList("c_linked", 10), linkedPositions);
    }

    public ItemStack getMainMenuIcon() { return new ItemStack(YDreamBlocks.ENDER_EMITTER); }
}
