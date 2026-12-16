/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/leanback/java/com/fongmi/android/tv/utils/PartUtil.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PartUtil {

    private static final Pattern PATTERN_SEASON = Pattern.compile("^(.*?)第");
    private static final Pattern PATTERN_YEAR = Pattern.compile("^(.*)(19|20)\\d{2}$");

    public static List<String> split(String text) {
        Set<String> items = new LinkedHashSet<>();
        String[] rawSplits;
        if (text.contains("：")) rawSplits = text.split("：");
        else if (text.contains("第") && text.contains("季")) rawSplits = extractSeason(text);
        else if (text.contains("(")) rawSplits = new String[]{text.split(Pattern.quote("("))[0]};
        else if (text.contains(" ")) rawSplits = text.split(" ");
        else rawSplits = extractYear(text);
        items.add(text);
        Arrays.stream(rawSplits).map(String::trim).map(s -> s.contains(" ") ? s.split(" ")[0].trim() : s).filter(s -> !s.isEmpty()).forEach(items::add);
        return new ArrayList<>(items);
    }

    private static String[] extractSeason(String text) {
        Matcher matcher = PATTERN_SEASON.matcher(text);
        if (matcher.find()) {
            String s = matcher.group(1).trim();
            if (!s.isEmpty()) return new String[]{s};
        }
        return Arrays.stream(text.split("第")).filter(s -> !s.isEmpty() && !s.contains("季")).toArray(String[]::new);
    }

    private static String[] extractYear(String text) {
        Matcher matcher = PATTERN_YEAR.matcher(text);
        if (matcher.find()) {
            String s = matcher.group(1).trim();
            if (!s.isEmpty()) return new String[]{s};
        }
        return new String[0];
    }
}
