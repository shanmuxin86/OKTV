/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: thunder/src/main/java/com/xunlei/downloadlib/parameter/XLTaskInfo.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.xunlei.downloadlib.parameter;

public class XLTaskInfo {

    public String mCid;
    public String mFileName;
    public String mGcid;
    public int mAddedHighSourceState;
    public int mAdditionalResCount;
    public int mAdditionalResType;
    public int mDcdnState;
    public int mErrorCode;
    public int mInfoLen;
    public int mLanPeerResState;
    public int mOriginErrcode;
    public int mQueryIndexStatus;
    public int mTaskStatus;
    public long mAdditionalResDCDNBytes;
    public long mAdditionalResDCDNSpeed;
    public long mAdditionalResPeerBytes;
    public long mAdditionalResPeerSpeed;
    public long mAdditionalResVipRecvBytes;
    public long mAdditionalResVipSpeed;
    public long mCheckedSize;
    public long mDownloadFileCount;
    public long mDownloadSize;
    public long mDownloadSpeed;
    public long mFileSize;
    public long mOriginRecvBytes;
    public long mOriginSpeed;
    public long mP2PRecvBytes;
    public long mP2PSpeed;
    public long mP2SRecvBytes;
    public long mP2SSpeed;
    public long mScdnRecvBytes;
    public long mScdnSpeed;
    public long mTaskId;
    public long mTotalFileCount;

    public int getTaskStatus() {
        return mTaskStatus;
    }

    public void setTaskStatus(int taskStatus) {
        this.mTaskStatus = taskStatus;
    }

    public String getErrorMsg() {
        return ErrorCode.get(mErrorCode);
    }
}
