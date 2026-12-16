/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/mobile/java/com/fongmi/android/tv/ui/fragment/VodFragment.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header
 * and the OKTV home toolbar row (custom icon row instead of the upstream
 * MaterialToolbar + menu: searchInput/hot/search/searchIcon/keep/
 * download/history/expand/retry, home UI mode x0(), hot-word rotation,
 * logo click/long-click, 2026-12-14, see JADX-FULL-DECOMPILE.md
 * §14.3/§16/§20). Known APK-vs-upstream differences are listed in
 * RESTORE-5.1.6.md, not silently patched here. Do NOT merge FongMi/TV
 * 5.9.3 features into it.
 */
package com.fongmi.android.tv.ui.fragment;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewbinding.ViewBinding;
import androidx.viewpager.widget.ViewPager;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.Setting;
import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.bean.Class;
import com.fongmi.android.tv.bean.Config;
import com.fongmi.android.tv.bean.Result;
import com.fongmi.android.tv.bean.Site;
import com.fongmi.android.tv.bean.Value;
import com.fongmi.android.tv.bean.Word;
import com.fongmi.android.tv.databinding.FragmentVodBinding;
import com.fongmi.android.tv.event.CastEvent;
import com.fongmi.android.tv.event.ConfigEvent;
import com.fongmi.android.tv.event.RefreshEvent;
import com.fongmi.android.tv.event.StateEvent;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.impl.ConfigCallback;
import com.fongmi.android.tv.impl.FilterCallback;
import com.fongmi.android.tv.impl.SiteCallback;
import com.fongmi.android.tv.model.SiteViewModel;
import com.fongmi.android.tv.ui.activity.DownloadActivity;
import com.fongmi.android.tv.ui.activity.HistoryActivity;
import com.fongmi.android.tv.ui.activity.KeepActivity;
import com.fongmi.android.tv.ui.activity.SearchActivity;
import com.fongmi.android.tv.ui.activity.VideoActivity;
import com.fongmi.android.tv.ui.adapter.TypeAdapter;
import com.fongmi.android.tv.ui.base.BaseFragment;
import com.fongmi.android.tv.ui.dialog.FilterDialog;
import com.fongmi.android.tv.ui.dialog.HistoryDialog;
import com.fongmi.android.tv.ui.dialog.LinkDialog;
import com.fongmi.android.tv.ui.dialog.ReceiveDialog;
import com.fongmi.android.tv.ui.dialog.SiteDialog;
import com.fongmi.android.tv.ui.dialog.TypeDialog;
import com.fongmi.android.tv.utils.FileChooser;
import com.fongmi.android.tv.utils.FileUtil;
import com.fongmi.android.tv.utils.ImgUtil;
import com.fongmi.android.tv.utils.Notify;
import com.github.catvod.net.OkHttp;
import com.github.catvod.utils.Prefers;
import com.google.common.net.HttpHeaders;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import okhttp3.Call;
import okhttp3.Response;

public class VodFragment extends BaseFragment implements ConfigCallback, SiteCallback, FilterCallback, TypeAdapter.OnClickListener {

    private FragmentVodBinding mBinding;
    private SiteViewModel mViewModel;
    private TypeAdapter mAdapter;
    private TypeDialog mTypeDialog;
    private Result mResult;
    private List<String> mHot = new ArrayList<>();

    public static VodFragment newInstance() {
        return new VodFragment();
    }

    private FolderFragment getFragment() {
        return (FolderFragment) mBinding.pager.getAdapter().instantiateItem(mBinding.pager, mBinding.pager.getCurrentItem());
    }

    private Site getHome() {
        return VodConfig.get().getHome();
    }

    private Config getConfig() {
        return VodConfig.get().getConfig();
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return mBinding = FragmentVodBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        EventBus.getDefault().register(this);
        mBinding.title.setSelected(true);
        setRecyclerView();
        setToolbar();
        setViewModel();
        showProgress();
        setTitle();
        setLogo();
        initHot();
    }

