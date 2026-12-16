/*
 * DisplayAdapter（leanback 电视版播放显示项列表适配器）。
 * 上游 5.1.6 无此文件（上游电视版没有播放显示项设置）；手机版 dex 里也没有。
 *
 * 来源：5.1.6 电视版 APK 经 JADX 全量反编译，
 *   ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/adapter/C0578l.java
 *   （R8 合并名 C0578l，本类去混淆改名），1:1 还原：
 *   5 项标签按顺序取 R.string.play_time / play_netspeed / play_duration /
 *   play_video_title / play_mini_progress；勾选态按位置读
 *   display_time / display_speed / display_duration / display_video_title /
 *   display_mini_progress（Prefers 布尔，默认 false）；
 *   点按行 → 切换该位置的开关（dex U1.k case 1），全列表刷新；
 *   长按行 → 全部 5 项置为 !当前行取值（dex C0578l 内联长按监听），全列表刷新。
 * 行布局 adapter_display.xml：@id/select 行容器 + @id/text + @id/check
 * （MaterialCheckBox 本身 enabled=false / clickable=false，只作显示）。
 */
package com.fongmi.android.tv.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.databinding.AdapterDisplayBinding;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.catvod.utils.Prefers;

import java.util.ArrayList;
import java.util.List;

public class DisplayAdapter extends RecyclerView.Adapter<DisplayAdapter.ViewHolder> {

    private static final String[] KEYS = {"display_time", "display_speed", "display_duration", "display_video_title", "display_mini_progress"};
    private static final int[] LABELS = {R.string.play_time, R.string.play_netspeed, R.string.play_duration, R.string.play_video_title, R.string.play_mini_progress};

    private final List<String> mItems;

    public DisplayAdapter() {
        mItems = new ArrayList<>();
        for (int resId : LABELS) mItems.add(ResUtil.getString(resId));
    }

    private static boolean isChecked(int position) {
        return Prefers.getBoolean(KEYS[position], false);
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(AdapterDisplayBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.binding.text.setText(mItems.get(position));
        holder.binding.check.setChecked(isChecked(position));
        holder.binding.select.setOnClickListener(v -> {
            Prefers.put(KEYS[position], !isChecked(position));
            notifyItemRangeChanged(0, getItemCount());
        });
        holder.binding.select.setOnLongClickListener(v -> {
            boolean value = !isChecked(position);
            for (String key : KEYS) Prefers.put(key, value);
            notifyItemRangeChanged(0, getItemCount());
            return true;
        });
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final AdapterDisplayBinding binding;

        public ViewHolder(@NonNull AdapterDisplayBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
