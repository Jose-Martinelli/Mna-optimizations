package com.mnaoptimizations.client;

import com.mnaoptimizations.MnaOptimizations;
import com.mnaoptimizations.recipe.RecipeOutputIndex;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MnaOptimizations.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientRecipeCacheReset {
	private ClientRecipeCacheReset() {
	}

	@SubscribeEvent
	public static void onRecipesUpdated(RecipesUpdatedEvent event) {
		RecipeOutputIndex.invalidate();
	}
}
