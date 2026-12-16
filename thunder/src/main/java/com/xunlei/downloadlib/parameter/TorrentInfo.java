/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: thunder/src/main/java/com/xunlei/downloadlib/parameter/TorrentInfo.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.xunlei.downloadlib.parameter;

import com.xunlei.downloadlib.Util;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class TorrentInfo {

    public TorrentFileInfo[] mSubFileInfo;
    public String mMultiFileBaseFolder;
    public boolean mIsMultiFiles;
    public String mInfoHash;
    public int mFileCount;
    public File mFile;

    public TorrentInfo(File file) {
        this.mFile = file;
    }

    public File getFile() {
        return mFile;
    }

    private List<TorrentFileInfo> getSubFileList() {
        return mSubFileInfo == null ? Collections.emptyList() : Arrays.asList(mSubFileInfo);
    }

    public List<TorrentFileInfo> getMedias() {
        return getSubFileList().stream().filter(item -> Util.isMedia(item.getExt(), item.getFileSize())).map(item -> item.file(getFile())).sorted().toList();
    }
}
