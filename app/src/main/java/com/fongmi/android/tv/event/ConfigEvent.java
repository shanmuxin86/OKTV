/*
 * ConfigEvent — OKTV 5.1.6 稳定分支独有事件类，上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 APK（SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17）
 *   经 JADX 0.8.0 全量反编译（2026-12-08），证据：
 *   电视版 ~/workspace/rea-apk/jadx/leanback/sources/p152w3/d.java（+ 同目录 c.java，即 Type 枚举）
 *   手机版 ~/workspace/rea-apk/jadx/mobile/sources/p180z3/d.java（+ 同目录 c.java）
 *   两版 dex 描述符分别为 (Lw3/d;)V 与 (Lz3/d;)V 的 onConfigEvent 参数类型；w3/z3 均为
 *   R8 混淆后的 com.fongmi.android.tv.event 包（由 onServerEvent/onRefreshEvent 等
 *   已知事件方法的同包引用交叉验证，见分报告 report-leanback-configevent.md）。
 *
 * 判定：它不是项目里已存在的 8 个事件类中任何一个的改名/别名。8 个已存在类的字段与
 *   枚举均不匹配：RefreshEvent.Type 有 12 个值（CONFIG/VIDEO/HISTORY/KEEP/SIZE/WALL/
 *   LIVE/DETAIL/PLAYER/SUBTITLE/DANMAKU/VOD）且另有 path/vod 字段；ActionEvent 是
 *   String action；CastEvent 是 Config/Device/History；ErrorEvent 是 tag/type/msg；
 *   PlayerEvent 是 tag/int state；ScanEvent 是 String address；ServerEvent 是
 *   Type(3)/text/name；StateEvent 是 Type(3)。本类只有一个 Type 字段，Type 只有
 *   5 个值（见下），与上述全部不符；上游 5.1.6 锚点 0848ae16 的 event 包也只有
 *   那 8 个文件。因此按任务要求新建本文件，包路径与项目 event 包惯例一致。
 *
 * 名称说明：R8 混淆后原始类名不可恢复（无 mapping.txt），"ConfigEvent" 是按
 *   onConfigEvent 方法名推测的去混淆名（与 phase 2 两个 HomeActivity 桩的推测一致），
 *   不是 dex 证据；Type 枚举名与 5 个值（COMMON/VOD/LIVE/WALL/BOOT）是 dex 证据
 *   （枚举常量名未被混淆，见 c.java 静态初始化块）。
 *
 * 字段/方法清单（dex 证据，可信度见分报告）：
 *   Type 枚举：COMMON(0) VOD(1) LIVE(2) WALL(3) BOOT(4) —— 高置信，枚举常量名与
 *     顺序均见 c.java；leanback f18832i/f18833n/f18834o/f18835p/f18836q 与
 *     手机版 f20375i/f20376n/f20377o/f20378p/f20379q 一一对应。
 *   private final Type type —— 高置信，dex 唯一字段（leanback f18838a / 手机版 f20381a）。
 *   ConfigEvent(Type) 构造 —— 高置信，两版 dex 均有且仅有此一个构造。
 *   getType() —— 中置信：dex 无此方法（R8 混淆后字段被订阅方直接读取，如
 *     dVar.f18838a）；按项目同类事件类惯例（RefreshEvent/ServerEvent 均有 getType()）
 *     补写，行为与 dex 直接读字段等价。
 *   equals/hashCode/toString —— 高置信：dex 有生成式实现（单字段比较；toString 形如
 *     "d[a=<type>]"，属性名 "a" 为混淆名）。本文件按 Java 普通类还原，toString 写作
 *     "ConfigEvent[type=<type>]"；dex 显示的父类（leanback B0.AbstractC0017d /
 *     手机版 android.support.v4.media.session.h）不可信，疑为单字段值类
 *     （record/数据类）的反编译失真，本文件按项目惯例写普通类，不写 record。
 *   static vod() —— 高置信存在：手机版 dex 有静态方法 D()，体为
 *     EventBus.getDefault().post(new d(c.VOD))，且有 10 余处调用
 *     （p139t3/i、N3/d、S3/p 等配置加载类）；方法原名不可恢复，按 RefreshEvent
 *     惯例命名为 vod()。其余 4 个值的发送点在 dex 里均为直接 new d(<值>)，
 *     未见静态 helper，故本文件只保留 vod()，不补 common()/live()/wall()/boot()。
 *
 * 发送点（dex 证据，发送方属其他 workstream，本文件不改发送方）：
 *   电视版：SettingActivity 约 17 处 post new d(WALL)；L3/d:56 post new d(VOD)；
 *     p112q3/k:120-121 post new d(COMMON) 与 new d(WALL)。
 *   手机版：p139t3/k/e、S3/u 等 post COMMON/LIVE/WALL/BOOT；D()（即 vod()）多处调用。
 * 订阅方（dex EventBus 索引 w3/f.java / z3/f.java）：BaseActivity（两版）与
 *   SettingActivity（电视版）/ SettingFragment（手机版，S3/u）等，见分报告。
 */
package com.fongmi.android.tv.event;

import org.greenrobot.eventbus.EventBus;

import java.util.Arrays;

public class ConfigEvent {

    private final Type type;

    public static void vod() {
        EventBus.getDefault().post(new ConfigEvent(Type.VOD));
    }

    public ConfigEvent(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj != null && ConfigEvent.class == obj.getClass()) {
            return Arrays.equals(new Object[]{this.type}, new Object[]{((ConfigEvent) obj).type});
        }
        return false;
    }

    @Override
    public int hashCode() {
        return ConfigEvent.class.hashCode() + (Arrays.hashCode(new Object[]{this.type}) * 31);
    }

    @Override
    public String toString() {
        return "ConfigEvent[type=" + type + "]";
    }

    public enum Type {
        COMMON, VOD, LIVE, WALL, BOOT
    }
}
