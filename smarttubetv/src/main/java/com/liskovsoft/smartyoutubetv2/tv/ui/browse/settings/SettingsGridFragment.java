package com.liskovsoft.smartyoutubetv2.tv.ui.browse.settings;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import androidx.leanback.widget.VerticalGridPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.SettingsGroup;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.SettingsItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.BrowsePresenter;
import com.liskovsoft.smartyoutubetv2.common.prefs.GeneralData;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.common.utils.SimpleEditDialog;
import com.liskovsoft.smartyoutubetv2.common.utils.Utils;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.presenter.SettingsCardPresenter;
import com.liskovsoft.smartyoutubetv2.tv.ui.browse.interfaces.SettingsSection;
import com.liskovsoft.smartyoutubetv2.tv.ui.browse.video.GridFragmentHelper;
import com.liskovsoft.smartyoutubetv2.tv.ui.common.LeanbackActivity;
import com.liskovsoft.smartyoutubetv2.tv.ui.common.UriBackgroundManager;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.fragments.GridFragment;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

import java.util.ArrayList;
import java.util.List;

public class SettingsGridFragment extends GridFragment implements SettingsSection {
    private static final String TAG = SettingsGridFragment.class.getSimpleName();
    private ArrayObjectAdapter mSettingsAdapter;
    private BrowsePresenter mMainPresenter;
    private UriBackgroundManager mBackgroundManager;
    private final List<SettingsGroup> mPendingUpdates = new ArrayList<>();
    private android.view.ViewTreeObserver.OnGlobalFocusChangeListener mFocusListener;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mMainPresenter = BrowsePresenter.instance(getContext());
        mBackgroundManager = ((LeanbackActivity) getActivity()).getBackgroundManager();

        setupAdapter();
        setupEventListeners();
        applyPendingUpdates();

