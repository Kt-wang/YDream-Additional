/*
 * ZenScript example:
 *   mods.ydream_additional.CrystalPulverizer.addRecipe(<minecraft:gravel>, <minecraft:cobblestone>, 800);
 *   // 只删「产物 + 输入」都匹配的那一条，或只按输入删
 *   mods.ydream_additional.CrystalPulverizer.removeRecipe(<minecraft:gravel>, <minecraft:cobblestone>);
 *   mods.ydream_additional.CrystalPulverizer.removeRecipeByInput(<ore:cobblestone>);
 *   mods.ydream_additional.CrystalPulverizer.removeRecipe(<ore:dustCertusQuartz>);
 *   mods.ydream_additional.CrystalPulverizer.removeAll();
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
@ZenClass("mods.ydream_additional.CrystalPulverizer")
public final class ZenCrystalPulverizer {

    private static final String MACHINE = "Crystal Pulverizer";

    private ZenCrystalPulverizer() {}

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
        CraftTweakerAPI.apply(new CrTRecipeActions.Add(YDreamRecipeTypes.CRYSTAL_PULVERIZER, recipe,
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
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.CRYSTAL_PULVERIZER,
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
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.CRYSTAL_PULVERIZER,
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
        CraftTweakerAPI.apply(new CrTRecipeActions.Remove(YDreamRecipeTypes.CRYSTAL_PULVERIZER,
            r -> CrTRecipeActions.recipeUsesInput(r, matcher), MACHINE,
            "Removing " + MACHINE + " recipes consuming " + input));
    }

    @ZenMethod
    public static void removeAll() {
        CraftTweakerAPI.apply(new CrTRecipeActions.RemoveAll(YDreamRecipeTypes.CRYSTAL_PULVERIZER, MACHINE));
    }
}
