package com.mnaoptimizations.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.mna.items.artifice.ThaumaturgicCompass;
import com.mna.items.artifice.ThaumaturgicCompass.TrackType;

@Mixin(value = ThaumaturgicCompass.class, remap = false)
public class ThaumaturgicCompassMixin {
	@ModifyArg(
		method = "search_biome",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mna/items/artifice/ThaumaturgicCompass;setTrackedPosition(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceLocation;Lcom/mna/items/artifice/ThaumaturgicCompass$TrackType;)V"
		),
		index = 4
	)
	private static TrackType mnaoptimizations$keepBiomeTrackType(TrackType trackType) {
		return TrackType.Biome;
	}
}
