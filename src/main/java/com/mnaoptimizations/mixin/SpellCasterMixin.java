package com.mnaoptimizations.mixin;

import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mna.spells.SpellCaster;

@Mixin(value = SpellCaster.class, remap = false)
public class SpellCasterMixin {
	@Redirect(
		method = {
			"registerAdjuster(Ljava/util/function/Predicate;Ljava/util/function/Consumer;)V",
			"registerAdjuster(Ljava/util/function/Predicate;Ljava/util/function/BiConsumer;)V"
		},
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/ArrayList;add(Ljava/lang/Object;)Z"
		)
	)
	private static boolean mnaoptimizations$threadSafeAdjusterAdd(ArrayList<Object> adjusters, Object adjuster) {
		synchronized (adjusters) {
			return adjusters.add(adjuster);
		}
	}
}
