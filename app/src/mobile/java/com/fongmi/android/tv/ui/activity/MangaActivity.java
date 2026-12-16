/*
 * MangaActivity — OKTV 5.1.6 稳定分支，手机版独有（leanback APK 的 dex 里没有此类）。
 * 上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 手机版 APK（SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17）
 *   经 JADX 0.8.0 全量反编译：
 *   ~/workspace/rea-apk/jadx/mobile/sources/com/fongmi/android/tv/ui/activity/MangaActivity.java
 *   无 JADX 错误（mobile.log 里无本类报错）。
 *
 * 反编译结论：dex 里就是空壳——全类只有 1 个方法（getBinding()，dex 名 M()）、
 *   0 个字段、0 个内部类；getBinding() 直接返回 null，没有 initView / initEvent /
 *   setSupportActionBar 等任何其他 override，也没有显式构造器。
 *   全 dex 检索没有任何类引用 MangaActivity（只有它自己与 manifest 声明），
 *   布局文件也没有对应的 activity_manga.xml。
 *   注意：按仓库 BaseActivity.onCreate() 的流程，getBinding() 返回 null 会在
 *   setContentView(getBinding().getRoot()) 处空指针——dex 的 BaseActivity
 *   同样是 setContentView(M().getRoot())，所以启动本 Activity 在 APK 里
 *   同样会崩溃。这是一个占位 Activity，不是“逻辑待恢复”，不要给它编逻辑。
 *   桩文件头里曾推测的 O(Bundle)/q() 等方法在 dex 里不存在，已删除。
 *
 * 反编译可信度：完整确认为空壳（1 方法 / 0 字段）。
 */
package com.fongmi.android.tv.ui.activity;

import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.ui.base.BaseActivity;

public class MangaActivity extends BaseActivity {

    // JADX 方法：M() = getBinding()，dex 原文直接返回 null。本类没有其他方法。
    @Override
    protected ViewBinding getBinding() {
        return null;
    }
}
