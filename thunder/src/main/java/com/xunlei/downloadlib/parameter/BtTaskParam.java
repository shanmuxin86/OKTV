/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: thunder/src/main/java/com/xunlei/downloadlib/parameter/BtTaskParam.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.xunlei.downloadlib.parameter;

public class BtTaskParam {

    public int mSeqId;
    public int mCreateMode;
    public int mMaxConcurrent;
    public String mFilePath;
    public String mTorrentPath;

    public void setSeqId(int seqId) {
        this.mSeqId = seqId;
    }

    public void setCreateMode(int createMode) {
        this.mCreateMode = createMode;
    }

    public void setMaxConcurrent(int maxConcurrent) {
        this.mMaxConcurrent = maxConcurrent;
    }

    public void setFilePath(String filePath) {
        this.mFilePath = filePath;
    }

    public void setTorrentPath(String torrentPath) {
        this.mTorrentPath = torrentPath;
    }
}
