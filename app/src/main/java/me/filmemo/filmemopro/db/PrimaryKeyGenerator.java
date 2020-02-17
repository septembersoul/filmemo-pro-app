package me.filmemo.filmemopro.db;

import java.util.UUID;

/**
 * @author Taras Kortunov 2019-04-14
 */
public class PrimaryKeyGenerator {
    
//    private static AtomicInteger counter = new AtomicInteger();

//    public static String nextKey() {
//        return System.currentTimeMillis()/1000+"-"+counter.addAndGet(1);
//    }

    public static String nextKey() {
        return UUID.randomUUID().toString();
    }

}
