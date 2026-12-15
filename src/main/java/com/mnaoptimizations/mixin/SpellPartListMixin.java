package com.mnaoptimizations.mixin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mna.Registries;
import com.mna.api.capabilities.IPlayerRoteSpells;
import com.mna.api.spells.SpellCraftingContext;
import com.mna.api.spells.base.ISpellComponent;
import com.mna.api.spells.parts.Modifier;
import com.mna.api.spells.parts.Shape;
import com.mna.api.spells.parts.SpellEffect;
import com.mna.gui.widgets.SpellPartList;
import com.mna.recipes.ItemAndPatternRecipe;
import com.mnaoptimizations.spell.CachedSpellPart;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Recipe;

@Mixin(value = SpellPartList.class, remap = false)
public abstract class SpellPartListMixin {
	@Shadow
	private IPlayerRoteSpells rote;

	@Shadow
	private boolean roteOnly;

	@Shadow
	private int tier;

	@Shadow
	private boolean includeModifiers;

	@Shadow
	private String searchTerm;

	@Shadow
	private Consumer<Shape> shapeClick;

	@Shadow
	private Consumer<SpellEffect> componentClick;

	@Shadow
	private Consumer<Modifier> modifierClick;

	@Shadow
	private <T extends ISpellComponent> void addIconsForAll(Collection<T> components, Consumer<ISpellComponent> clickHandler) {
	}

	@Unique
	private List<CachedSpellPart> mnaoptimizations$shapes;

	@Unique
	private List<CachedSpellPart> mnaoptimizations$effects;

	@Unique
	private List<CachedSpellPart> mnaoptimizations$modifiers;

	@Unique
	private boolean mnaoptimizations$ready;

	@Inject(method = "reInit", at = @At("HEAD"), cancellable = true)
	private void mnaoptimizations$reInit(String term, CallbackInfo callback) {
		this.searchTerm = term;
		String normalizedTerm = term == null ? "" : term.toLowerCase(Locale.ROOT);
		if (!this.mnaoptimizations$ready) {
			this.mnaoptimizations$shapes = this.mnaoptimizations$collect(Registries.Shape.get().getValues());
			this.mnaoptimizations$effects = this.mnaoptimizations$collect(Registries.SpellEffect.get().getValues());
			if (this.includeModifiers) {
				this.mnaoptimizations$modifiers = this.mnaoptimizations$collect(Registries.Modifier.get().getValues());
			}
			this.mnaoptimizations$ready = true;
		}
		this.addIconsForAll(
			this.mnaoptimizations$filter(this.mnaoptimizations$shapes, normalizedTerm),
			component -> this.shapeClick.accept((Shape) component)
		);
		this.addIconsForAll(
			this.mnaoptimizations$filter(this.mnaoptimizations$effects, normalizedTerm),
			component -> this.componentClick.accept((SpellEffect) component)
		);
		if (this.includeModifiers) {
			this.addIconsForAll(
				this.mnaoptimizations$filter(this.mnaoptimizations$modifiers, normalizedTerm),
				component -> this.modifierClick.accept((Modifier) component)
			);
		}
		callback.cancel();
	}

	@Unique
	private List<CachedSpellPart> mnaoptimizations$collect(Collection<? extends ISpellComponent> components) {
		List<CachedSpellPart> cached = new ArrayList<>();
		for (ISpellComponent component : components) {
			if (!this.mnaoptimizations$isListed(component)) {
				continue;
			}
			String key = component.getRegistryName().toString();
			String sortName = Component.translatable(key).getString();
			String searchName = I18n.get(key).toLowerCase(Locale.ROOT);
			cached.add(new CachedSpellPart(component, searchName, sortName));
		}
		cached.sort(Comparator.comparing(CachedSpellPart::sortName));
		return cached;
	}

	@Unique
	private boolean mnaoptimizations$isListed(ISpellComponent component) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (!player.isCreative() && this.roteOnly && !this.rote.isRote(component)) {
			return false;
		}
		if (!this.roteOnly && component.isSilverSpell()) {
			return false;
		}
		boolean craftable = component.isCraftable(new SpellCraftingContext(player));
		Optional<? extends Recipe<?>> found = minecraft.level.getRecipeManager().byKey(component.getRegistryName());
		if (found.isPresent() && found.get() instanceof ItemAndPatternRecipe patternRecipe) {
			craftable = craftable && patternRecipe.getTier() <= this.tier;
		}
		return craftable;
	}

	@Unique
	private List<ISpellComponent> mnaoptimizations$filter(List<CachedSpellPart> parts, String normalizedTerm) {
		List<ISpellComponent> matches = new ArrayList<>();
		for (CachedSpellPart part : parts) {
			if (part.searchName().contains(normalizedTerm)) {
				matches.add(part.component());
			}
		}
		return matches;
	}
}