        if (getMainFragmentAdapter().getFragmentHost() != null) {
            getMainFragmentAdapter().getFragmentHost().notifyDataReady(getMainFragmentAdapter());
        }
    }

    @Override
    public void onViewCreated(android.view.View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getMainUIData().isSettingsListEnabled() && getBrowseGrid() != null) {
            // Same top spacing as the sidebar list; clip the top edge so items don't scroll behind the title row
            androidx.leanback.widget.VerticalGridView grid = getBrowseGrid();
            int topPadding = getResources().getDimensionPixelSize(R.dimen.lb_browse_title_height)
                    + getResources().getDimensionPixelSize(R.dimen.browse_headers_top_offset);
            grid.setItemAnimator(null); // fade animations leave recycled items half transparent
            grid.setClipToPadding(false);
            grid.setPadding(grid.getPaddingLeft(), topPadding, grid.getPaddingRight(), grid.getPaddingBottom());
            grid.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                    v.setClipBounds(new android.graphics.Rect(0, topPadding, r - l, b - t)));

            // Single source of truth for the highlight: the real focus, recomputed for all visible children
            grid.setOnChildLaidOutListener((parent, child, position, id) -> updateListHighlight(false));
            mFocusListener = (oldFocus, newFocus) -> updateListHighlight(true);
            view.getViewTreeObserver().addOnGlobalFocusChangeListener(mFocusListener);
        }
    }

    @Override
    public void onDestroyView() {
        if (mFocusListener != null && getView() != null) {
            getView().getViewTreeObserver().removeOnGlobalFocusChangeListener(mFocusListener);
        }
        mFocusListener = null;
        super.onDestroyView();
    }

    private void updateListHighlight(boolean animate) {
        androidx.leanback.widget.VerticalGridView grid = getBrowseGrid();
        if (grid == null) {
            return;
        }

        for (int i = 0; i < grid.getChildCount(); i++) {
            android.view.View child = grid.getChildAt(i);
            com.liskovsoft.smartyoutubetv2.tv.ui.widgets.settings.SettingsListItemLayout item = findItem(child);
            if (item != null) {
                item.setHighlighted(child.hasFocus(), animate);
            }
        }
    }

    private static com.liskovsoft.smartyoutubetv2.tv.ui.widgets.settings.SettingsListItemLayout findItem(android.view.View view) {
        if (view instanceof com.liskovsoft.smartyoutubetv2.tv.ui.widgets.settings.SettingsListItemLayout) {
            return (com.liskovsoft.smartyoutubetv2.tv.ui.widgets.settings.SettingsListItemLayout) view;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                com.liskovsoft.smartyoutubetv2.tv.ui.widgets.settings.SettingsListItemLayout found = findItem(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Override
    protected void showOrHideTitle() {
        // NOP. Always show Browse fragment title
    }

    private void applyPendingUpdates() {
        for (SettingsGroup group : mPendingUpdates) {
            update(group);
        }

        mPendingUpdates.clear();
    }

    private void setupEventListeners() {
        setOnItemViewClickedListener(new ItemViewClickedListener());
    }

    private void setupAdapter() {
        // List mode: no zoom and no leanback dimmer (items highlight themselves, like the sidebar)
        boolean isList = getMainUIData().isSettingsListEnabled();
        VerticalGridPresenter presenter = isList ? new VerticalGridPresenter(androidx.leanback.widget.FocusHighlight.ZOOM_FACTOR_NONE, false) :
                new VerticalGridPresenter(androidx.leanback.widget.FocusHighlight.ZOOM_FACTOR_SMALL, ViewUtil.FOCUS_DIMMER_ENABLED);
        presenter.enableChildRoundedCorners(getMainUIData().isUiTweakEnabled(MainUIData.UI_TWEAK_ROUNDED_CORNERS));
        presenter.setNumberOfColumns(isList ? 1 : SettingsCardPresenter.getColumns(getContext()));
        setGridPresenter(presenter);

        if (mSettingsAdapter == null) {
            SettingsCardPresenter gridPresenter = new SettingsCardPresenter();
            gridPresenter.setColumns(isList ? 0 : SettingsCardPresenter.getColumns(getContext()));
            mSettingsAdapter = new ArrayObjectAdapter(gridPresenter);
            setAdapter(mSettingsAdapter);
        }
    }

    @Override
    public void clear() {
        if (mSettingsAdapter != null) {
            mSettingsAdapter.clear();
        }
    }

    @Override
    public boolean isEmpty() {
        if (mSettingsAdapter == null) {
            return mPendingUpdates.isEmpty();
        }

        return mSettingsAdapter.size() == 0;
    }

    @Override
    public void update(SettingsGroup group) {
        if (mSettingsAdapter == null) {
            mPendingUpdates.add(group);
            return;
        }

        // Always clear (continuation not supported)
        clear();

        if (group != null) {
            for (SettingsItem item : group.getItems()) {
                mSettingsAdapter.add(item);
            }
        }
    }

    private MainUIData getMainUIData() {
        return MainUIData.instance(getContext());
    }

    private GeneralData getGeneralData() {
        return GeneralData.instance(getContext());
    }

    private final class ItemViewClickedListener implements OnItemViewClickedListener {
        @Override
        public void onItemClicked(Presenter.ViewHolder itemViewHolder, Object item,
                                  RowPresenter.ViewHolder rowViewHolder, Row row) {

            if (item instanceof SettingsItem) {
                String password = getGeneralData().getSettingsPassword();

                if (password == null) {
                    ((SettingsItem) item).onClick.run();
                } else {
                    SimpleEditDialog.showPassword(
                            getContext(),
                            getContext().getString(R.string.enter_settings_password),
                            null,
                            newValue -> {
                                if (Utils.passwordMatch(password, newValue)) {
                                    ((SettingsItem) item).onClick.run();
                                    return true;
                                }
                                return false;
                            });
                }

                // Close PIP inside Settings section
                //if (PlaybackPresenter.instance(getContext()).isInPipMode()) {
                //    PlaybackPresenter.instance(getContext()).forceFinish();
                //}
            } else {
                Toast.makeText(getContext(), item.toString(), Toast.LENGTH_SHORT).show();
            }
        }
    }
}
