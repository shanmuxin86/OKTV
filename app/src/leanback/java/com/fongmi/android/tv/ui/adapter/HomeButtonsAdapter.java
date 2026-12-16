/*
 * HomeButtonsAdapter（leanback 电视版首页按钮列表适配器）。
 * 上游 5.1.6 无此文件；手机版 dex 里也没有（电视版独有）。
 *
 * 来源：5.1.6 电视版 APK 经 JADX 全量反编译，
 *   ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/adapter/C0570d.java
 *   （R8 合并名 C0570d，本类去混淆改名），1:1 还原：
 *   列表 = Button.sortedAll()；行 adapter_buttons.xml；
 *   勾选态 = Button.getButtonsMap() 是否含该 id；
 *   点按行 → 切换单个按钮启用（dex Q3.a case 16：map 里有则删、无则加，
 *     再按当前顺序重存 home_button，全列表刷新）；
 *   长按行 → 全部切换（dex Q3.b case 4：当前行已启用则全禁（存空 map），
 *     未启用则全启（存全部列表的 map），全列表刷新）；
 *   点下箭头 → 该行下移一位（dex b case 0：仅当不是最后一行；重存
 *     home_button_sorted，全列表刷新，下箭头跟随获焦）；
 *   点上箭头 → 该行上移一位（dex b default：仅当不是第一行；同上，
 *     上箭头跟随获焦）；
 *   上移/下移后同时按新顺序重存 home_button（dex C0570d.b(list, map)）。
 *   upFocus / downFocus：上移/下移后获焦的行位置（dex C0570d.b/c，初始 -1）。
 * 行文字在 dex onBind 里被强制设为 Gravity.START（8388611），覆盖布局
 * 的 center，照此还原。
 */
package com.fongmi.android.tv.ui.adapter;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fongmi.android.tv.bean.Button;
import com.fongmi.android.tv.databinding.AdapterButtonsBinding;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HomeButtonsAdapter extends RecyclerView.Adapter<HomeButtonsAdapter.ViewHolder> {

    private List<Button> mItems;
    private int upFocus = -1;
    private int downFocus = -1;

    public HomeButtonsAdapter() {
        mItems = Button.sortedAll();
    }

    private static boolean isChecked(Button button) {
        return Button.getButtonsMap().containsKey(button.getId());
    }

    private static void saveEnabled(List<Button> list, Map<Integer, Button> map) {
        ArrayList<Button> filtered = new ArrayList<>();
        for (Button button : list) {
            if (map.containsKey(button.getId())) filtered.add(button);
        }
        Button.save(Button.getMap(filtered));
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(AdapterButtonsBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Button button = mItems.get(position);
        holder.binding.text.setText(button.getName());
        holder.binding.check.setChecked(isChecked(button));
        holder.binding.text.setGravity(Gravity.START);
        holder.binding.select.setOnClickListener(v -> toggle(button));
        holder.binding.select.setOnLongClickListener(v -> toggleAll(button));
        holder.binding.down.setOnClickListener(v -> moveDown(position));
        holder.binding.up.setOnClickListener(v -> moveUp(position));
        if (upFocus == position) {
            holder.binding.up.requestFocus();
        } else if (downFocus == position) {
            holder.binding.down.requestFocus();
        }
    }

    private void toggle(Button button) {
        Map<Integer, Button> map = Button.getButtonsMap();
        if (isChecked(button)) {
            map.remove(button.getId());
        } else {
            map.put(button.getId(), button);
        }
        saveEnabled(mItems, map);
        notifyItemRangeChanged(0, getItemCount());
    }

    private boolean toggleAll(Button button) {
        Map<Integer, Button> map = new LinkedHashMap<>();
        if (!isChecked(button)) map = Button.getMap(mItems);
        Button.save(map);
        notifyItemRangeChanged(0, getItemCount());
        return true;
    }

    private void moveDown(int position) {
        if (position == mItems.size() - 1) return;
        List<Button> sorted = Button.sortedAll();
        Button button = sorted.remove(position);
        sorted.add(position + 1, button);
        Button.saveSorted(Button.getMap(sorted));
        mItems = Button.sortedAll();
        saveEnabled(mItems, Button.getButtonsMap());
        downFocus = position + 1;
        upFocus = -1;
        notifyItemRangeChanged(0, getItemCount());
    }

    private void moveUp(int position) {
        if (position == 0) return;
        List<Button> sorted = Button.sortedAll();
        Button button = sorted.remove(position);
        sorted.add(position - 1, button);
        Button.saveSorted(Button.getMap(sorted));
        mItems = Button.sortedAll();
        saveEnabled(mItems, Button.getButtonsMap());
        upFocus = position - 1;
        downFocus = -1;
        notifyItemRangeChanged(0, getItemCount());
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final AdapterButtonsBinding binding;

        public ViewHolder(@NonNull AdapterButtonsBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
