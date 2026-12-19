package ydream_additional.tile.aggregator;

import ydream_additional.machine.MachineComponentContainer;
import ydream_additional.machine.component.GenericStackInvComponent;
import ydream_additional.machine.component.EnergyComponent;
import ydream_additional.machine.component.InvPort;
import ydream_additional.recipe.YDreamRecipeRegistry;
import ydream_additional.recipe.YDreamRecipeTypes;
import ydream_additional.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import ydream_additional.tile.base.AENetworkedPoweredTile;
import ydream_additional.init.YDreamBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class TileCrystalAggregator extends AENetworkedPoweredTile implements IInventory, EnergyComponent.IPowerProvider, ydream_additional.machine.ISideConfigHost, ydream_additional.machine.IUpgradeSlotsHost {
    private static final double MAX_POWER = 80000;
    private static final double ENERGY_PER_TICK = 200;
    private static final int SLOTS = 8;  // 0..2 input, 3 output, 4..7 upgrades (speed cards)

    private int recipeProgress;          // 已支付的能量（AE），完成条件 >= activeRecipeEnergyCost
    private int activeRecipeEnergyCost;  // 活动配方的总能耗（GUI 进度条基数）
    private String activeRecipeId = "";
    private boolean isActive;
    private NonNullList<ItemStack> inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    private final MachineComponentContainer components = new MachineComponentContainer();
    private final GenericStackInvComponent invComponent = new GenericStackInvComponent();
    private final EnergyComponent energyComponent = new EnergyComponent(this);

    public TileCrystalAggregator() { super(MAX_POWER);
        invComponent.addPort(InvPort.WORK, this);
        components.addInventory(invComponent);
        components.addService(EnergyComponent.class, energyComponent); }

    @Override protected ItemStack getMachineRepresentation() {
        return new ItemStack(YDreamBlocks.CRYSTAL_AGGREGATOR);
    }

    /**
     * 进度 = 累计支付的 AE，
     * 完成阈值是配方的 energyCost。供能不足时按实扣量降速，不会死锁。
     */
    @Override public void update() {
        if (world == null || world.isRemote) return;

        // Charge internal buffer from the AE grid
        chargeFromGrid(MAX_POWER);
        checkActive(getCurrentPower() > 0);

        // 自动输入/输出：输入槽 0..2，输出槽 3
        ydream_additional.util.AutoTransferHelper.tick(world, pos, this, sideConfig, s -> s < 3, s -> s == 3);

        // 1) 确认活动配方：配方换了才清零进度
        java.util.List<ItemStack> inputs = new java.util.ArrayList<>(3);
        for (int i = 0; i < 3; i++) inputs.add(inventory.get(i));

        CrystalAggregatorRecipe recipe = null;
        for (CrystalAggregatorRecipe r : YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(YDreamRecipeTypes.CRYSTAL_AGGREGATOR)) {
            if (r != null && r.matches(inputs)) { recipe = r; break; }
        }
        String recipeId = recipe == null ? "" : recipe.getRecipeId().toString();
        if (!recipeId.equals(activeRecipeId)) {
            activeRecipeId = recipeId;
            recipeProgress = 0;
            markDirty();
        }
        if (recipe == null) { activeRecipeEnergyCost = 0; return; }
        activeRecipeEnergyCost = Math.max(1, recipe.getEnergyCost());

        // 2) 未完成：推进进度 + 扣能量（扣多少就推进多少，供能不足只会变慢）
        if (recipeProgress < activeRecipeEnergyCost) {
            double needed = Math.min(getEnergyPerTick(activeRecipeEnergyCost), activeRecipeEnergyCost - recipeProgress);
            double drawn = Math.min(needed, getCurrentPower());
            if (drawn > 0) {
                setCurrentPower(getCurrentPower() - drawn);
                recipeProgress = Math.min(recipeProgress + (int) drawn, activeRecipeEnergyCost);
                markDirty();
            }
        }

        // 3) 已经完成：输出放不下就钳在满进度等待，不吞输入
        if (recipeProgress >= activeRecipeEnergyCost) {
            ItemStack result = recipe.getResult();
            ItemStack output = inventory.get(3);
            boolean canOutput = output.isEmpty()
                || (output.isItemEqual(result)
                    // NBT-blind isItemEqual would merge our enchanted book into a plain one
                    && ItemStack.areItemStackTagsEqual(output, result)
                    && output.getCount() + result.getCount() <= output.getMaxStackSize());
            if (!canOutput) return;
            recipe.consumeInputs(inputs);
            if (output.isEmpty()) inventory.set(3, result);
            else output.grow(result.getCount());
            recipeProgress = 0;
            markDirty();
        }
    }

    /**
     * 每 tick 扣能上限：基础 200AE/tick，加速卡按倍数放大；
     * 陨石超频卡把上限抬到「配方总能耗/4」（1 张）或「配方总能耗」（2 张），装卡后加速卡失效。
     */
    private double getEnergyPerTick(int activeEnergyCost) {
        double normal = ENERGY_PER_TICK * getSpeedMultiplier();
        int oc = countOverloadCards();
        if (oc == 0 || activeEnergyCost <= 0) return normal;
        int targetTicks = oc == 1 ? 4 : 1;
        return Math.max(normal, Math.ceil((double) activeEnergyCost / targetTicks));
    }

    private void checkActive(boolean a) { if (a != isActive) { isActive = a; notifyBlockUpdate(); } }

    private void notifyBlockUpdate() {
        ydream_additional.util.MachineActiveState.write(getWorld(), getPos(), this,
            ydream_additional.block.aggregator.CrystalAggregatorBlock.ACTIVE, isActive);
    }

    public int getRecipeProgress() { return recipeProgress; }
    public int getMaxProgress() { return activeRecipeEnergyCost > 0 ? activeRecipeEnergyCost : 200; }
    public boolean isActive() { return isActive; }
    public double getMaxPower() { return MAX_POWER; }

    /** Number of AE2 speed cards installed in the upgrade slots (4-7). */
    public int countSpeedCards() {
        int count = 0;
        for (int i = 4; i < SLOTS; i++) {
            ItemStack s = inventory.get(i);
            if (!s.isEmpty() && s.getItem() == ae2.core.definitions.AEItems.SPEED_CARD.item()) count++;
        }
        return count;
    }

    private int getSpeedMultiplier() {
        // 装陨石超频卡后加速卡不再提供额外加速
        return countOverloadCards() > 0 ? 1 : 1 << Math.min(4, countSpeedCards());
    }

    /** 陨石超频卡数量（升级槽 4..7，最多 2 张生效） */
    public int countOverloadCards() {
        int count = 0;
        for (int i = 4; i < SLOTS; i++) {
            if (ydream_additional.util.UpgradeCardHelper.isOverloadCard(inventory.get(i))) count++;
        }
        return Math.min(2, count);
    }

    // ---- EnergyComponent.IPowerProvider ----
    @Override public double getStoredPower() { return getCurrentPower(); }
    @Override public double consumePower(double amount) {
        double available = getCurrentPower();
        double taken = Math.min(amount, available);
        setCurrentPower(available - taken);
        return taken;
    }
    @Override public double storePower(double amount) {
        double space = getMaxPower() - getCurrentPower();
        double added = Math.min(amount, space);
        setCurrentPower(getCurrentPower() + added);
        return added;
    }

    public MachineComponentContainer getMachineComponents() { return components; }


    /** 自动化能力：插入限输入槽 0..2，提取限输出槽 3 */
    @Override
    protected ydream_additional.util.MachineItemHandler createAutomationItemHandler() {
        return new ydream_additional.util.MachineItemHandler(this, slot -> slot == 3);
    }

    @Override public int getSizeInventory() { return SLOTS; }
    @Override public boolean isEmpty() { for (ItemStack s : inventory) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getStackInSlot(int i) { return i >= 0 && i < SLOTS ? inventory.get(i) : ItemStack.EMPTY; }
    @Override public ItemStack decrStackSize(int i, int c) { ItemStack s = ItemStackHelper.getAndSplit(inventory, i, c); if (!s.isEmpty()) markDirty(); return s; }
    @Override public ItemStack removeStackFromSlot(int i) { ItemStack s = ItemStackHelper.getAndRemove(inventory, i); markDirty(); return s; }
    @Override public void setInventorySlotContents(int i, ItemStack s) {
        if (i >= 0 && i < SLOTS) {
            inventory.set(i, s);
            if (s.getCount() > 64) s.setCount(64);
            markDirty();
        }
    }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer p) { return world.getTileEntity(pos) == this && p.getDistanceSq(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5) <= 64; }
    @Override public void openInventory(EntityPlayer p) {}
    @Override public void closeInventory(EntityPlayer p) {}

    /** 升级槽起始索引（记忆卡复制升级卡用） */
    @Override public int getUpgradeSlotStart() { return 4; }

    @Override public boolean isItemValidForSlot(int i, ItemStack s) {
        if (i >= 4) {
            return ydream_additional.util.UpgradeCardHelper.canInsert(this, 4, SLOTS, i, s,
                net.minecraft.item.Item.getItemFromBlock(YDreamBlocks.CRYSTAL_AGGREGATOR));
        }
        return i < 3;
    }

    private int clientEnergyPct;
    public int getClientEnergyPct() { return clientEnergyPct; }

    @Override public int getField(int id) { switch(id) { case 0: return recipeProgress; case 1: return MAX_POWER > 0 ? (int)(getCurrentPower() / MAX_POWER * 100) : 0; case 2: return activeRecipeEnergyCost; default: return 0; } }
    @Override public void setField(int id, int v) { switch(id) { case 0: recipeProgress = v; break; case 1: clientEnergyPct = Math.min(100, Math.max(0, v)); break; case 2: activeRecipeEnergyCost = v; break; } }
    @Override public int getFieldCount() { return 3; }
    @Override public void clear() { inventory.clear(); }
    @Override public String getName() { return "container.crystal_aggregator"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentTranslation(getName()); }
    public IInventory getInventory() { return this; }

    // ---- 侧面配置（自动输入/输出 + 按面能力过滤） ----
    private final ydream_additional.machine.SideConfigData sideConfig = new ydream_additional.machine.SideConfigData(this::markDirty);
    @Override public ydream_additional.machine.SideConfigData getSideConfig() { return sideConfig; }
    @Override public int getMachineGuiId() { return ydream_additional.client.gui.GuiHandler.GUI_CRYSTAL_AGGREGATOR; }

    @Override public void readFromNBT(NBTTagCompound c) { super.readFromNBT(c); activeRecipeId = c.getString("active_recipe_id"); recipeProgress = c.getInteger("recipeProgress"); activeRecipeEnergyCost = c.getInteger("activeRecipeEnergyCost"); isActive = c.getBoolean("isActive"); sideConfig.readFromNBT(c); inventory = NonNullList.withSize(SLOTS, ItemStack.EMPTY); ItemStackHelper.loadAllItems(c, inventory); }
    @Override public NBTTagCompound writeToNBT(NBTTagCompound c) { super.writeToNBT(c); c.setString("active_recipe_id", activeRecipeId); c.setInteger("recipeProgress", recipeProgress); c.setInteger("activeRecipeEnergyCost", activeRecipeEnergyCost); c.setBoolean("isActive", isActive); sideConfig.writeToNBT(c); ItemStackHelper.saveAllItems(c, inventory); return c; }
}
