package ydream_additional.tile.base;

import ae2.api.config.AccessRestriction;
import ae2.api.config.Actionable;
import ae2.api.config.PowerMultiplier;
import ae2.api.networking.energy.IAEPowerStorage;
import ae2.me.ManagedGridNode;
import ae2.me.energy.StoredEnergyAmount;
import net.minecraft.nbt.NBTTagCompound;

/** 机器主动与 ME 网络交换能量；本机缓存不再参与网络公共储能的分配。 */
public abstract class AENetworkedPoweredTile extends AENetworkedTileBase implements IAEPowerStorage {
    private final StoredEnergyAmount energy;
    private boolean serviceRegistered;

    protected AENetworkedPoweredTile(double maxPower) {
        energy = new StoredEnergyAmount(0, maxPower, event -> {});
    }

    @Override
    public ManagedGridNode getMainNode() {
        ManagedGridNode node = super.getMainNode();
        if (node != null && !serviceRegistered) {
            node.addService(IAEPowerStorage.class, this);
            serviceRegistered = true;
        }
        return node;
    }

    @Override
    protected void onMainNodeDestroyed() {
        serviceRegistered = false;
    }

    @Override protected double getIdlePowerUsage() { return 0; }
    @Override public double getAECurrentPower() { return energy.getAmount(); }
    @Override public double getAEMaxPower() { return energy.getMaximum(); }
    @Override public boolean isAEPublicPowerStorage() { return false; }
    @Override public AccessRestriction getPowerFlow() { return AccessRestriction.WRITE; }

    @Override
    public double extractAEPower(double amount, Actionable mode, PowerMultiplier multiplier) {
        double extracted = energy.extract(multiplier.multiply(amount), mode == Actionable.MODULATE);
        if (extracted > 0 && mode == Actionable.MODULATE) markDirty();
        return multiplier.divide(extracted);
    }

    @Override
    public double injectAEPower(double amount, Actionable mode) {
        double added = energy.insert(amount, mode == Actionable.MODULATE);
        if (added > 0 && mode == Actionable.MODULATE) markDirty();
        // AE 接口返回未能存入的余量，与 StoredEnergyAmount.insert 的返回值相反。
        return amount - added;
    }

    public double getCurrentPower() { return energy.getAmount(); }
    public double getMaxPower() { return energy.getMaximum(); }
    protected void setCurrentPower(double power) {
        double previous = energy.getAmount();
        energy.setStored(power);
        if (previous != energy.getAmount() && world != null && !world.isRemote) markDirty();
    }
    protected void setMaxPower(double power) { energy.setMaximum(power); }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setDouble("stored_energy", energy.getAmount());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        double stored = tag.getDouble("stored_energy");
        energy.setStored(Double.isFinite(stored) ? stored : 0);
    }

    protected double tryDrawPower(double amount) {
        double local = extractAEPower(amount, Actionable.MODULATE, PowerMultiplier.ONE);
        if (local >= amount) return local;
        ManagedGridNode node = getMainNode();
        var grid = node == null ? null : node.getGrid();
        return grid == null ? local : local + grid.getEnergyService().extractAEPower(
                amount - local, Actionable.MODULATE, PowerMultiplier.ONE);
    }

    protected double chargeFromGrid(double amount) {
        double demand = Math.min(amount, energy.remainingCapacity());
        if (demand <= 0) return 0;
        ManagedGridNode node = getMainNode();
        var grid = node == null ? null : node.getGrid();
        if (grid == null) return 0;
        double charged = grid.getEnergyService().extractAEPower(demand, Actionable.MODULATE, PowerMultiplier.ONE);
        return charged - injectAEPower(charged, Actionable.MODULATE);
    }

    /** 先向网络输出，剩余部分才占用本机缓存，避免超频单次产能大于缓存时提前截断。 */
    protected double injectIntoGrid(double amount) {
        if (amount <= 0) return 0;
        ManagedGridNode node = getMainNode();
        var grid = node == null ? null : node.getGrid();
        return grid == null ? amount : grid.getEnergyService().injectPower(amount, Actionable.MODULATE);
    }
}
