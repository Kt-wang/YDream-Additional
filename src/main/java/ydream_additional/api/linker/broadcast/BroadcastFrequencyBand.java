/*
 * A frequency band: persistent data + runtime online endpoints/connections/allocations.
 * - declaredSenders/declaredReceivers: pure data (survives chunk unload/load)
 * - online*: runtime (reported by endpoints)
 * - recomputeRuntime: triggered by FrequencyBandManager
 */
package ydream_additional.api.linker.broadcast;

import ae2.api.networking.GridHelper;
import ae2.api.networking.IGrid;
import ae2.api.networking.IGridConnection;
import ae2.api.networking.IGridNode;
import ae2.api.networking.pathing.ChannelMode;
import ae2.api.networking.pathing.ControllerState;
import ydream_additional.YDreamAdditional;
import ydream_additional.api.CustomChannelProviderHost;
import ydream_additional.api.util.YDreamGridHelper;
import ydream_additional.api.util.GlobalPos;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import javax.annotation.Nullable;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class BroadcastFrequencyBand {

    /**
     * When AE uses wireless bands, return this for infinite usable channels.
     */
    public static final long INFINITE_USABLE_CHANNELS = 1L << 60;

    // ---- Persistent (pure data) ----
    private String name;
    private String password;
    private UUID owner;
    private boolean isPublic;
    private boolean allowedMemoryCardCopy;
    private final Set<UUID> whiteList = new LinkedHashSet<>();
    private final Set<GlobalPos> declaredSenders = new LinkedHashSet<>();
    private final Set<GlobalPos> declaredReceivers = new LinkedHashSet<>();

    // ---- Runtime (not persisted) ----
    private final transient Object2ObjectOpenHashMap<GlobalPos, IGridNode> onlineSenderNodes = new Object2ObjectOpenHashMap<>();
    private final transient Object2ObjectOpenHashMap<GlobalPos, IGridNode> onlineReceiverNodes = new Object2ObjectOpenHashMap<>();
    private final transient Object2ObjectOpenHashMap<GlobalPos, CustomChannelProviderHost> onlineReceiverHosts = new Object2ObjectOpenHashMap<>();
    private final transient Object2IntOpenHashMap<GlobalPos> receiverAllocated = new Object2IntOpenHashMap<>();
    private final transient Object2ObjectOpenHashMap<GlobalPos, IGridConnection> receiverConnections = new Object2ObjectOpenHashMap<>();

    private transient @Nullable IGrid bindGrid;
    private transient @Nullable IGridNode anchorNode;
    private long usableChannels;
    private long usedChannels;
    private BandError errorState = BandError.FINE;

    public BroadcastFrequencyBand(String name, String password, UUID owner, boolean isPublic, boolean allowedMemoryCardCopy) {
        this.name = name;
        this.password = password;
        this.owner = owner;
        this.isPublic = isPublic;
        this.allowedMemoryCardCopy = allowedMemoryCardCopy;
        receiverAllocated.defaultReturnValue(0);
    }

    // ---- Getters & Setters ----

    public String getName() { return name; }

    public boolean validPassword(String password) {
        if (this.password.isEmpty()) return true;
        return this.password.equals(password);
    }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        if (this.password.equals(password)) return;
        this.password = password;
        FrequencyBandManager.markSavedDataDirty();
    }

    public UUID getOwner() { return owner; }
    public void setOwner(UUID owner) {
        if (this.owner.equals(owner)) return;
        this.owner = owner;
        FrequencyBandManager.markSavedDataDirty();
    }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) {
        if (this.isPublic == isPublic) return;
        this.isPublic = isPublic;
        FrequencyBandManager.markSavedDataDirty();
    }

    public boolean isAllowedMemoryCardCopy() { return allowedMemoryCardCopy; }
    public void setAllowedMemoryCardCopy(boolean allowedMemoryCardCopy) {
        if (this.allowedMemoryCardCopy == allowedMemoryCardCopy) return;
        this.allowedMemoryCardCopy = allowedMemoryCardCopy;
        FrequencyBandManager.markSavedDataDirty();
    }

    public boolean validWhiteList(UUID uuid) {
        return owner.equals(uuid) || whiteList.contains(uuid);
    }

    /** Read-only! */
    public Set<UUID> getWhiteList() { return whiteList; }

    public void addToWhiteList(UUID uuid) {
        if (whiteList.contains(uuid)) return;
        whiteList.add(uuid);
        FrequencyBandManager.markSavedDataDirty();
    }

    public void removeFromWhiteList(UUID uuid) {
        if (!whiteList.contains(uuid)) return;
        whiteList.remove(uuid);
        FrequencyBandManager.markSavedDataDirty();
    }

    public Set<GlobalPos> getDeclaredReceivers() { return declaredReceivers; }
    public Set<GlobalPos> getDeclaredSenders() { return declaredSenders; }
    public long getUsableChannels() { return usableChannels; }
    public boolean isControllerless() {
        return anchorNode != null && anchorNode.getOwner() instanceof BroadcastSenderHost;
    }

    public long getUsedChannels() {
        // AE2S 的 AdHocChannelUpdater 给所有节点写入同一份全网用量，不能逐接收端相加。
        if (isControllerless() && usableChannels > 0) return bindGrid.getPathingService().getUsedChannels();
        return usedChannels;
    }
    public @Nullable IGrid getBindGrid() { return bindGrid; }
    public BandError getErrorState() { return errorState; }

    // ---- Pure Data API ----

    public boolean declareSender(GlobalPos pos) {
        boolean changed = declaredSenders.add(pos);
        if (changed) FrequencyBandManager.markSavedDataDirty();
        return changed;
    }

    public boolean undeclareSender(GlobalPos pos) {
        boolean changed = declaredSenders.remove(pos);
        if (changed) FrequencyBandManager.markSavedDataDirty();
        return changed;
    }

    public boolean declareReceiver(GlobalPos pos) {
        boolean changed = declaredReceivers.add(pos);
        if (changed) FrequencyBandManager.markSavedDataDirty();
        return changed;
    }

    public boolean undeclareReceiver(GlobalPos pos) {
        boolean changed = declaredReceivers.remove(pos);
        if (changed) FrequencyBandManager.markSavedDataDirty();
        return changed;
    }

    // ---- Runtime API ----

    public void onSenderOnline(MinecraftServer server, GlobalPos pos, IGridNode node) {
        if (!declaredSenders.contains(pos)) return;
        onlineSenderNodes.put(pos, node);
        FrequencyBandManager.markRuntimeDirty(server, name);
    }

    public void onSenderOffline(MinecraftServer server, GlobalPos pos) {
        onlineSenderNodes.remove(pos);
        FrequencyBandManager.markRuntimeDirty(server, name);
    }

    public void onReceiverOnline(MinecraftServer server, GlobalPos pos, IGridNode node, CustomChannelProviderHost host) {
        if (!declaredReceivers.contains(pos)) return;
        onlineReceiverNodes.put(pos, node);
        onlineReceiverHosts.put(pos, host);
        FrequencyBandManager.markRuntimeDirty(server, name);
    }

    public void onReceiverOffline(MinecraftServer server, GlobalPos pos) {
        onlineReceiverNodes.remove(pos);

        CustomChannelProviderHost host = onlineReceiverHosts.remove(pos);
        if (host != null && (!(host instanceof BandLinkHost endpoint) || name.equals(endpoint.getBandName()))) {
            host.setEnabledCustomChannel(false);
        }

        receiverAllocated.removeInt(pos);

        IGridConnection conn = receiverConnections.remove(pos);
        if (conn != null) conn.destroy();

        FrequencyBandManager.markRuntimeDirty(server, name);
    }

    /** 链接校验和运行时重算使用同一规则。无限频道只免除控制器要求，不能忽略控制器冲突。 */
    public static boolean supportsSender(IGrid grid) {
        var pathing = grid.getPathingService();
        return switch (pathing.getControllerState()) {
            case CONTROLLER_ONLINE -> true;
            case NO_CONTROLLER -> pathing.channelMode() == ChannelMode.INFINITE;
            case CONTROLLER_CONFLICT -> false;
        };
    }

    void recomputeRuntime() {
        IGrid newBindGrid = null;
        IGridNode senderAnchor = null;
        this.errorState = BandError.FINE;

        for (Object2ObjectMap.Entry<GlobalPos, IGridNode> entry : onlineSenderNodes.object2ObjectEntrySet()) {
            IGridNode senderNode = entry.getValue();
            if (senderNode == null) {
                this.errorState = BandError.SENDER_ERROR;
                break;
            }

            IGrid grid;
            try {
                grid = senderNode.grid();
            } catch (IllegalStateException destroyed) {
                // Node was destroyed without onSenderOffline being called; treat as sender error.
                this.errorState = BandError.SENDER_ERROR;
                break;
            }
            if (grid == null || !supportsSender(grid)) {
                this.errorState = BandError.SENDER_ERROR;
                break;
            }

            // 多发送端优先复用原节点，避免哈希表迭代顺序变化导致整条频段重连。
            if (senderAnchor == null || senderNode == anchorNode) senderAnchor = senderNode;
            if (newBindGrid == null) {
                newBindGrid = grid;
            } else if (newBindGrid != grid) {
                this.errorState = BandError.CONTROLLER_CONFLICT;
                break;
            }
        }

        if (this.errorState != BandError.FINE || newBindGrid == null) {
            if (onlineSenderNodes.isEmpty()) this.errorState = BandError.NO_SENDER;
            dropAllReceiversToVanillaAndDisconnect();
            return;
        }

        // 无控制器的 AE2S 自组网没有控制器路由，必须把接收端接到真实的发送端节点。
        var pathing = newBindGrid.getPathingService();
        IGridNode newAnchor = pathing.getControllerState() == ControllerState.NO_CONTROLLER
                ? senderAnchor : YDreamGridHelper.getControlNode(newBindGrid);
        if (newAnchor == null) {
            this.errorState = BandError.MISSING_CONTROLLER;
            dropAllReceiversToVanillaAndDisconnect();
            return;
        }

        bindGrid = newBindGrid;
        if (anchorNode != newAnchor) {
            anchorNode = newAnchor;
            for (IGridConnection conn : receiverConnections.values()) {
                if (conn != null) conn.destroy();
            }
            receiverConnections.clear();
        }

        // 2) Count total usable channels from senders
        long totalUsable = computeTotalUsableChannels();
        this.usableChannels = totalUsable;

        // 3) Allocate
        allocateToAllReceivers(totalUsable);
    }

    private long computeTotalUsableChannels() {
        if (bindGrid.getPathingService().channelMode() == ChannelMode.INFINITE) {
            // 无限频道不创建计数用的虚拟节点，必须直接检查供电状态。
            return bindGrid.getEnergyService().isNetworkPowered() ? INFINITE_USABLE_CHANNELS : 0;
        }

        long totalUsable = 0;
        long maxNeed = INFINITE_USABLE_CHANNELS;

        for (var entry : onlineSenderNodes.object2ObjectEntrySet()) {
            IGridNode senderNode = entry.getValue();
            if (senderNode == null) continue;

            int usable = 0;
            if (senderNode.getOwner() instanceof BroadcastSenderHost senderHost) {
                usable = senderHost.getCouldSendChannels();
            }

            if (usable < 0) usable = 0;

            totalUsable += usable;
            if (totalUsable >= maxNeed) {
                totalUsable = maxNeed;
                break;
            }
        }

        return totalUsable;
    }

    private void dropAllReceiversToVanillaAndDisconnect() {
        bindGrid = null;
        anchorNode = null;
        // 错误路径不会经过正常分配，必须同时清掉频段统计和接收端上次的配额。
        usableChannels = 0;
        usedChannels = 0;
        for (CustomChannelProviderHost host : onlineReceiverHosts.values()) {
            host.setEnabledCustomChannel(false);
            host.setMaxChannels(0);
        }

        receiverAllocated.clear();

        for (IGridConnection conn : receiverConnections.values()) {
            if (conn != null) conn.destroy();
        }
        receiverConnections.clear();
    }

    private void allocateToAllReceivers(long totalUsable) {
        // 有控制器时按声明顺序分配。无限频道的自组网没有可限额的控制器路径，
        // 保留原期望值以便之后装回控制器，不能随全网用量变化反复拆建无线边。
        boolean adHoc = isControllerless();
        long remaining = totalUsable;

        for (GlobalPos rp : declaredReceivers) {
            IGridNode receiverNode = onlineReceiverNodes.get(rp);
            CustomChannelProviderHost host = onlineReceiverHosts.get(rp);
            if (receiverNode == null || host == null) continue;
            if (!(receiverNode.getOwner() instanceof BroadcastReceiverHost receiverHost)) continue;

            if (adHoc) {
                applyReceiver(rp, receiverNode, host, totalUsable > 0 ? Integer.MAX_VALUE : 0);
            } else {
                int alloc = computeAllocChannels(remaining, receiverHost.getExpectedChannels());
                remaining -= alloc;
                applyReceiver(rp, receiverNode, host, alloc);
            }
        }

        this.usedChannels = totalUsable - remaining;

        // Online but undeclared receivers: restore to vanilla and disconnect
        for (Object2ObjectMap.Entry<GlobalPos, CustomChannelProviderHost> entry : onlineReceiverHosts.object2ObjectEntrySet()) {
            GlobalPos rp = entry.getKey();
            if (!declaredReceivers.contains(rp)) {
                CustomChannelProviderHost host = entry.getValue();
                if (host != null) host.setEnabledCustomChannel(false);

                receiverAllocated.removeInt(rp);
                IGridConnection conn = receiverConnections.remove(rp);
                if (conn != null) conn.destroy();
            }
        }
    }

    private int computeAllocChannels(long remaining, int expectedChannels) {
        if (expectedChannels <= 0) return 0;
        if (remaining <= 0) return 0;
        long give = Math.min(remaining, expectedChannels);
        return (int) give;
    }

    private void applyReceiver(GlobalPos receiverPos, IGridNode receiverNode, CustomChannelProviderHost host, int newAlloc) {
        // 发信器中继本身不耗频道。保留零容量的控制器连接供电，仍由 AE2 限制下游用量。
        boolean keepIdle = newAlloc == 0 && usableChannels > 0
                && host instanceof BroadcastReceiverHost receiver && receiver.requiresIdleConnection();
        if (newAlloc <= 0 && !keepIdle) {
            receiverAllocated.removeInt(receiverPos);
            host.setEnabledCustomChannel(false);
            host.setMaxChannels(0);

            IGridConnection oldConn = receiverConnections.remove(receiverPos);
            if (oldConn != null) oldConn.destroy();
            return;
        }

        // 首次分配 0 也要覆盖存档中的旧上限，不能与尚未分配混为一谈。
        boolean allocChanged = receiverAllocated.getOrDefault(receiverPos, -1) != newAlloc;
        if (!host.isEnabledCustomChannel()) {
            host.setEnabledCustomChannel(true);
            allocChanged = true;
        }

        if (allocChanged) {
            receiverAllocated.put(receiverPos, newAlloc);
            host.setMaxChannels(newAlloc);
        }

        IGridConnection conn = receiverConnections.get(receiverPos);
        if (conn != null && !allocChanged) return;
        if (conn != null) {
            receiverConnections.remove(receiverPos);
            conn.destroy();
        }

        // 频段模式的发信器关闭所有物理面，即使紧贴控制器也需要虚拟边。
        // 已有直连只复用，不交给频段托管，以免退出频段时拆掉物理连接。
        for (IGridConnection edge : receiverNode.getConnections()) {
            if (edge.getOtherSide(receiverNode) == anchorNode) {
                if (allocChanged) anchorNode.grid().getPathingService().repath();
                return;
            }
        }
        receiverConnections.put(receiverPos, GridHelper.createConnection(anchorNode, receiverNode));
    }

    /** 管理菜单断开单个设备，兼容旧存档残留的坐标。 */
    public void disconnectDevice(MinecraftServer server, GlobalPos target) {
        if (!declaredSenders.contains(target) && !declaredReceivers.contains(target)) return;

        int dimension = target.getDimension();
        if (DimensionManager.isDimensionRegistered(dimension)) {
            // 只在明确断开时读取设备。区块未加载不能视作拆除，也不能误用回退的主世界坐标。
            WorldServer level = server.getWorld(dimension);
            if (level == null || level.provider.getDimension() != dimension) return;
            BlockPos pos = target.getPos();
            if (!level.isBlockLoaded(pos)) {
                level.getChunkProvider().provideChunk(pos.getX() >> 4, pos.getZ() >> 4);
                if (!level.isBlockLoaded(pos)) return;
            }
            if (level.getTileEntity(pos) instanceof BandLinkHost host && name.equals(host.getBandName())) {
                host.cleanConnectionPermanent();
            }
        }
        // 设备已消失或坐标已换绑时，只清本频段的旧记录和运行时配额。
        if (undeclareReceiver(target)) onReceiverOffline(server, target);
        if (undeclareSender(target)) onSenderOffline(server, target);
    }

    void onRemoved() {
        MinecraftServer server = net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) {
            cleanupDeclaredBlockEntities(server);
        }

        onlineSenderNodes.clear();
        onlineReceiverNodes.clear();
        onlineReceiverHosts.clear();
        receiverAllocated.clear();

        bindGrid = null;
        anchorNode = null;

        usableChannels = 0;
        usedChannels = 0;
        errorState = BandError.FINE;
    }

    private void cleanupDeclaredBlockEntities(MinecraftServer server) {
        Set<GlobalPos> targets = new LinkedHashSet<>();
        targets.addAll(declaredSenders);
        targets.addAll(declaredReceivers);

        for (GlobalPos gp : targets) {
            try {
                disconnectDevice(server, gp);
            } catch (RuntimeException ex) {
                // 一个区块加载失败时仍要断开其余设备。
                YDreamAdditional.LOGGER.warn("Could not disconnect {} from band {}", gp, name, ex);
            }
        }
    }

    // ---- NBT Serialization ----

    public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("name", name);
        tag.setString("password", password);
        tag.setString("owner", owner.toString());
        tag.setBoolean("is_public", isPublic);
        tag.setBoolean("allowed_memory_card_copy", allowedMemoryCardCopy);

        NBTTagList whiteListTag = new NBTTagList();
        for (UUID id : whiteList) {
            if (id != null) whiteListTag.appendTag(new NBTTagString(id.toString()));
        }
        tag.setTag("white_list", whiteListTag);

        NBTTagList senderListTag = new NBTTagList();
        for (GlobalPos sender : declaredSenders) {
            if (sender == null) continue;
            NBTTagCompound posTag = writeGlobalPos(sender);
            senderListTag.appendTag(posTag);
        }
        tag.setTag("sender_list", senderListTag);

        NBTTagList receiverListTag = new NBTTagList();
        for (GlobalPos receiver : declaredReceivers) {
            if (receiver == null) continue;
            NBTTagCompound posTag = writeGlobalPos(receiver);
            receiverListTag.appendTag(posTag);
        }
        tag.setTag("receiver_list", receiverListTag);

        return tag;
    }

    public void deserializeNBT(NBTTagCompound compoundTag) {
        this.name = compoundTag.getString("name");
        this.password = compoundTag.getString("password");
        this.owner = UUID.fromString(compoundTag.getString("owner"));
        this.isPublic = compoundTag.getBoolean("is_public");
        this.allowedMemoryCardCopy = compoundTag.getBoolean("allowed_memory_card_copy");

        this.whiteList.clear();
        this.declaredSenders.clear();
        this.declaredReceivers.clear();

        this.onlineSenderNodes.clear();
        this.onlineReceiverNodes.clear();
        this.onlineReceiverHosts.clear();
        this.receiverAllocated.clear();
        for (IGridConnection conn : receiverConnections.values()) {
            if (conn != null) conn.destroy();
        }
        this.receiverConnections.clear();
        this.bindGrid = null;
        this.anchorNode = null;

        NBTTagList whiteListTag = compoundTag.getTagList("white_list", 8);
        for (int i = 0; i < whiteListTag.tagCount(); i++) {
            try {
                UUID id = UUID.fromString(whiteListTag.getStringTagAt(i));
                this.whiteList.add(id);
            } catch (Throwable ignored) {}
        }

        NBTTagList senderListTag = compoundTag.getTagList("sender_list", 10);
        for (int i = 0; i < senderListTag.tagCount(); i++) {
            NBTTagCompound t = senderListTag.getCompoundTagAt(i);
            GlobalPos pos = readGlobalPos(t);
            if (pos != null) this.declaredSenders.add(pos);
        }

        NBTTagList receiverListTag = compoundTag.getTagList("receiver_list", 10);
        for (int i = 0; i < receiverListTag.tagCount(); i++) {
            NBTTagCompound t = receiverListTag.getCompoundTagAt(i);
            GlobalPos pos = readGlobalPos(t);
            if (pos != null) this.declaredReceivers.add(pos);
        }
    }

    private static NBTTagCompound writeGlobalPos(GlobalPos pos) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("dim", pos.getDimension());
        tag.setInteger("x", pos.getPos().getX());
        tag.setInteger("y", pos.getPos().getY());
        tag.setInteger("z", pos.getPos().getZ());
        return tag;
    }

    @Nullable
    private static GlobalPos readGlobalPos(NBTTagCompound tag) {
        if (!tag.hasKey("dim") || !tag.hasKey("x") || !tag.hasKey("y") || !tag.hasKey("z")) return null;
        int dim = tag.getInteger("dim");
        BlockPos bp = new BlockPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
        return new GlobalPos(dim, bp);
    }

    // ---- BandError enum ----

    public enum BandError {
        FINE,                // Working normally
        MISSING_CONTROLLER,  // Missing controller
        CONTROLLER_CONFLICT, // Senders connected to different controller networks
        SENDER_ERROR,        // A sender is in a grid without controller or not ready
        NO_SENDER            // No senders in the network
    }
}
