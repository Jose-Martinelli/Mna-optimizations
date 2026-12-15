package com.mnaoptimizations.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mna.api.items.ITieredItem;
import com.mna.api.recipes.IMARecipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

public final class RecipeOutputIndex {
	private static RecipeManager cachedManager;
	private static Map<Item, List<Recipe<?>>> byOutput = Map.of();

	private RecipeOutputIndex() {
	}

	public static synchronized void invalidate() {
		cachedManager = null;
		byOutput = Map.of();
	}

	public static synchronized List<Recipe<?>> recipesFor(Level level, Item item) {
		RecipeManager manager = level.getRecipeManager();
		if (manager != cachedManager) {
			byOutput = build(manager, level.registryAccess());
			cachedManager = manager;
		}
		List<Recipe<?>> recipes = byOutput.get(item);
		if (recipes == null) {
			return List.of();
		}
		return recipes;
	}

	public static int resolveTier(ITieredItem<?> tieredItem, Level level, ItemStack stack) {
		if (!(tieredItem instanceof Item item)) {
			return ITieredItem.TIER_NO_RECIPE;
		}
		List<Recipe<?>> matches = new ArrayList<>(recipesFor(level, item));
		if (matches.isEmpty()) {
			return ITieredItem.TIER_NO_RECIPE;
		}
		Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
		if (enchants.size() == 1) {
			matches.removeIf(recipe -> !matchesSingleEnchant(level, enchants, recipe));
		}
		if (matches.isEmpty()) {
			return ITieredItem.TIER_NO_RECIPE;
		}
		matches.sort(RecipeOutputIndex::compareTier);
		Recipe<?> first = matches.get(0);
		if (first instanceof IMARecipe maRecipe) {
			return maRecipe.getTier();
		}
		return 0;
	}

	private static boolean matchesSingleEnchant(Level level, Map<Enchantment, Integer> stackEnchants, Recipe<?> recipe) {
		ItemStack result = recipe.getResultItem(level.registryAccess());
		Map<Enchantment, Integer> resultEnchants = EnchantmentHelper.getEnchantments(result);
		if (resultEnchants.size() != 1) {
			return false;
		}
		for (Map.Entry<Enchantment, Integer> stackEntry : stackEnchants.entrySet()) {
			for (Map.Entry<Enchantment, Integer> resultEntry : resultEnchants.entrySet()) {
				if (stackEntry.getKey() == resultEntry.getKey() && stackEntry.getValue() == resultEntry.getValue()) {
					return true;
				}
			}
		}
		return false;
	}

	private static int compareTier(Recipe<?> left, Recipe<?> right) {
		if (left instanceof IMARecipe leftRecipe && right instanceof IMARecipe rightRecipe) {
			return Integer.compare(leftRecipe.getTier(), rightRecipe.getTier());
		}
		return 0;
	}

	private static Map<Item, List<Recipe<?>>> build(RecipeManager manager, RegistryAccess registryAccess) {
		Map<Item, List<Recipe<?>>> index = new HashMap<>();
		for (Recipe<?> recipe : manager.getRecipes()) {
			if (recipe == null) {
				continue;
			}
			ItemStack result = recipe.getResultItem(registryAccess);
			if (result == null || result.isEmpty()) {
				continue;
			}
			index.computeIfAbsent(result.getItem(), ignored -> new ArrayList<>()).add(recipe);
		}
		index.replaceAll((item, recipes) -> Collections.unmodifiableList(recipes));
		return index;
	}
}
