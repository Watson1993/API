package com.runemate.game.api.hybrid.cache.loaders;

import com.runemate.game.api.hybrid.cache.*;
import com.runemate.game.api.hybrid.cache.elements.*;
import com.runemate.game.cache.item.*;
import java.util.*;

public class CombatGaugeDefinitionLoader extends SerializedFileLoader<CacheCombatGaugeDefinition> {

    public CombatGaugeDefinitionLoader() {
        super(CacheIndex.CONFIGS.getId());
    }

    @Override
    protected CacheCombatGaugeDefinition construct(int entry, int file, Map<String, Object> arguments) {
        return new CacheCombatGaugeDefinition(file);
    }
}
