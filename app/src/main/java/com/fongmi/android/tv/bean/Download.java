/*
 * Download — OKTV 5.1.6 稳定分支新增的下载记录模型，手机版与电视版 dex 里都有此类
 *   （两版除混淆名不同外逻辑一致），说明它属于 main 源码集。上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 手机版 APK（SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17）
 *   经 JADX 0.8.0 全量反编译：
 *   ~/workspace/rea-apk/jadx/mobile/sources/com/fongmi/android/tv/bean/Download.java
 *   字段与方法完整还原，无 JADX 错误（mobile.log 里无本类报错）。
 *   Room 持久化由 dex 的 AppDatabase_Impl 佐证：表名 Download，
 *   SQL 为 SELECT * FROM Download ORDER BY createTime DESC /
 *   DELETE FROM Download / DELETE FROM Download WHERE id = ?
 *   （见 db/dao/DownloadDao.java）。
 *
 * 还原说明：
 *   1. dex 的 Download.java 上没有 Room 注解（jadx 对本 APK 的 Room 注解
 *      均未显示——dex 的 History.java 同样看不到 @Entity，但它确是实体），
 *      此处按仓库惯例（History.java）补 @Entity / @PrimaryKey。
 *      id = md5(url)，createTime 建记录时取当前时间。
 *   2. id 的生成用 dex 的混淆库方法 p027d4.c.g(String)（MD5）；
 *      仓库里没有共用的 md5 工具，此处写了一个私有的 md5()，
 *      与 service/DownloadService.java 里的同名方法各自独立
 *      （dex 两处用的也是同一个库方法）。十六进制是否补前导零未从 dex
 *      完全确认，不影响本分支内自洽。
 *   3. 读写走 AppDatabase.get().getDownloadDao()（见 DownloadDao.java）。
 *
 * 仍缺什么（TODO）：
 *   1. ~~AppDatabase 接线未做~~ ✅ 已接线（2026-12-09，见 RESTORE-5.1.6.md §9.12）：
 *      AppDatabase entities 已加 Download.class，getDownloadDao() 已加；
 *      版本 35 -> 36，MIGRATION_35_36 建 Download 表。决策依据：上游的 schema
 *      35.json 里没有 Download 表，而 APK 的 AppDatabase_Impl 表清单里有
 *      Download（Keep/Site/Live/Track/Config/Device/History/Download）；
 *      dex 里看不到 APK 的数据库版本号，本分支是重建开源分支、不是原 APK
 *      的升级包，故升到 36 而不是沿用 35。36.json 待首次编译时由 Room 生成。
 *   2. 本类的调用方（谁 new Download(...) 写记录）在全 dex 里没有找到：
 *      下载任务由 JeffMony VideoDownloader 建，Download 记录的写入入口未知，
 *      可能在未反编译的 44 个错误类里，或在 VideoActivity 详情页的下载入口处。
 *      见 ~/workspace/rea-apk/jadx/report-download.md。
 *
 * 反编译可信度：字段与方法完整还原（构造器、6 个静态方法、getter/setter、
 *   toString 共 20 个方法）；Room 注解与 DAO 接线是按仓库惯例与 dex SQL 还原的，
 *   不是 dex 原文照抄。
 */
package com.fongmi.android.tv.bean;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.db.AppDatabase;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.List;

@Entity
public class Download {

    @SerializedName("createTime")
    private long createTime;

    @SerializedName("header")
    private String header;

    @NonNull
    @PrimaryKey
    @SerializedName("id")
    private String id;

    @SerializedName("url")
    private String url;

    @SerializedName("vodName")
    private String vodName;

    @SerializedName("vodPic")
    private String vodPic;

    public Download(String vodName, String vodPic, String url, String header) {
        this.id = md5(url);
        this.vodName = vodName;
        this.vodPic = vodPic;
        this.url = url;
        this.header = header;
        setCreateTime(System.currentTimeMillis());
    }

    public static List<Download> arrayFrom(String json) {
        List<Download> list = App.gson().fromJson(json, new TypeToken<List<Download>>() {
        }.getType());
        return list == null ? Collections.emptyList() : list;
    }

    public static void clear() {
        AppDatabase.get().getDownloadDao().deleteAll();
    }

    // dex 原文：先对入参做 md5 再按 id 删除，故入参是 url，不是 id。
    public static void delete(String url) {
        AppDatabase.get().getDownloadDao().deleteById(md5(url));
    }

    public static void delete(Download download) {
        AppDatabase.get().getDownloadDao().deleteById(download.getId());
    }

    public static List<Download> get() {
        return AppDatabase.get().getDownloadDao().findAll();
    }

    public static Download objectFrom(String json) {
        return App.gson().fromJson(json, Download.class);
    }

    public long getCreateTime() {
        return createTime;
    }

    public String getHeader() {
        return header;
    }

    public String getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public String getVodName() {
        return vodName;
    }

    public String getVodPic() {
        return vodPic;
    }

    public Download save() {
        AppDatabase.get().getDownloadDao().insertOrUpdate(this);
        return this;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setHeader(String header) {
        this.header = header;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setVodName(String vodName) {
        this.vodName = vodName;
    }

    public void setVodPic(String vodPic) {
        this.vodPic = vodPic;
    }

    @Override
    public String toString() {
        return App.gson().toJson(this);
    }

    public Download delete() {
        AppDatabase.get().getDownloadDao().deleteById(getId());
        return this;
    }

    // 还原 dex 的 p027d4.c.g(String)：MD5 十六进制。见文件头说明 2。
    private static String md5(String text) {
        try {
            return new BigInteger(1, MessageDigest.getInstance("MD5").digest(text.getBytes("UTF-8"))).toString(16);
        } catch (Exception e) {
            return text;
        }
    }
}