    // OKTV toolbar bindings (dex S3/G.java r0(), captured value = case):
    // top 6, link 11, logo 12 + long-press, hot 0, title 1, keep 2,
    // retry 3, filter 4 + long-press, search 5, searchIcon 7, history 8,
    // download 9, expand 10.
    @Override
    protected void initEvent() {
        mBinding.top.setOnClickListener(this::onTop);
        mBinding.link.setOnClickListener(this::onLink);
        mBinding.logo.setOnClickListener(this::onLogo);
        mBinding.logo.setOnLongClickListener(this::onLogoLong);
        mBinding.hot.setOnClickListener(this::onHot);
        mBinding.title.setOnClickListener(this::onSite);
        mBinding.keep.setOnClickListener(this::onKeep);
        mBinding.retry.setOnClickListener(this::onRetry);
        mBinding.filter.setOnClickListener(this::onFilter);
        mBinding.filter.setOnLongClickListener(this::onLink);
        mBinding.search.setOnClickListener(this::onSearch);
        mBinding.searchIcon.setOnClickListener(this::onSearchIcon);
        mBinding.history.setOnClickListener(this::onHistory);
        mBinding.download.setOnClickListener(this::onDownload);
        mBinding.expand.setOnClickListener(this::onExpand);
        mBinding.pager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                mBinding.type.smoothScrollToPosition(position);
                mAdapter.setActivated(position);
                setFabVisible(position);
            }
        });
    }

    private void setRecyclerView() {
        mBinding.type.setHasFixedSize(true);
        mBinding.type.setItemAnimator(null);
        mBinding.type.setAdapter(mAdapter = new TypeAdapter(this));
        mBinding.pager.setAdapter(new PageAdapter(getChildFragmentManager()));
    }

    private void setViewModel() {
        mViewModel = new ViewModelProvider(this).get(SiteViewModel.class);
        mViewModel.result.observe(getViewLifecycleOwner(), this::setAdapter);
    }

    private void setAdapter(Result result) {
        mAdapter.addAll(mResult = result);
        mBinding.pager.getAdapter().notifyDataSetChanged();
        // OKTV addition (dex S3/A.java observer): expand shows only when
        // there are more than 8 types; retry shows when the type list
        // came back empty.
        mBinding.expand.setVisibility(result.getTypes().size() > 8 ? View.VISIBLE : View.GONE);
        setFabVisible(0);
        hideProgress();
        mBinding.retry.setVisibility(mAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void setFabVisible(int position) {
        if (mAdapter.getItemCount() == 0) {
            mBinding.top.setVisibility(View.INVISIBLE);
            mBinding.link.setVisibility(View.VISIBLE);
            mBinding.filter.setVisibility(View.GONE);
        } else if (!mAdapter.get(position).getFilters().isEmpty()) {
            mBinding.top.setVisibility(View.INVISIBLE);
            mBinding.link.setVisibility(View.GONE);
            mBinding.filter.show();
        } else if (position == 0 || mAdapter.get(position).getFilters().isEmpty()) {
            mBinding.top.setVisibility(View.INVISIBLE);
            mBinding.filter.setVisibility(View.GONE);
            mBinding.link.show();
        }
    }

    private void setTitle() {
        List<String> items = Arrays.asList(getHome().getName(), getConfig().getName(), getString(R.string.app_name));
        Optional<String> optional = items.stream().filter(s -> !TextUtils.isEmpty(s)).findFirst();
        optional.ifPresent(s -> mBinding.title.setText(s));
    }

    private void onTop(View view) {
        getFragment().scrollToTop();
        mBinding.top.setVisibility(View.INVISIBLE);
        if (mBinding.filter.getVisibility() == View.INVISIBLE) mBinding.filter.show();
        else if (mBinding.link.getVisibility() == View.INVISIBLE) mBinding.link.show();
    }

    private boolean onLink(View view) {
        LinkDialog.create(this).launcher(launcher).show();
        return true;
    }

    // OKTV addition (dex S3/G.java case 12): in title mode
    // (home_display_name on) the logo opens the config history dialog;
    // in searchInput mode the title is hidden, so the logo opens the
    // site switch dialog instead. Dex does not set readOnly here.
    private void onLogo(View view) {
        if (Prefers.getBoolean("home_display_name", true)) HistoryDialog.create(this).type(0).show();
        else SiteDialog.create(this).change().show();
    }

    // OKTV addition (dex logo long-press): clear the cache directory in
    // the background, clear the vod config json, then reload the config
    // with a "config refreshed" toast (dex S3/E.java case 1).
    private boolean onLogoLong(View view) {
        FileUtil.clearCache(new Callback() {
            @Override
            public void success() {
                Config config = getConfig().json("").save();
                if (config.isEmpty()) return;
                VodConfig.load(config, new Callback() {
                    @Override
                    public void start() {
                        showProgress();
                        hideContent();
                        setTitle();
                        setLogo();
                    }

                    @Override
                    public void success() {
                        showContent();
                        Notify.show(R.string.config_refreshed);
                    }

                    @Override
                    public void error(String msg) {
                        Notify.dismiss();
                        Notify.show(msg);
                    }
                });
            }
        });
        return true;
    }

    // OKTV addition (dex case 0): tapping the hot word opens search
    // with an empty keyword; the magnifier next to it (case 5) searches
    // the hot word itself.
    private void onHot(View view) {
        SearchActivity.start(requireActivity(), "");
    }

    private void onSearch(View view) {
        SearchActivity.start(requireActivity(), mBinding.hot.getText().toString());
    }

    private void onSearchIcon(View view) {
        SearchActivity.start(requireActivity(), "");
    }

    private void onSite(View view) {
        SiteDialog.create(this).change().show();
    }

    private void onKeep(View view) {
        KeepActivity.start(requireActivity());
    }

    private void onHistory(View view) {
        HistoryActivity.start(requireActivity());
    }

    // OKTV addition (dex case 3 -> v0()): reload home content. Unlike
    // homeContent() below, dex v0() does not refresh the title.
    private void onRetry(View view) {
        showProgress();
        setFabVisible(0);
        mBinding.expand.setVisibility(View.GONE);
        mAdapter.clear();
        mViewModel.homeContent();
        mBinding.pager.setAdapter(new PageAdapter(getChildFragmentManager()));
    }

    // OKTV addition (dex case 10): open the type grid dialog at the
    // currently activated type.
    private void onExpand(View view) {
        int position = 0;
        for (int i = 0; i < mAdapter.getItemCount(); i++) if (mAdapter.get(i).isActivated()) position = i;
        mTypeDialog = TypeDialog.create().result(getResult()).position(position);
        mTypeDialog.show(this);
    }

    private void onFilter(View view) {
        if (mAdapter.getItemCount() > 0) FilterDialog.create().filter(mAdapter.get(mBinding.pager.getCurrentItem()).getFilters()).show(this);
    }

    // OKTV addition: home download icon (dex S3/G.java case 9, :327-328).
    private void onDownload(View view) {
        startActivity(new Intent(requireActivity(), DownloadActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    // OKTV addition: dex S3/G.java x0() (:2133-2138) verbatim — home UI
    // mode: home_display_name on shows title + searchIcon and hides the
    // searchInput row, off does the opposite; the download icon is
    // visible only when builtin download is on. Called from initView
    // and onConfigEvent VOD, as in dex.
    private void setToolbar() {
        boolean displayName = Prefers.getBoolean("home_display_name", true);
        mBinding.searchInput.setVisibility(displayName ? View.GONE : View.VISIBLE);
        mBinding.title.setVisibility(displayName ? View.VISIBLE : View.GONE);
        mBinding.searchIcon.setVisibility(displayName ? View.VISIBLE : View.GONE);
        mBinding.download.setVisibility(Setting.isBuiltinDownload() ? View.VISIBLE : View.GONE);
    }

    // OKTV addition (dex t0() tail + R3/O.java case 6): hot words come
    // from the 360kan rank API, cached in the "hot" preference; the
    // searchInput word rotates to a random one every 10 seconds.
    private void initHot() {
        mHot = Word.objectFrom(Setting.getHot()).getData().stream().map(Word.Data::getTitle).collect(Collectors.toList());
        App.post(mHotRunnable, 0);
        OkHttp.newCall("https://api.web.360kan.com/v1/rank?cat=1", Map.of(HttpHeaders.REFERER, "https://www.360kan.com/rank/general")).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String result = response.body().string();
                List<String> hot = Word.objectFrom(result).getData().stream().map(Word.Data::getTitle).collect(Collectors.toList());
                if (hot.isEmpty()) return;
                mHot = hot;
                Setting.putHot(result);
            }
        });
    }

    private final Runnable mHotRunnable = new Runnable() {
        @Override
        public void run() {
            App.post(this, TimeUnit.SECONDS.toMillis(10));
            if (mHot.size() < 10) return;
            // Dex picks nextInt(11) after only checking size >= 10, which
            // can throw when size is exactly 10; clamp to the list size.
            mBinding.hot.setText(mHot.get(new SecureRandom().nextInt(Math.min(11, mHot.size()))));
        }
    };

    // Dex B0(): showing progress also hides the retry icon.
    private void showProgress() {
        mBinding.retry.setVisibility(View.GONE);
        mBinding.progress.getRoot().setVisibility(View.VISIBLE);
    }

    private void hideProgress() {
        mBinding.progress.getRoot().setVisibility(View.GONE);
    }

    private void hideContent() {
        mBinding.type.setVisibility(View.INVISIBLE);
        mBinding.pager.setVisibility(View.INVISIBLE);
    }

    private void showContent() {
        mBinding.type.setVisibility(View.VISIBLE);
        mBinding.pager.setVisibility(View.VISIBLE);
    }

    private void homeContent() {
        setTitle();
        showProgress();
        setFabVisible(0);
        mBinding.expand.setVisibility(View.GONE);
        mAdapter.clear();
        mViewModel.homeContent();
        mBinding.pager.setAdapter(new PageAdapter(getChildFragmentManager()));
    }

    public Result getResult() {
        return mResult == null ? new Result() : mResult;
    }

    private void setLogo() {
        ImgUtil.logo(mBinding.logo);
    }

    // OKTV addition: dex S3/G.java onConfigEvent (:140-145) — VOD refreshes
    // the toolbar row (x0()) and logo (z0()).
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onConfigEvent(ConfigEvent event) {
        if (event.getType() == ConfigEvent.Type.VOD) {
            setToolbar();
            setLogo();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onRefreshEvent(RefreshEvent event) {
        switch (event.getType()) {
            case CONFIG:
                setLogo();
                break;
            case VIDEO:
            case SIZE:
                homeContent();
                break;
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onStateEvent(StateEvent event) {
        switch (event.getType()) {
            case EMPTY:
                hideProgress();
                break;
            case PROGRESS:
                showProgress();
                break;
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCastEvent(CastEvent event) {
        ReceiveDialog.create().event(event).show(this);
    }

    @Override
    public void setConfig(Config config) {
        VodConfig.load(config, new Callback() {
            @Override
            public void start() {
                showProgress();
                hideContent();
                setTitle();
                setLogo();
            }

            @Override
            public void success() {
                RefreshEvent.config();
                RefreshEvent.video();
                showContent();
            }

            @Override
            public void error(String msg) {
                Notify.dismiss();
                Notify.show(msg);
            }
        });
    }

    @Override
    public void setSite(Site item) {
        VodConfig.get().setHome(item);
        homeContent();
    }

    @Override
    public void onItemClick(int position, Class item) {
        mBinding.pager.setCurrentItem(position);
        mAdapter.setActivated(position);
        // Dex type item click also dismisses the type dialog if open.
        if (mTypeDialog != null) mTypeDialog.dismiss();
        mTypeDialog = null;
    }

    @Override
    public void setFilter(String key, Value value) {
        getFragment().setFilter(key, value);
    }

    @Override
    public boolean canBack() {
        if (mBinding.pager.getAdapter() == null || mBinding.pager.getAdapter().getCount() == 0) return true;
        if (!getFragment().canBack()) return true;
        getFragment().goBack();
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        App.removeCallbacks(mHotRunnable);
        EventBus.getDefault().unregister(this);
    }

    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null || result.getData().getData() == null) return;
        VideoActivity.file(requireActivity(), FileChooser.getPathFromUri(result.getData().getData()));
    });

    class PageAdapter extends FragmentStatePagerAdapter {

        public PageAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            Class type = mAdapter.get(position);
            return FolderFragment.newInstance(getHome().getKey(), type, 4);
        }

        @Override
        public int getCount() {
            return mAdapter.getItemCount();
        }

        @Override
        public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        }
    }
}
