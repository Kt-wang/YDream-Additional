package ydream_additional.integration.crafttweaker;

import crafttweaker.CraftTweakerAPI;
import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.oredict.IOreDictEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.oredict.OreDictionary;

final class CrTHelper {
    static final String LOG_PREFIX = "[" + ydream_additional.Tags.MOD_NAME + "] ";

    private CrTHelper() {}

    /** Convert a ZenScript item stack, logging an error and returning null when invalid. */
    static ItemStack toOutputStack(IItemStack stack, String machineName) {
        if (stack == null) {
            CraftTweakerAPI.logError(LOG_PREFIX + machineName + ": output stack cannot be null");
            return null;
        }
        ItemStack mc = CraftTweakerMC.getItemStack(stack);
        if (mc.isEmpty()) {
            CraftTweakerAPI.logError(LOG_PREFIX + machineName + ": output stack cannot be empty");
            return null;
        }
        // 机器把产物原样塞进输出槽（不做 clamp），count 超过物品上限会生成非法堆叠：
        // 客户端显示/出槽时被截断，等于静默改变了配方产出。宁可报错也不加进去。
        if (mc.getCount() > mc.getMaxStackSize()) {
            CraftTweakerAPI.logError(LOG_PREFIX + machineName + ": output count " + mc.getCount()
                + " exceeds the max stack size of " + mc.getMaxStackSize());
            return null;
        }
        return mc;
    }

    /** Convert a ZenScript ingredient; null becomes Ingredient.EMPTY. */
    static Ingredient toIngredient(IIngredient ingredient) {
        if (ingredient instanceof IOreDictEntry) {
            String ore = ((IOreDictEntry) ingredient).getName();
            // 脚本在 RegistryEvent.Register<IRecipe> 阶段执行，比各 mod 的 init 更早：
            // 本模组 RegistryHandler 注册的 124 个矿辞这时还没进表。OreIngredient 持有的是
            // OreDictionary.getOres 的活列表（缓存会按 size 自愈），所以配方之后会自动生效，
            // 这里只提醒一下（大多不是笔误），不要当成空输入拒掉。
            if (OreDictionary.getOres(ore).isEmpty()) {
                CraftTweakerAPI.logWarning(LOG_PREFIX + "ore dict '" + ore
                    + "' is not registered yet; the recipe will only match once it is filled");
            }
            return CraftTweakerMC.getIngredient(ingredient);
        }
        return ingredient == null ? Ingredient.EMPTY : CraftTweakerMC.getIngredient(ingredient);
    }

    /**
     * Whether an ingredient is definitely unusable. Ore dictionary entries are never treated as
     * empty: at script time the ore list may still be empty (see {@link #toIngredient}).
     */
    static boolean isEmpty(IIngredient source, Ingredient ingredient) {
        if (ingredient == null || ingredient == Ingredient.EMPTY) return true;
        if (source instanceof IOreDictEntry) return false;
        return ingredient.getMatchingStacks().length == 0;
    }

    /** Whether two ingredients can ever match the same stack (used by input-based removal). */
    static boolean ingredientsOverlap(Ingredient a, Ingredient b) {
        if (a == null || b == null || a == Ingredient.EMPTY || b == Ingredient.EMPTY) return false;
        for (ItemStack stack : a.getMatchingStacks()) {
            if (!stack.isEmpty() && b.apply(stack)) return true;
        }
        for (ItemStack stack : b.getMatchingStacks()) {
            if (!stack.isEmpty() && a.apply(stack)) return true;
        }
        return false;
    }

    static boolean validateEnergyCost(String machineName, int energyCost) {
        if (energyCost < 0) {
            CraftTweakerAPI.logError(LOG_PREFIX + machineName + ": energyCost must be >= 0, got " + energyCost);
            return false;
        }
        return true;
    }
}
