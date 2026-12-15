package com.mnaoptimizations.spell;

import com.mna.api.spells.base.ISpellComponent;

public record CachedSpellPart(ISpellComponent component, String searchName, String sortName) {
}
