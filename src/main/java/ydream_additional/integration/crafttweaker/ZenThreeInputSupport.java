package ydream_additional.integration.crafttweaker;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IngredientStack;
import net.minecraft.item.crafting.Ingredient;

final class ZenThreeInputSupport {

    private ZenThreeInputSupport() {}

    static int[] countsOf(IIngredient[] inputs) {
        int[] counts = new int[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            // 保留空槽的下标，避免 A、null、C 这种写法把 C 的数量错配到 B。
            counts[i] = inputs[i] == null ? 1 : inputs[i].getAmount();
        }
        return counts;
    }

    /**
     * Validate the inputs/counts arrays and pad them to length 3.
     * Returns a length-3 Ingredient array, or null after logging an error.
     * The returned counts are guaranteed readable at indices 0..len-1 by the caller.
     */
    static Ingredient[] validate(String machineName, IIngredient[] inputs, int[] counts) {
        if (inputs == null || inputs.length == 0 || inputs.length > 3) {
            CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + machineName + ": expected 1-3 input ingredients");
            return null;
        }
        if (counts == null || counts.length != inputs.length) {
            CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + machineName + ": counts array must have the same length as inputs");
            return null;
        }
        for (int count : counts) {
            if (count < 1) {
                CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + machineName + ": input counts must be >= 1");
                return null;
            }
            // 机器输入槽上限是 64（getInventoryStackLimit），要求更多永远匹配不上，直接报错
            if (count > 64) {
                CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + machineName + ": input count " + count
                    + " exceeds the 64-item input slot limit");
                return null;
            }
        }

        Ingredient[] ingredients = new Ingredient[]{Ingredient.EMPTY, Ingredient.EMPTY, Ingredient.EMPTY};
        int nonEmpty = 0;
        for (int i = 0; i < inputs.length; i++) {
            IIngredient input = inputs[i];
            // 矿辞乘数量会被 CrT 包成 IngredientStack。数量由配方统一校验、扣除和展示，
            // 还原原料才能保留矿辞的延迟注册，并让显式 counts 决定实际需求。
            if (input instanceof IngredientStack stack && stack.getInternal() instanceof IIngredient base) {
                input = base;
            }
            Ingredient ing = CrTHelper.toIngredient(input);
            if (!CrTHelper.isEmpty(input, ing)) nonEmpty++;
            ingredients[i] = ing;
        }
        if (nonEmpty == 0) {
            CraftTweakerAPI.logError(CrTHelper.LOG_PREFIX + machineName + ": at least one non-empty input ingredient is required");
            return null;
        }
        return ingredients;
    }
}
