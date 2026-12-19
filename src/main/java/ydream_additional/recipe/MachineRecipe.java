package ydream_additional.recipe;

import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

/** 1.12 的机器配方不经过 RecipeHolder，需单独保存 ID，供区块重载时核对已支付进度。 */
public abstract class MachineRecipe {
    @Nullable private ResourceLocation recipeId;

    @Nullable public ResourceLocation getRecipeId() { return recipeId; }
    public void setRecipeId(ResourceLocation id) { recipeId = id; }
}
