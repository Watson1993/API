package com.runemate.game.api.hybrid.cache.loaders;

import com.runemate.game.api.hybrid.cache.*;
import com.runemate.game.api.hybrid.cache.elements.*;
import com.runemate.game.cache.item.*;
import java.util.*;

public class ObjectDefinitionLoader extends SerializedFileLoader<CacheObjectDefinition> {

    public ObjectDefinitionLoader() {
        super(CacheIndex.CONFIGS.getId());
    }

    @Override
    protected CacheObjectDefinition construct(int entry, int file, Map<String, Object> arguments) {
        return new CacheObjectDefinition(file);
    }
}
