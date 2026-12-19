/*
 * 为电路板蚀刻器、聚合器、粉碎机、谐振仓、催生仓和熵变仓注册 JEI 配方分类。
 */
package ydream_additional.integration.jei;

import ae2.recipes.AERecipeTypes;
import ae2.recipes.entropy.EntropyMode;
import ae2.recipes.entropy.EntropyRecipe;
import ydream_additional.Tags;
import ydream_additional.client.gui.*;
import ydream_additional.init.YDreamBlocks;
import ydream_additional.item.crystal.CrystalSeedItem;
import ydream_additional.recipe.YDreamRecipeRegistry;
import ydream_additional.recipe.YDreamRecipeTypes;
import ydream_additional.recipe.circuit_board_etcher.CircuitBoardEtcherRecipe;
import ydream_additional.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import ydream_additional.recipe.crystal_pulverizer.CrystalPulverizerRecipe;
import ydream_additional.tile.entropy.TileEntropyVariationChamber;
import ydream_additional.tile.vibration.TileCrystalVibrationChamber;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableStatic;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@JEIPlugin
public class YDreamJeiPlugin implements IModPlugin {

    static final String UID_ETCHER = Tags.MOD_ID + ".circuit_board_etcher";
    static final String UID_AGGREGATOR = Tags.MOD_ID + ".crystal_aggregator";
    static final String UID_PULVERIZER = Tags.MOD_ID + ".crystal_pulverizer";
    static final String UID_VIBRATION = Tags.MOD_ID + ".crystal_vibration";
    static final String UID_GROWTH = Tags.MOD_ID + ".crystal_growth";
    static final String UID_ENTROPY = Tags.MOD_ID + ".entropy_variation_chamber";

    private static String displayName() {
        return net.minecraft.client.resources.I18n.format("itemGroup." + Tags.MOD_ID);
    }

    // ---- Plugin entry point ----

    @Override
    public void register(@Nonnull IModRegistry registry) {
        IGuiHelper gui = registry.getJeiHelpers().getGuiHelper();

        // -- Categories --
        registry.addRecipeCategories(
                new EtcherCategory(gui),
                new AggregatorCategory(gui),
                new PulverizerCategory(gui),
                new VibrationCategory(gui),
                new GrowthCategory(gui),
                new EntropyCategory(gui)
        );

        // -- Recipes --
        registry.addRecipes(wrapEtcher(), UID_ETCHER);
        registry.addRecipes(wrapAgg(), UID_AGGREGATOR);
        registry.addRecipes(wrapPulv(), UID_PULVERIZER);
        registry.addRecipes(wrapVibration(), UID_VIBRATION);
        registry.addRecipes(wrapGrowth(), UID_GROWTH);
        registry.addRecipes(wrapEntropy(), UID_ENTROPY);

        // -- Recipe catalysts (machine blocks that show recipe tab) --
        registry.addRecipeCatalyst(stack(YDreamBlocks.CIRCUIT_BOARD_ETCHER), UID_ETCHER);
        registry.addRecipeCatalyst(stack(YDreamBlocks.CRYSTAL_AGGREGATOR), UID_AGGREGATOR);
        registry.addRecipeCatalyst(stack(YDreamBlocks.CRYSTAL_PULVERIZER), UID_PULVERIZER);
        registry.addRecipeCatalyst(stack(YDreamBlocks.QUARTZ_GRINDSTONE), UID_PULVERIZER);
        registry.addRecipeCatalyst(stack(YDreamBlocks.CRYSTAL_VIBRATION_CHAMBER), UID_VIBRATION);
        registry.addRecipeCatalyst(stack(YDreamBlocks.CRYSTAL_GROWTH_CHAMBER), UID_GROWTH);
        registry.addRecipeCatalyst(stack(YDreamBlocks.ENTROPY_VARIATION_CHAMBER), UID_ENTROPY);

        // -- Click areas so players can open recipes from machine GUIs --
        registry.addRecipeClickArea(GuiCircuitBoardEtcher.class, 77, 34, 22, 33,
            UID_ETCHER);
        registry.addRecipeClickArea(GuiCrystalAggregator.class, 77, 34, 22, 33,
            UID_AGGREGATOR);
        registry.addRecipeClickArea(GuiCrystalPulverizer.class, 71, 41, 22, 16,
            UID_PULVERIZER);
        registry.addRecipeClickArea(GuiQuartzGrindstone.class, 75, 66, 26, 6,
            UID_PULVERIZER);
        // 只覆盖燃烧进度，避免干扰下方燃料槽的提示。
        registry.addRecipeClickArea(GuiCrystalVibrationChamber.class, 81, 20, 14, 14,
            UID_VIBRATION);
        registry.addRecipeClickArea(GuiEntropyVariationChamber.class, 75, 43, 16, 15,
            UID_ENTROPY);

        // -- JEI exclusion areas for the upgrade panel (push JEI aside) --
        registry.addAdvancedGuiHandlers(
            new UpgradePanelHandler<>(GuiCrystalPulverizer.class),
            new UpgradePanelHandler<>(GuiCrystalGrowthChamber.class),
            new UpgradePanelHandler<>(GuiCircuitBoardEtcher.class),
            new UpgradePanelHandler<>(GuiCrystalAggregator.class),
            new UpgradePanelHandler<>(GuiCrystalVibrationChamber.class),
            new UpgradePanelHandler<>(GuiEntropyVariationChamber.class)
        );
    }

