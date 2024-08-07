package me.filmemo.filmemopro.db;

import java.util.UUID;

/**
 * @author Taras Kortunov 2019-04-14
 */
public class PrimaryKeyGenerator {

    public static String nextKey() {
        return UUID.randomUUID().toString();
    }

}
