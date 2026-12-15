package com.mnaoptimizations.mixin;

import java.util.Collection;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mna.blocks.tileentities.RunicAnvilTile;
import com.mna.recipes.RecipeInit;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

@Mixin(value = RunicAnvilTile.class, remap = false)
public class RunicAnvilTileMixin {
	@Redirect(
		method = "cacheEnchantRecipe",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/item/crafting/RecipeManager;m_44051_()Ljava/util/Collection;",
			remap = false
		)
	)
	private Collection<Recipe<?>> mnaoptimizations$manaweavingRecipes(RecipeManager manager) {
		List<? extends Recipe<?>> recipes = manager.getAllRecipesFor(RecipeInit.MANAWEAVING_RECIPE_TYPE.get());
		return List.copyOf(recipes);
	}
}