    // ---- JEI exclusion handler for GUIs with an upgrade panel ----

    private static class UpgradePanelHandler<T extends net.minecraft.client.gui.inventory.GuiContainer & ydream_additional.client.gui.IUpgradePanelGui>
            implements mezz.jei.api.gui.IAdvancedGuiHandler<T> {
        private final Class<T> guiClass;

        UpgradePanelHandler(Class<T> guiClass) {
            this.guiClass = guiClass;
        }

        @Override public Class<T> getGuiContainerClass() {
            return guiClass;
        }

        @Override public List<java.awt.Rectangle> getGuiExtraAreas(T gui) {
            return Collections.singletonList(gui.getUpgradePanelArea());
        }
    }

    // ---- Helpers ----

    private static ItemStack stack(Object block) {
        return new ItemStack((net.minecraft.block.Block) block);
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(Tags.MOD_ID, "textures/gui/recipe/" + name + ".png");
    }

    // ---- Collect recipes ----

    private static List<EtcherWrapper> wrapEtcher() {
        List<EtcherWrapper> out = new ArrayList<>();
        for (CircuitBoardEtcherRecipe r : YDreamRecipeRegistry.<CircuitBoardEtcherRecipe>getRecipes(YDreamRecipeTypes.CIRCUIT_BOARD_ETCHER))
            if (r != null && !r.getResult().isEmpty()) out.add(new EtcherWrapper(r));
        return out;
    }

    private static List<AggregatorWrapper> wrapAgg() {
        List<AggregatorWrapper> out = new ArrayList<>();
        for (CrystalAggregatorRecipe r : YDreamRecipeRegistry.<CrystalAggregatorRecipe>getRecipes(YDreamRecipeTypes.CRYSTAL_AGGREGATOR))
            if (r != null && !r.getResult().isEmpty()) out.add(new AggregatorWrapper(r));
        return out;
    }

    private static List<PulverizerWrapper> wrapPulv() {
        List<PulverizerWrapper> out = new ArrayList<>();
        for (CrystalPulverizerRecipe r : YDreamRecipeRegistry.<CrystalPulverizerRecipe>getRecipes(YDreamRecipeTypes.CRYSTAL_PULVERIZER))
            if (r != null && !r.getResult().isEmpty()) out.add(new PulverizerWrapper(r));
        return out;
    }

    private static List<VibrationWrapper> wrapVibration() {
        List<VibrationWrapper> out = new ArrayList<>();
        for (net.minecraft.item.Item item : net.minecraft.item.Item.REGISTRY) {
            ItemStack s = new ItemStack(item);
            if (TileCrystalVibrationChamber.isFuel(s)) out.add(new VibrationWrapper(s));
        }
        return out;
    }

    private static List<GrowthWrapper> wrapGrowth() {
        List<GrowthWrapper> out = new ArrayList<>();
        for (net.minecraft.item.Item item : net.minecraft.item.Item.REGISTRY) {
            if (item instanceof CrystalSeedItem) {
                ItemStack s = new ItemStack(item);
                if (!s.isEmpty()) out.add(new GrowthWrapper(s));
            }
        }
        return out;
    }

    private static List<EntropyWrapper> wrapEntropy() {
        List<EntropyWrapper> out = new ArrayList<>();
        for (EntropyRecipe recipe : AERecipeTypes.ENTROPY.getRecipes()) {
            ItemStack input = entropyInputToStack(recipe);
            if (input.isEmpty()) continue;
            out.add(new EntropyWrapper(recipe, input, entropyOutputStacks(recipe)));
        }
        return out;
    }

