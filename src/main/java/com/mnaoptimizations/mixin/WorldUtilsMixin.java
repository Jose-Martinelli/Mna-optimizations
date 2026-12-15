package com.mnaoptimizations.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.datafixers.util.Pair;
import com.mna.rituals.effects.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;

@Mixin(value = WorldUtils.class, remap = false)
public class WorldUtilsMixin {
	private static final int SEARCH_RADIUS = 6400;
	private static final int HORIZONTAL_STEP = 32;
	private static final int VERTICAL_STEP = 64;

	@Inject(
		method = "locateBiome(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/core/BlockPos;",
		at = @At("HEAD"),
		cancellable = true
	)
	private static void mnaoptimizations$locateBiome(
		ServerLevel level,
		BlockPos origin,
		ResourceLocation biomeId,
		CallbackInfoReturnable<BlockPos> callback
	) {
		if (biomeId == null) {
			callback.setReturnValue(null);
			return;
		}
		Registry<Biome> biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
		ResourceKey<Biome> biomeKey = ResourceKey.create(Registries.BIOME, biomeId);
		if (biomes.getHolder(biomeKey).isEmpty()) {
			callback.setReturnValue(null);
			return;
		}
		Pair<BlockPos, Holder<Biome>> found = level.findClosestBiome3d(
			holder -> holder.is(biomeKey),
			origin,
			SEARCH_RADIUS,
			HORIZONTAL_STEP,
			VERTICAL_STEP
		);
		callback.setReturnValue(found == null ? null : found.getFirst());
	}
}
