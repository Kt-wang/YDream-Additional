package ydream_additional.recipe.crystal_pulverizer;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import ydream_additional.recipe.MachineRecipe;

import javax.annotation.Nullable;

public class CrystalPulverizerRecipe extends MachineRecipe {

    private final Ingredient input;
    private final ItemStack result;
    private final int energyCost;

    public CrystalPulverizerRecipe(Ingredient input, ItemStack result, int energyCost) {
        this.input = input;
        this.result = result;
        this.energyCost = energyCost;
    }

    public Ingredient getInput() { return input; }
    public ItemStack getResult() { return result.copy(); }
    public int getEnergyCost() { return energyCost; }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && input.apply(stack);
    }

    @Nullable
    public ItemStack assemble(ItemStack input) {
        if (!matches(input)) return null;
        return result.copy();
    }
}