    private static ItemStack blockToDisplayStack(Block block) {
        Fluid fluid = FluidRegistry.lookupFluidForBlock(block);
        if (fluid == FluidRegistry.WATER) return new ItemStack(Items.WATER_BUCKET);
        if (fluid == FluidRegistry.LAVA) return new ItemStack(Items.LAVA_BUCKET);
        Item item = Item.getItemFromBlock(block);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static ItemStack fluidToDisplayStack(Fluid fluid) {
        if (fluid == FluidRegistry.WATER) return new ItemStack(Items.WATER_BUCKET);
        if (fluid == FluidRegistry.LAVA) return new ItemStack(Items.LAVA_BUCKET);
        return ItemStack.EMPTY;
    }

    private static ItemStack entropyInputToStack(EntropyRecipe recipe) {
        Optional<EntropyRecipe.BlockInput> blockIn = recipe.input().block();
        if (blockIn.isPresent()) {
            return blockToDisplayStack(blockIn.get().block());
        }
        Optional<EntropyRecipe.FluidInput> fluidIn = recipe.input().fluid();
        if (fluidIn.isPresent()) {
            return fluidToDisplayStack(fluidIn.get().fluid());
        }
        return ItemStack.EMPTY;
    }

    private static List<ItemStack> entropyOutputStacks(EntropyRecipe recipe) {
        IBlockState inState = recipe.input().block().map(input -> input.block().getDefaultState()).orElse(null);
        List<ItemStack> outputs = TileEntropyVariationChamber.getOutputItems(recipe, inState);
        FluidStack fluid = TileEntropyVariationChamber.getOutputFluid(recipe, inState, null);
        if (fluid != null) {
            ItemStack bucket = fluidToDisplayStack(fluid.getFluid());
            if (!bucket.isEmpty()) outputs.add(bucket);
        }
        return outputs;
    }

    // ---- Ingredient helpers ----

    static List<ItemStack> toStackList(Ingredient ing) {
        if (ing == null || ing == Ingredient.EMPTY)
            return Collections.singletonList(ItemStack.EMPTY);
        ItemStack[] arr = ing.getMatchingStacks();
        if (arr.length == 0) return Collections.singletonList(ItemStack.EMPTY);
        List<ItemStack> l = new ArrayList<>();
        for (ItemStack s : arr) {
            if (!s.isEmpty()) l.add(s.copy());
        }
        return l.isEmpty() ? Collections.singletonList(ItemStack.EMPTY) : l;
    }

    static ItemStack toFirst(Ingredient ing) {
        if (ing == null || ing == Ingredient.EMPTY) return ItemStack.EMPTY;
        ItemStack[] arr = ing.getMatchingStacks();
        return arr.length > 0 ? arr[0].copy() : ItemStack.EMPTY;
    }

    // ==============  Categories  ==============

    /**
     * Circuit Board Etcher: up to 3 inputs → 1 output, background 135×58
     */
    static class EtcherCategory implements IRecipeCategory<EtcherWrapper> {
        private final IDrawableStatic bg;

        EtcherCategory(IGuiHelper h) {
            bg = h.createDrawable(tex("circuit_board_etcher"), 0, 0, 135, 58);
        }

        @Nonnull
        public String getUid() {
            return UID_ETCHER;
        }

        @Nonnull
        public String getTitle() {
            return net.minecraft.client.resources.I18n.format("jei." + UID_ETCHER);
        }

        @Nonnull
        public String getModName() {
            return displayName();
        }

        @Nonnull
        public IDrawable getBackground() {
            return bg;
        }

        @Override
        public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull EtcherWrapper w,
                              @Nonnull IIngredients ing) {
            // JEI 4.x init(x, y) is the 18×18 slot cell origin; the item renders at (x+1, y+1).
            // The recipe textures were drawn with the item position at (30,3)/(86,22) etc.,
            // so every slot is passed one pixel up-left of the intended item position.
            layout.getItemStacks().init(0, true, 29, 2);
            layout.getItemStacks().init(1, true, 29, 20);
            layout.getItemStacks().init(2, true, 29, 38);
            layout.getItemStacks().init(3, false, 85, 21);
            layout.getItemStacks().set(ing);
        }
    }

    /**
     * Crystal Aggregator: up to 3 inputs → 1 output, background 135×58
     */
    static class AggregatorCategory implements IRecipeCategory<AggregatorWrapper> {
        private final IDrawableStatic bg;

        AggregatorCategory(IGuiHelper h) {
            bg = h.createDrawable(tex("crystal_aggregator"), 0, 0, 135, 58);
        }

        @Nonnull
        public String getUid() {
            return UID_AGGREGATOR;
        }

        @Nonnull
        public String getTitle() {
            return net.minecraft.client.resources.I18n.format("jei." + UID_AGGREGATOR);
        }

