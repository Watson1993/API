package com.runemate.game.api.hybrid.cache.configs;

import com.google.common.cache.*;
import com.runemate.game.api.hybrid.cache.*;
import com.runemate.game.api.hybrid.cache.loaders.*;
import java.io.*;
import java.util.concurrent.*;

public class DBRows {

    private static final DBRowLoader LOADER = new DBRowLoader();
    private static final Cache<Integer, DBRowDefinition> CACHE = CacheBuilder.newBuilder()
        .maximumSize(100)
        .expireAfterAccess(5, TimeUnit.MINUTES)
        .build();

    public static DBRowDefinition load(int table) {
        if (table >= 0) {
            DBRowDefinition def = CACHE.getIfPresent(table);
            if (def == null) {
                try {
                    def = LOADER.load(ConfigType.DBTABLE, table);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (def != null) {
                CACHE.put(table, def);
            }
            return def;
        }
        return null;
    }

}
