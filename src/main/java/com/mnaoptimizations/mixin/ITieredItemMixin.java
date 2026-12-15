package com.mnaoptimizations.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mna.api.items.ITieredItem;
import com.mnaoptimizations.recipe.RecipeOutputIndex;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(value = ITieredItem.class, remap = false)
public interface ITieredItemMixin {
	@Inject(method = "resolveTier", at = @At("HEAD"), cancellable = true)
	private void mnaoptimizations$resolveTier(Level level, ItemStack stack, CallbackInfoReturnable<Integer> callback) {
		callback.setReturnValue(RecipeOutputIndex.resolveTier((ITieredItem<?>) this, level, stack));
	}
}