        @Nonnull
        public String getModName() {
            return displayName();
        }

        @Nonnull
        public IDrawable getBackground() {
            return bg;
        }

        @Override
        public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull AggregatorWrapper w,
                              @Nonnull IIngredients ing) {
            // 3 inputs vertical + 1 output
            layout.getItemStacks().init(0, true, 29, 2);
            layout.getItemStacks().init(1, true, 29, 20);
            layout.getItemStacks().init(2, true, 29, 38);
            layout.getItemStacks().init(3, false, 85, 21);
            layout.getItemStacks().set(ing);
        }
    }

    /**
     * Crystal Pulverizer: 1 input → 1 output, background 135×58
     */
    static class PulverizerCategory implements IRecipeCategory<PulverizerWrapper> {
        private final IDrawableStatic bg;

        PulverizerCategory(IGuiHelper h) {
            bg = h.createDrawable(tex("crystal_pulverizer"), 0, 0, 135, 58);
        }

        @Nonnull
        public String getUid() {
            return UID_PULVERIZER;
        }

        @Nonnull
        public String getTitle() {
            return net.minecraft.client.resources.I18n.format("jei." + UID_PULVERIZER);
        }

        @Nonnull
        public String getModName() {
            return displayName();
        }

        @Nonnull
        public IDrawable getBackground() {
            return bg;
        }

        @Override
        public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull PulverizerWrapper w,
                              @Nonnull IIngredients ing) {
            layout.getItemStacks().init(0, true, 22, 21);
            layout.getItemStacks().init(1, false, 85, 21);
            layout.getItemStacks().set(ing);
        }
    }

    /**
     * Crystal Vibration Chamber: fuel item → AE power, background 135×58
     */
    static class VibrationCategory implements IRecipeCategory<VibrationWrapper> {
        private final IDrawableStatic bg;

        VibrationCategory(IGuiHelper h) {
            bg = h.createDrawable(tex("crystal_vibration"), 0, 0, 135, 58);
        }

        @Nonnull public String getUid() { return UID_VIBRATION; }
        @Nonnull public String getTitle() { return net.minecraft.client.resources.I18n.format("jei." + UID_VIBRATION); }
        @Nonnull public String getModName() { return displayName(); }
        @Nonnull public IDrawable getBackground() { return bg; }

        @Override public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull VibrationWrapper w,
                                        @Nonnull IIngredients ing) {
            layout.getItemStacks().init(0, true, 22, 21);
            layout.getItemStacks().set(ing);
        }
    }

    /**
     * Crystal Growth: seed → crystal, background 135×58
     */
    static class GrowthCategory implements IRecipeCategory<GrowthWrapper> {
        private final IDrawableStatic bg;

        GrowthCategory(IGuiHelper h) {
            bg = h.createDrawable(tex("crystal_growth"), 0, 0, 135, 58);
        }

        @Nonnull
        public String getUid() {
            return UID_GROWTH;
        }

        @Nonnull
        public String getTitle() {
            return net.minecraft.client.resources.I18n.format("jei." + UID_GROWTH);
        }

        @Nonnull
        public String getModName() {
            return displayName();
        }

        @Nonnull
        public IDrawable getBackground() {
            return bg;
        }

        @Override
        public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull GrowthWrapper w,
                              @Nonnull IIngredients ing) {
            layout.getItemStacks().init(0, true, 22, 21);
            layout.getItemStacks().init(1, false, 85, 21);
            layout.getItemStacks().set(ing);
        }
    }

    /**
     * Entropy Variation Chamber: block/fluid -> block/fluid/drops, background 135x58
     */
    static class EntropyCategory implements IRecipeCategory<EntropyWrapper> {
        private final IDrawableStatic bg;

        EntropyCategory(IGuiHelper h) {
            bg = h.createDrawable(tex("entropy_variation"), 0, 0, 135, 58);
        }

        @Nonnull public String getUid() { return UID_ENTROPY; }
        @Nonnull public String getTitle() { return net.minecraft.client.resources.I18n.format("jei." + UID_ENTROPY); }
        @Nonnull public String getModName() { return displayName(); }
        @Nonnull public IDrawable getBackground() { return bg; }

        @Override
        public void setRecipe(@Nonnull IRecipeLayout layout, @Nonnull EntropyWrapper w,
                              @Nonnull IIngredients ing) {
            layout.getItemStacks().init(0, true, 22, 14);
            for (int i = 0; i < TileEntropyVariationChamber.OUTPUT_SLOTS; i++) {
                layout.getItemStacks().init(1 + i, false, 76 + i % 2 * 18, 5 + i / 2 * 18);
            }
            layout.getItemStacks().set(ing);
        }
    }

    // ==============  Recipe Wrappers  ==============

    static class EtcherWrapper implements IRecipeWrapper {
        final CircuitBoardEtcherRecipe r;

        EtcherWrapper(CircuitBoardEtcherRecipe r) {
            this.r = r;
        }

        @Override
        public void getIngredients(@Nonnull IIngredients ing) {
            List<List<ItemStack>> in = new ArrayList<>();
            List<Integer> counts = r.getEffectiveCounts();
            for (int idx = 0; idx < r.getEffective().size(); idx++) {
                List<ItemStack> stacks = toStackList(r.getEffective().get(idx));
                int count = counts.get(idx);
                for (ItemStack s : stacks) {
                    if (!s.isEmpty()) s.setCount(count);
                }
                in.add(stacks);
            }
            while (in.size() < 3) in.add(Collections.singletonList(ItemStack.EMPTY));
            ing.setInputLists(ItemStack.class, in);
            ing.setOutput(ItemStack.class, r.getResult());
        }
    }

    static class AggregatorWrapper implements IRecipeWrapper {
        final CrystalAggregatorRecipe r;

        AggregatorWrapper(CrystalAggregatorRecipe r) {
            this.r = r;
        }

        @Override
        public void getIngredients(@Nonnull IIngredients ing) {
            List<List<ItemStack>> in = new ArrayList<>();
            List<Integer> counts = r.getEffectiveCounts();
            for (int idx = 0; idx < r.getInputs().size(); idx++) {
                List<ItemStack> stacks = toStackList(r.getInputs().get(idx));
                int count = counts.get(idx);
                for (ItemStack s : stacks) {
                    if (!s.isEmpty()) s.setCount(count);
                }
                in.add(stacks);
            }
            while (in.size() < 3) in.add(Collections.singletonList(ItemStack.EMPTY));
            ing.setInputLists(ItemStack.class, in);
            ing.setOutput(ItemStack.class, r.getResult());
        }
    }

    static class PulverizerWrapper implements IRecipeWrapper {
        final CrystalPulverizerRecipe r;

        PulverizerWrapper(CrystalPulverizerRecipe r) {
            this.r = r;
        }

        @Override
        public void getIngredients(@Nonnull IIngredients ing) {
            // Show all matching items for the input
            List<List<ItemStack>> inputs = new ArrayList<>();
            inputs.add(toStackList(r.getInput()));
            ing.setInputLists(ItemStack.class, inputs);
            ing.setOutput(ItemStack.class, r.getResult());
        }
    }

    static class VibrationWrapper implements IRecipeWrapper {
        final ItemStack fuel;

        VibrationWrapper(ItemStack fuel) { this.fuel = fuel; }

        @Override public void getIngredients(@Nonnull IIngredients ing) {
            ing.setInput(ItemStack.class, fuel);
        }
    }

    static class GrowthWrapper implements IRecipeWrapper {
        final ItemStack seed;

        GrowthWrapper(ItemStack seed) {
            this.seed = seed;
        }

        @Override
        public void getIngredients(@Nonnull IIngredients ing) {
            ing.setInput(ItemStack.class, seed);
            if (seed.getItem() instanceof CrystalSeedItem) {
                CrystalSeedItem seedItem = (CrystalSeedItem) seed.getItem();
                ItemStack output = new ItemStack(seedItem.getGrowTo());
                ing.setOutput(ItemStack.class, output);
            }
        }
    }

    static class EntropyWrapper implements IRecipeWrapper {
        final EntropyRecipe recipe;
        final ItemStack input;
        final List<ItemStack> outputs;

        EntropyWrapper(EntropyRecipe recipe, ItemStack input, List<ItemStack> outputs) {
            this.recipe = recipe;
            this.input = input;
            this.outputs = outputs;
        }

        @Override
        public void getIngredients(@Nonnull IIngredients ing) {
            ing.setInput(ItemStack.class, input);
            if (!outputs.isEmpty()) ing.setOutputs(ItemStack.class, outputs);
        }

        @Override
        public void drawInfo(@Nonnull Minecraft mc, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
            String label = recipe.mode() == EntropyMode.HEAT
                ? net.minecraft.client.resources.I18n.format("ydream_additional.machine_settings.entropy_change_mode.increase.desc")
                : net.minecraft.client.resources.I18n.format("ydream_additional.machine_settings.entropy_change_mode.decrease.desc");
            mc.fontRenderer.drawString(label, (recipeWidth - mc.fontRenderer.getStringWidth(label)) / 2, 45, 0xF2F5F5);
        }
    }
}
