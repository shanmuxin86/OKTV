/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/bean/Tv.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.bean;

import android.text.TextUtils;

import org.simpleframework.xml.Attribute;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;
import org.simpleframework.xml.Text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Root(name = "tv", strict = false)
public class Tv {

    @Attribute(name = "date", required = false)
    private String date;

    @ElementList(entry = "channel", required = false, inline = true)
    private List<Channel> channel;

    @ElementList(entry = "programme", required = false, inline = true)
    private List<Programme> programme;

    public String getDate() {
        return TextUtils.isEmpty(date) ? "" : date;
    }

    public List<Channel> getChannel() {
        return channel == null ? Collections.emptyList() : channel;
    }

    public List<Programme> getProgramme() {
        return programme == null ? Collections.emptyList() : programme;
    }

    @Root(name = "channel")
    public static class Channel {

        @Attribute(name = "id", required = false)
        private String id;

        @Element(name = "icon", required = false)
        private Icon icon;

        @ElementList(entry = "display-name", required = false, inline = true)
        private List<DisplayName> displayName;

        public String getId() {
            return TextUtils.isEmpty(id) ? "" : id;
        }

        private Icon getIcon() {
            return icon == null ? new Icon() : icon;
        }

        public List<DisplayName> getDisplayName() {
            return displayName == null ? new ArrayList<>() : displayName;
        }

        public String getSrc() {
            return getIcon().getSrc();
        }

        public boolean hasSrc() {
            return !getIcon().getSrc().isEmpty();
        }
    }

    @Root(name = "programme")
    public static class Programme {

        @Attribute(name = "start", required = false)
        private String start;

        @Attribute(name = "stop", required = false)
        private String stop;

        @Attribute(name = "channel", required = false)
        private String channel;

        @Element(name = "title", required = false)
        private String title;

        public String getStart() {
            return TextUtils.isEmpty(start) ? "" : start;
        }

        public String getStop() {
            return TextUtils.isEmpty(stop) ? "" : stop;
        }

        public String getChannel() {
            return TextUtils.isEmpty(channel) ? "" : channel;
        }

        public String getTitle() {
            return TextUtils.isEmpty(title) ? "" : title;
        }
    }

    @Root(name = "icon")
    public static class Icon {

        @Attribute(name = "src")
        private String src;

        public String getSrc() {
            return TextUtils.isEmpty(src) ? "" : src;
        }
    }

    @Root(name = "display-name")
    public static class DisplayName {

        @Text
        private String text;

        public String getText() {
            return TextUtils.isEmpty(text) ? "" : text;
        }
    }
}
