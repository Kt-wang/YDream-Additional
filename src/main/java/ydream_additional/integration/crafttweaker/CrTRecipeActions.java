/*
 * Deferred IAction implementations that mutate YDreamRecipeRegistry.
 */
package ydream_additional.integration.crafttweaker;

import ydream_additional.YDreamAdditional;
import ydream_additional.recipe.YDreamRecipeRegistry;
import ydream_additional.recipe.circuit_board_etcher.CircuitBoardEtcherRecipe;
import ydream_additional.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import ydream_additional.recipe.crystal_pulverizer.CrystalPulverizerRecipe;
import crafttweaker.IAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

public final class CrTRecipeActions {

    private CrTRecipeActions() {}

    /**
     * 各机器配方的输入列表。配方类彼此无继承关系，只能按类型取；
     * 未知类型返回空列表（过滤谓词于是恒不命中，不会误删）。
     */
    private static List<Ingredient> recipeInputs(Object recipe) {
        if (recipe instanceof CrystalPulverizerRecipe pulverizer) return Collections.singletonList(pulverizer.getInput());
        if (recipe instanceof CrystalAggregatorRecipe aggregator) return aggregator.getInputs();
        if (recipe instanceof CircuitBoardEtcherRecipe etcher) return etcher.getEffective();
        return Collections.emptyList();
    }

    /** 配方产物（未知类型返回空堆叠）。 */
    static ItemStack recipeResult(Object recipe) {
        if (recipe instanceof CrystalPulverizerRecipe pulverizer) return pulverizer.getResult();
        if (recipe instanceof CrystalAggregatorRecipe aggregator) return aggregator.getResult();
        if (recipe instanceof CircuitBoardEtcherRecipe etcher) return etcher.getResult();
        return ItemStack.EMPTY;
    }

    /** 配方是否吃掉给定输入（按物品/矿辞/精确 NBT 任意重叠判定）。 */
    static boolean recipeUsesInput(Object recipe, Ingredient matcher) {
        if (matcher == null || matcher == Ingredient.EMPTY) return false;
        for (Ingredient recipeInput : recipeInputs(recipe)) {
            if (CrTHelper.ingredientsOverlap(recipeInput, matcher)) return true;
        }
        return false;
    }

    public static final class Add implements IAction {
        private final String type;
        private final Object recipe;
        private final String description;

        public Add(String type, Object recipe, String description) {
            this.type = type;
            this.recipe = recipe;
            this.description = description;
        }

        @Override
        public void apply() {
            CrTBridge.enqueue(() -> YDreamRecipeRegistry.addRecipe(type, recipe));
        }

        @Override
        public String describe() {
            return description;
        }
    }

    public static final class Remove implements IAction {
        private final String type;
        private final Predicate<Object> filter;
        private final String description;
        private final String machineName;

        public Remove(String type, Predicate<Object> filter, String machineName, String description) {
            this.type = type;
            this.filter = filter;
            this.machineName = machineName;
            this.description = description;
        }

        @Override
        public void apply() {
            CrTBridge.enqueue(() -> {
                int removed = YDreamRecipeRegistry.removeRecipes(type, filter);
                YDreamAdditional.LOGGER.info("CraftTweaker: removed {} {} recipe(s)", removed, machineName);
            });
        }

        @Override
        public String describe() {
            return description;
        }
    }

    public static final class RemoveAll implements IAction {
        private final String type;
        private final String machineName;

        public RemoveAll(String type, String machineName) {
            this.type = type;
            this.machineName = machineName;
        }

        @Override
        public void apply() {
            CrTBridge.enqueue(() -> {
                int removed = YDreamRecipeRegistry.removeAllRecipes(type);
                YDreamAdditional.LOGGER.info("CraftTweaker: removed all {} {} recipe(s)", removed, machineName);
            });
        }

        @Override
        public String describe() {
            return "Removing all " + machineName + " recipes";
        }
    }
}
