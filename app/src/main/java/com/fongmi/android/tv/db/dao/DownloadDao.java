/*
 * DownloadDao — OKTV 5.1.6 稳定分支新增，手机版与电视版 dex 里都有对应的
 *   Room 实现类（表名 Download）。上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 手机版 APK 经 JADX 0.8.0 全量反编译得到的 DAO 调用点
 *   （bean/Download.java 的 get/delete/clear/save）与 dex 里的 SQL 原文：
 *   SELECT * FROM Download ORDER BY createTime DESC、
 *   DELETE FROM Download、DELETE FROM Download WHERE id = ?
 *   （分别见 dex 的 O5/C0149q.java case 10/11 与 M5/j.java case 2）。
 *   SQL 是 dex 原文，DAO 接口本身是按仓库惯例（HistoryDao / BaseDao）还原的，
 *   不是 dex 原文照抄（dex 里只有 Room 生成的实现类，没有 DAO 源码）。
 *
 * ~~仍缺什么（TODO）：AppDatabase 接线未做~~ ✅ 已接线（2026-12-09）：
 *   AppDatabase 的 @Database entities 已加 Download.class，并加了
 *   public abstract DownloadDao getDownloadDao()；版本 35 -> 36，
 *   MIGRATION_35_36 建 Download 表（见 bean/Download.java 文件头 TODO 1
 *   与 RESTORE-5.1.6.md §9.12）。
 */
package com.fongmi.android.tv.db.dao;

import androidx.room.Dao;
import androidx.room.Query;

import com.fongmi.android.tv.bean.Download;

import java.util.List;

@Dao
public abstract class DownloadDao extends BaseDao<Download> {

    @Query("SELECT * FROM Download ORDER BY createTime DESC")
    public abstract List<Download> findAll();

    @Query("DELETE FROM Download WHERE id = :id")
    public abstract void deleteById(String id);

    @Query("DELETE FROM Download")
    public abstract void deleteAll();
}
