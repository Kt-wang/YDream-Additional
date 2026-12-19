/*
 * ZenScript examples:
 *   // 直接传入 1 到 3 种原料，旧脚本的 null 占位也可以继续使用。
 *   mods.ydream_additional.CrystalAggregator.addRecipe(<minecraft:clay_ball>, <ore:itemSilicon> * 3, <minecraft:gravel>, 200);
 *
 *   // Per-input consumed amounts (arrays must have the same length, 1-3 entries)
 *   mods.ydream_additional.CrystalAggregator.addRecipeWithCounts(<minecraft:emerald>,
 *       [<ore:gemQuartz>, <minecraft:redstone>], [2, 4], 2000);
 *
 *   // 按「产物 + 任一输入」精确定位，或只按输入删
 *   mods.ydream_additional.CrystalAggregator.removeRecipe(<ae2:logic_processor>, <ore:blockGold>);
 *   mods.ydream_additional.CrystalAggregator.removeRecipeByInput(<ore:blockGold>);
 *   mods.ydream_additional.CrystalAggregator.removeRecipe(<ae2:material:0>);
 *   mods.ydream_additional.CrystalAggregator.removeAll();
 */
package ydream_additional.integration.crafttweaker;

import ydream_additional.recipe.YDreamRecipeTypes;
import ydream_additional.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ydream_additional.CrystalAggregator")
public final class ZenCrystalAggregator {

    private static final String MACHINE = "Crystal Aggregator";

    private ZenCrystalAggregator() {}

    @ZenMethod
    public static void addRecipe(IItemStack output, IIngredient inputA, int energyCost) {
        addRecipe(output, inputA, null, null, energyCost);
    }

    @ZenMethod
    public static void addRecipe(IItemStack output, IIngredient inputA, IIngredient inputB, int energyCost) {
        addRecipe(output, inputA, inputB, null, energyCost);
    }

    @ZenMethod
    public static void addRecipe(IItemStack output, IIngredient inputA, IIngredient inputB, IIngredient inputC,
                                 int energyCost) {
        IIngredient[] inputs = {inputA, inputB, inputC};
        addRecipeWithCounts(output, inputs, ZenThreeInputSupport.countsOf(inputs), energyCost);
    }

    @ZenMethod
    public static void addRecipeWithCounts(IItemStack output, IIngredient[] inputs, int[] counts,
                                           int energyCost) {
        ItemStack out = CrTHelper.toOutputStack(output, MACHINE);
        if (out == null) return;
        if (!CrTHelper.validateEnergyCost(MACHINE, energyCost)) return;

        Ingredient[] ingredients = ZenThreeInputSupport.validate(MACHINE, inputs, counts);
        if (ingredients == null) return;

        CrystalAggregatorRecipe recipe = new CrystalAggregatorRecipe(
            ingredients[0], ingredients[1], ingredients[2], out, energyCost,
            counts[0], counts.length > 1 ? counts[1] : 1, counts.length > 2 ? counts[2] : 1);
        CraftTweakerAPI.apply(new CrTRecipeActions.Add(YDreamRecipeTypes.CRYSTAL_AGGREGATOR, recipe,
            "Adding " + MACHINE + " recipe for " + out.getDisplayName()));
    }

    /** Remove every recipe whose result matches the given ingredient. */
    @ZenMethod
    public static void removeRecipe(IIngredient output) {
        if (output == null) {
            CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + MACHINE + ": output matcher cannot be null");
            return;
        }
        Ingredient matcher = CrTHelper.toIngredient(output);
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.CRYSTAL_AGGREGATOR,
            r -> matcher.apply(CrTRecipeActions.recipeResult(r)), MACHINE,
            "Removing " + MACHINE + " recipes with output matching " + output.toString()));
    }

    /** Remove only the recipes that produce the given output AND consume the given input. */
    @ZenMethod
    public static void removeRecipe(IIngredient output, IIngredient input) {
        if (output == null || input == null) {
            CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + MACHINE + ": output/input matcher cannot be null");
            return;
        }
        Ingredient outMatcher = CrTHelper.toIngredient(output);
        Ingredient inMatcher = CrTHelper.toIngredient(input);
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.CRYSTAL_AGGREGATOR,
            r -> outMatcher.apply(CrTRecipeActions.recipeResult(r))
                && CrTRecipeActions.recipeUsesInput(r, inMatcher), MACHINE,
            "Removing " + MACHINE + " recipes producing " + output + " from " + input));
    }

    /** Remove every recipe that consumes the given ingredient, regardless of its output. */
    @ZenMethod
    public static void removeRecipeByInput(IIngredient input) {
        if (input == null) {
            CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + MACHINE + ": input matcher cannot be null");
            return;
        }
        Ingredient matcher = CrTHelper.toIngredient(input);
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.CRYSTAL_AGGREGATOR,
            r -> CrTRecipeActions.recipeUsesInput(r, matcher), MACHINE,
            "Removing " + MACHINE + " recipes consuming " + input));
    }

    @ZenMethod
    public static void removeAll() {
        CraftTweakerAPI.apply(new CrTRecipeActions.RemoveAll(YDreamRecipeTypes.CRYSTAL_AGGREGATOR, MACHINE));
    }
}
