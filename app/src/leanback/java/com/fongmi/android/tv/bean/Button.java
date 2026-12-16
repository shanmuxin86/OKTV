/*
 * Button（leanback 电视版首页按钮）—— OKTV 5.1.6 稳定分支独有，
 * 上游 5.1.6 全树无此文件，手机版 dex 里也没有（电视版独有）。
 *
 * 来源：5.1.6 电视版 APK（leanback-arm64_v8a）经 JADX 全量反编译（2026-12-08），
 *   ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/bean/Button.java
 *   （dex 原文 1:1 还原，仅做去混淆改名；R8 合并类的取值函数按项目等价物替换，
 *   见下；home_history_short 串已补进 leanback res/values/strings.xml 三语文件）。
 *
 * 去混淆映射（dex → 项目）：
 *   r7.g.t(key, def) → Prefers.getString(key, def)
 *   r7.g.I(value, key) → Prefers.put(key, value)（项目 Prefers.put 是 key 在前）
 *   com.bumptech.glide.f.z() → Prefers.getInt("home_ui", 1)
 *     （dex 里 home_ui 的取值函数；SettingCustomActivity.java 同款写法，默认 1）
 *   com.bumptech.glide.e.x(resId) → ResUtil.getString(resId)
 *
 * 配置键：
 *   home_button：已启用按钮的 id 列表（逗号分隔），默认按 home_ui 取
 *     homeUiSimple（home_ui==0）或 homeUiTvbox（home_ui!=0）；
 *   home_button_sorted：全部按钮的排序后 id 列表，默认 all（0..7）。
 *   注意：home_button 变化（增删/重排后重存）只通过 save()/saveSorted()
 *   写回；getButtons() 按 home_button 的顺序返回已启用按钮。
 */
package com.fongmi.android.tv.bean;

import android.text.TextUtils;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.catvod.utils.Prefers;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Button {

    private static String all = "0,1,2,3,4,5,6,7";
    private static List<Button> buttons = null;
    private static String homeUiSimple = "0,1,2,3,4,6,7";
    private static String homeUiTvbox = "1,2,3,4,6,7";
    public int id;
    public int resId;

    public Button(int i8, int i9) {
        this.id = i8;
        this.resId = i9;
    }

    public static List<Button> all() {
        List<Button> list = buttons;
        if (list != null) {
            return list;
        }
        ArrayList<Button> arrayList = new ArrayList<>();
        buttons = arrayList;
        arrayList.add(new Button(0, R.string.home_vod));
        buttons.add(new Button(1, R.string.home_live));
        buttons.add(new Button(2, R.string.home_search));
        buttons.add(new Button(3, R.string.home_keep));
        buttons.add(new Button(4, R.string.home_push));
        buttons.add(new Button(5, R.string.home_cast));
        buttons.add(new Button(6, R.string.home_history_short));
        buttons.add(new Button(7, R.string.home_setting));
        return buttons;
    }

    public static List<Button> getButtons() {
        String str = Prefers.getString("home_button", getDefaultButtons());
        if (TextUtils.isEmpty(str)) {
            return new ArrayList<>();
        }
        String[] split = str.split(",");
        ArrayList<Button> arrayList = new ArrayList<>();
        Map<Integer, Button> map = getMap(all());
        for (String s : split) {
            int i8 = Integer.parseInt(s);
            if (map.containsKey(i8)) {
                arrayList.add(map.get(i8));
            }
        }
        return arrayList;
    }

    public static Map<Integer, Button> getButtonsMap() {
        return getMap(getButtons());
    }

    public static String getDefaultButtons() {
        return Prefers.getInt("home_ui", 1) == 0 ? homeUiSimple : homeUiTvbox;
    }

    public static Map<Integer, Button> getMap(List<Button> list) {
        LinkedHashMap<Integer, Button> linkedHashMap = new LinkedHashMap<>();
        if (list.size() == 0) {
            return linkedHashMap;
        }
        for (int i8 = 0; i8 < list.size(); i8++) {
            Button button = list.get(i8);
            linkedHashMap.put(button.getId(), button);
        }
        return linkedHashMap;
    }

    public static boolean has(String str) {
        return Prefers.getString("home_button", getDefaultButtons()).contains(str);
    }

    public static void save(Map<Integer, Button> map) {
        ArrayList<Integer> arrayList = new ArrayList<>();
        if (map.size() > 0) {
            Iterator<Integer> it = map.keySet().iterator();
            while (it.hasNext()) {
                arrayList.add(it.next());
            }
        }
        Prefers.put("home_button", TextUtils.join(",", arrayList));
    }

    public static void saveSorted(Map<Integer, Button> map) {
        ArrayList<Integer> arrayList = new ArrayList<>();
        if (map.size() > 0) {
            Iterator<Integer> it = map.keySet().iterator();
            while (it.hasNext()) {
                arrayList.add(it.next());
            }
        }
        Prefers.put("home_button_sorted", TextUtils.join(",", arrayList));
    }

    public static List<Button> sortedAll() {
        String str = Prefers.getString("home_button_sorted", all);
        if (TextUtils.isEmpty(str)) {
            return all();
        }
        String[] split = str.split(",");
        ArrayList<Button> arrayList = new ArrayList<>();
        Map<Integer, Button> map = getMap(all());
        for (String s : split) {
            int i8 = Integer.parseInt(s);
            if (map.containsKey(i8)) {
                arrayList.add(map.get(i8));
            }
        }
        return arrayList;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return (obj instanceof Button) && getId() == ((Button) obj).getId();
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return ResUtil.getString(this.resId);
    }

    public int getResId() {
        return this.resId;
    }
}
