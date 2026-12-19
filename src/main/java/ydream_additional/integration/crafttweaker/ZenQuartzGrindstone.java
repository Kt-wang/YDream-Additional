/*
 * The grindstone shares its built-in recipe set with the Crystal Pulverizer, but the
 * two lists are independent: changes here do not affect the pulverizer and vice versa.
 *
 * ZenScript example:
 *   mods.ydream_additional.QuartzGrindstone.addRecipe(<minecraft:sand>, <minecraft:gravel>, 400);
 *   mods.ydream_additional.QuartzGrindstone.removeRecipe(<minecraft:sand>, <minecraft:gravel>);
 *   mods.ydream_additional.QuartzGrindstone.removeRecipeByInput(<ore:gravel>);
 *   mods.ydream_additional.QuartzGrindstone.removeRecipe(<ore:dustQuartz>);
 *   mods.ydream_additional.QuartzGrindstone.removeAll();
 */
package ydream_additional.integration.crafttweaker;

import ydream_additional.recipe.YDreamRecipeTypes;
import ydream_additional.recipe.crystal_pulverizer.CrystalPulverizerRecipe;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@ZenRegister
@ZenClass("mods.ydream_additional.QuartzGrindstone")
public final class ZenQuartzGrindstone {

    private static final String MACHINE = "Quartz Grindstone";

    private ZenQuartzGrindstone() {}

    @ZenMethod
    public static void addRecipe(IItemStack output, IIngredient input, int energyCost) {
        ItemStack out = CrTHelper.toOutputStack(output, MACHINE);
        if (out == null) return;
        if (!CrTHelper.validateEnergyCost(MACHINE, energyCost)) return;

        Ingredient in = CrTHelper.toIngredient(input);
        // <minecraft:air> 之类的「非 null 但空」输入会造出一条永远匹配不上的死配方
        if (CrTHelper.isEmpty(input, in)) {
            CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + MACHINE + ": input ingredient is empty");
            return;
        }
        CrystalPulverizerRecipe recipe = new CrystalPulverizerRecipe(in, out, energyCost);
        CraftTweakerAPI.apply(new CrTRecipeActions.Add(YDreamRecipeTypes.QUARTZ_GRINDSTONE, recipe,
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
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.QUARTZ_GRINDSTONE,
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
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.QUARTZ_GRINDSTONE,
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
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.QUARTZ_GRINDSTONE,
            r -> CrTRecipeActions.recipeUsesInput(r, matcher), MACHINE,
            "Removing " + MACHINE + " recipes consuming " + input));
    }

    @ZenMethod
    public static void removeAll() {
        CraftTweakerAPI.apply(new CrTRecipeActions.RemoveAll(YDreamRecipeTypes.QUARTZ_GRINDSTONE, MACHINE));
    }
}
