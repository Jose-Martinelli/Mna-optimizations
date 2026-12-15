package com.mnaoptimizations;

import com.mojang.logging.LogUtils;
import com.mnaoptimizations.recipe.RecipeOutputIndex;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(MnaOptimizations.MOD_ID)
public class MnaOptimizations {
	public static final String MOD_ID = "mnaoptimizations";
	public static final Logger LOGGER = LogUtils.getLogger();

	public MnaOptimizations() {
		MinecraftForge.EVENT_BUS.register(this);
		LOGGER.info("M&A Optimizations loaded");
	}

	@SubscribeEvent
	public void onServerStarted(ServerStartedEvent event) {
		RecipeOutputIndex.invalidate();
	}

	@SubscribeEvent
	public void onDatapackSync(OnDatapackSyncEvent event) {
		RecipeOutputIndex.invalidate();
	}
}
