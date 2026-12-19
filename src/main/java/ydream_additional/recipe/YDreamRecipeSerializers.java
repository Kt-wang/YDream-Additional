package ydream_additional.recipe;

import ydream_additional.recipe.circuit_board_etcher.CircuitBoardEtcherRecipe;
import ydream_additional.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import ydream_additional.recipe.crystal_pulverizer.CrystalPulverizerRecipe;

import com.google.gson.*;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.JsonContext;

import java.util.*;

/** JSON deserializers for each recipe type. */
public class YDreamRecipeSerializers {

    /** Parse a CircuitBoardEtcher recipe from JSON */
    public static CircuitBoardEtcherRecipe parseCircuitBoardEtcher(JsonObject json, JsonContext ctx) {
        Ingredient a = parseOptionalIngredientWithCount(json, "inputA", ctx);
        int countA = getInputCount(json, "inputA");
        Ingredient b = parseOptionalIngredientWithCount(json, "inputB", ctx);
        int countB = getInputCount(json, "inputB");
        Ingredient c = parseOptionalIngredientWithCount(json, "inputC", ctx);
        int countC = getInputCount(json, "inputC");
        ItemStack result = deserializeItemStack(JsonUtils.getJsonObject(json, "result"), ctx);
        int energy = JsonUtils.getInt(json, "energyCost", 200);
        return new CircuitBoardEtcherRecipe(a, b, c, result, energy, countA, countB, countC);
    }

    private static int getInputCount(JsonObject json, String key) {
        if (!json.has(key)) return 1;
        return JsonUtils.getInt(json.getAsJsonObject(key), "count", 1);
    }

    /** Parses an ingredient and strips the 'count' field so CraftingHelper doesn't see it */
    private static Ingredient parseOptionalIngredientWithCount(JsonObject json, String key, JsonContext ctx) {
        if (!json.has(key)) return Ingredient.EMPTY;
        JsonObject obj = json.getAsJsonObject(key);
        if (obj.entrySet().isEmpty()) return Ingredient.EMPTY;
        // Build a clean JSON object without 'count' — deepCopy/remove can corrupt Gson internals
        JsonObject clean = new JsonObject();
        for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
            if (!"count".equals(e.getKey())) clean.add(e.getKey(), e.getValue());
        }
        if (clean.entrySet().isEmpty()) return Ingredient.EMPTY;
        return CraftingHelper.getIngredient(clean, ctx);
    }

    /** Parse a CrystalPulverizer recipe from JSON */
    public static CrystalPulverizerRecipe parseCrystalPulverizer(JsonObject json, JsonContext ctx) {
        Ingredient input = CraftingHelper.getIngredient(JsonUtils.getJsonObject(json, "input"), ctx);
        ItemStack result = deserializeItemStack(JsonUtils.getJsonObject(json, "result"), ctx);
        int energy = JsonUtils.getInt(json, "energyCost", 80);
        return new CrystalPulverizerRecipe(input, result, energy);
    }

    /** Parse a CrystalAggregator recipe from JSON (3-input A/B/C + count format) */
    public static CrystalAggregatorRecipe parseCrystalAggregator(JsonObject json, JsonContext ctx) {
        Ingredient a = parseOptionalIngredientWithCount(json, "inputA", ctx);
        int countA = getInputCount(json, "inputA");
        Ingredient b = parseOptionalIngredientWithCount(json, "inputB", ctx);
        int countB = getInputCount(json, "inputB");
        Ingredient c = parseOptionalIngredientWithCount(json, "inputC", ctx);
        int countC = getInputCount(json, "inputC");
        ItemStack result = deserializeItemStack(JsonUtils.getJsonObject(json, "result"), ctx);
        int energy = JsonUtils.getInt(json, "energyCost", 120);
        return new CrystalAggregatorRecipe(a, b, c, result, energy, countA, countB, countC);
    }

    private static ItemStack deserializeItemStack(JsonObject json, JsonContext ctx) {
        ItemStack stack = CraftingHelper.getItemStack(json, ctx);
        if (json.has("enchantments")) {
            applyEnchantments(stack, JsonUtils.getJsonArray(json, "enchantments"));
        }
        return stack;
    }

    /**
     * 1.12.2 stores enchantments as numeric ids, so writing one into a recipe's "nbt" string would
     * silently degrade to id 0 (and is not stable across modpacks). Resolve by registry name instead.
     * Enchanted books keep enchantments in StoredEnchantments, which needs the dedicated helper.
     */
    private static void applyEnchantments(ItemStack stack, JsonArray enchantments) {
        for (JsonElement element : enchantments) {
            JsonObject obj = element.getAsJsonObject();
            ResourceLocation id = new ResourceLocation(JsonUtils.getString(obj, "enchantment"));
            Enchantment enchantment = Enchantment.REGISTRY.getObject(id);
            if (enchantment == null) {
                throw new JsonSyntaxException("Unknown enchantment '" + id + "'");
            }
            int level = JsonUtils.getInt(obj, "level", 1);
            if (stack.getItem() == Items.ENCHANTED_BOOK) {
                ItemEnchantedBook.addEnchantment(stack, new EnchantmentData(enchantment, level));
            } else {
                stack.addEnchantment(enchantment, level);
            }
        }
    }
}
