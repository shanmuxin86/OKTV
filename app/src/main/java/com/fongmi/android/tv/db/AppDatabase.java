/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/db/AppDatabase.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header
 * and one OKTV addition (2026-12-09): the Download entity + getDownloadDao()
 * (dex AppDatabase_Impl table list has Download as the 8th table; upstream
 * 35.json has only 7), VERSION 35 -> 36 and MIGRATION_35_36 (see
 * RESTORE-5.1.6.md §9.12); backup() aligned to dex 2026-12-14 (file name
 * tv-yyyyMMddHHmm.bk.gz, keep newest 5, success(String) carries the file
 * path; dex U3/g.java case 3, see §9.23). Known APK-vs-upstream differences are listed in
 * RESTORE-5.1.6.md, not silently patched here. Do NOT merge FongMi/TV 5.9.3
 * features into it.
 */
package com.fongmi.android.tv.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.bean.Backup;
import com.fongmi.android.tv.bean.Config;
import com.fongmi.android.tv.bean.Device;
import com.fongmi.android.tv.bean.Download;
import com.fongmi.android.tv.bean.History;
import com.fongmi.android.tv.bean.Keep;
import com.fongmi.android.tv.bean.Live;
import com.fongmi.android.tv.bean.Site;
import com.fongmi.android.tv.bean.Track;
import com.fongmi.android.tv.db.dao.ConfigDao;
import com.fongmi.android.tv.db.dao.DeviceDao;
import com.fongmi.android.tv.db.dao.DownloadDao;
import com.fongmi.android.tv.db.dao.HistoryDao;
import com.fongmi.android.tv.db.dao.KeepDao;
import com.fongmi.android.tv.db.dao.LiveDao;
import com.fongmi.android.tv.db.dao.SiteDao;
import com.fongmi.android.tv.db.dao.TrackDao;
import com.fongmi.android.tv.utils.FileUtil;
import com.github.catvod.utils.Path;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Database(entities = {Keep.class, Site.class, Live.class, Track.class, Config.class, Device.class, History.class, Download.class}, version = AppDatabase.VERSION)
public abstract class AppDatabase extends RoomDatabase {

    // OKTV: 35 -> 36 — Download 表是 APK 独有（上游 35.json 无此表，dex
    // AppDatabase_Impl 表清单第 8 位是 Download）。APK 自己的数据库版本号 dex
    // 看不出；本分支是重建开源分支、不是原 APK 的升级包，故升到 36 而不是沿用 35。
    public static final int VERSION = 36;
    public static final String NAME = "tv";
    public static final String SYMBOL = "@@@";

    private static volatile AppDatabase instance;

    public static synchronized AppDatabase get() {
        if (instance == null) instance = create(App.get());
        return instance;
    }

    public static void backup() {
        backup(new com.fongmi.android.tv.impl.Callback());
    }

    public static void backup(com.fongmi.android.tv.impl.Callback callback) {
        App.execute(() -> {
            // OKTV: dex U3/g case 3 文件名 tv-yyyyMMddHHmm.bk（上游
            // tv-yyyy-MM-dd.bk）；成功回调 dex 是 Z(文件路径 + ".gz")
            // （x3/a case 0），push_restore 推送要用路径，故 success()
            // 与 success(String) 都回调，旧调用方只覆写 success() 不受
            // 影响。
            File file = new File(Path.tv(), "tv-" + new SimpleDateFormat("yyyyMMddHHmm", Locale.getDefault()).format(new Date()) + ".bk");
            Backup backup = Backup.create();
            if (backup.getConfig().isEmpty()) {
                App.post(callback::error);
            } else {
                Path.write(file, backup.toString().getBytes());
                FileUtil.gzipCompress(file);
                App.post(() -> {
                    callback.success();
                    callback.success(file.getAbsolutePath() + ".gz");
                });
                cleanOld();
            }
        });
    }

    public static void restore(File file, com.fongmi.android.tv.impl.Callback callback) {
        App.execute(() -> {
            File restore = Path.cache("restore");
            FileUtil.gzipDecompress(file, restore);
            Backup backup = Backup.objectFrom(Path.read(restore));
            if (backup.getConfig().isEmpty()) {
                App.post(callback::error);
            } else {
                backup.restore();
                Path.clear(restore);
                App.post(callback::success);
            }
        });
    }

    private static void cleanOld() {
        // OKTV: dex U3/g case 3 按文件名升序删到只剩 5 份（上游按
        // lastModified 降序保留 7 份）；文件名含时间戳，升序即旧→新。
        List<File> items = new ArrayList<>();
        File[] files = Path.tv().listFiles();
        if (files == null) files = new File[0];
        for (File file : files) if (file.getName().startsWith("tv-") && file.getName().endsWith(".bk.gz")) items.add(file);
        items.sort((f1, f2) -> f1.getName().compareTo(f2.getName()));
        int size = items.size() - 5;
        for (int i = 0; i < size; i++) Path.clear(items.get(i));
    }

    private static AppDatabase create(Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, NAME)
                .addMigrations(Migrations.MIGRATION_30_31)
                .addMigrations(Migrations.MIGRATION_31_32)
                .addMigrations(Migrations.MIGRATION_32_33)
                .addMigrations(Migrations.MIGRATION_33_34)
                .addMigrations(Migrations.MIGRATION_34_35)
                .addMigrations(Migrations.MIGRATION_35_36)
                .fallbackToDestructiveMigration(true)
                .allowMainThreadQueries().build();
    }

    public abstract KeepDao getKeepDao();

    public abstract SiteDao getSiteDao();

    public abstract LiveDao getLiveDao();

    public abstract TrackDao getTrackDao();

    public abstract ConfigDao getConfigDao();

    public abstract DeviceDao getDeviceDao();

    public abstract HistoryDao getHistoryDao();

    // OKTV: dex AppDatabase_Impl 有 8 个 DAO（第 8 个是 DownloadDao 的实现类
    // p173y3.k），上游只有 7 个。方法名按仓库惯例 getXxxDao()。
    public abstract DownloadDao getDownloadDao();
}
