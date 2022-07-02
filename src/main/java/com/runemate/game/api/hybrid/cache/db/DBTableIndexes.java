package com.runemate.game.api.hybrid.cache.db;

import com.runemate.game.api.hybrid.cache.loaders.*;
import com.runemate.game.cache.*;
import java.io.*;

public class DBTableIndexes {

    private static final DBTableIndexLoader LOADER = new DBTableIndexLoader();

    public static DBTableIndex load(int index) {
        try {
            return LOADER.load(JS5CacheController.getLargestJS5CacheController(), 0, index);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

}
