/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/leanback/java/com/fongmi/android/tv/bean/Cache.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.bean;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cache {

    private final Map<String, List<Filter>> cache;

    private static class Loader {
        static volatile Cache INSTANCE = new Cache();
    }

    private static Cache get() {
        return Loader.INSTANCE;
    }

    public Cache() {
        cache = new HashMap<>();
    }

    public void put(Result result) {
        if (result == null) return;
        result.getTypes().forEach(type -> get().cache.put(type.getTypeId(), type.getFilters()));
    }

    public static List<Filter> get(Class type) {
        return get(type.getTypeId());
    }

    public static List<Filter> get(String typeId) {
        List<Filter> filters = get().cache.get(typeId);
        return filters == null ? Collections.emptyList() : filters;
    }

    public static List<Filter> copy(String typeId) {
        List<Filter> filters = get().cache.get(typeId);
        if (filters == null) return Collections.emptyList();
        return filters.stream().map(Filter::copy).toList();
    }

    public static Cache clear() {
        get().cache.clear();
        return get();
    }
}
