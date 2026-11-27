package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.headers;

import android.graphics.Rect;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnLayoutChangeListener;
import androidx.leanback.app.HeadersSupportFragment;
import androidx.leanback.widget.ItemBridgeAdapter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;
import androidx.leanback.widget.VerticalGridView;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.sharedutils.helpers.KeyHelpers;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.BrowsePresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SidebarEditState;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.presenter.IconHeaderItemPresenter;

public class ExtendedHeadersSupportFragment extends HeadersSupportFragment {
    public interface OnHeaderLongPressedListener {
        /**
         * Called when a header item has been long pressed.
         *
         * @param viewHolder Row ViewHolder object corresponding to the selected Header.
         * @param row Row object corresponding to the selected Header.
         */
        void onHeaderLongPressed(RowHeaderPresenter.ViewHolder viewHolder, Row row);
    }

    private OnHeaderLongPressedListener mOnHeaderLongPressedListener;

    public ExtendedHeadersSupportFragment() {
        Helpers.setField(this, "mAdapterListener", mCustomAdapterListener);
    }

    /**
     * Fork: keep the header list still. It only scrolls when the focus reaches the edge of the visible area.
     */
    @Override
    public void setAlignment(int windowAlignOffsetTop) {
        VerticalGridView grid = getVerticalGridView();
        if (grid == null) {
            return;
        }

        // Keep the list below the title row (search, avatar): clip only the top edge. The bottom padding
        // is not clipped, so the list scrolls to the screen edge and only at its end leaves some space.
        int topPadding = grid.getResources().getDimensionPixelSize(R.dimen.lb_browse_title_height)
                + grid.getResources().getDimensionPixelSize(R.dimen.browse_headers_top_offset);
        int bottomPadding = grid.getResources().getDimensionPixelSize(R.dimen.browse_headers_bottom_padding);
        grid.setClipToPadding(false);
        grid.setPadding(grid.getPaddingLeft(), topPadding, grid.getPaddingRight(), bottomPadding);
        grid.setClipBounds(new Rect(0, topPadding, grid.getWidth(), grid.getHeight()));
        grid.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                v.setClipBounds(new Rect(0, topPadding, r - l, b - t)));

        grid.setItemAlignmentOffset(0);
        grid.setItemAlignmentOffsetPercent(50f);
        grid.setWindowAlignmentOffset(0);
        grid.setWindowAlignmentOffsetPercent(50f);
        grid.setWindowAlignment(VerticalGridView.WINDOW_ALIGN_BOTH_EDGE);
    }

    /**
     * Fork: OK grabs/drops the focused item, up/down moves a grabbed item, back leaves the edit mode.
     */
    private boolean handleEditKey(View view, int keyCode, KeyEvent event, int sectionId, String name) {
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        BrowsePresenter presenter = BrowsePresenter.instance(view.getContext());

        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                if (down && event.getRepeatCount() == 0) {
                    boolean grab = SidebarEditState.getGrabbedId() == SidebarEditState.NONE;
                    SidebarEditState.setGrabbedId(grab ? sectionId : SidebarEditState.NONE);
                    IconHeaderItemPresenter.applyEditVisual(view, sectionId, name);
                }
                return true;
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_ESCAPE:
                if (down) {
                    presenter.stopSidebarEdit();
                }
                return true;
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
                if (SidebarEditState.getGrabbedId() != SidebarEditState.NONE) {
                    if (down) {
                        presenter.moveSectionInEditMode(SidebarEditState.getGrabbedId(), keyCode == KeyEvent.KEYCODE_DPAD_UP);
                    }
                    return true;
                }
                return false; // navigate
            case KeyEvent.KEYCODE_MENU:
                return true;
        }

        return false;
    }

    private android.widget.TextView mEditBadge;

    @Override
    public void onViewCreated(View view, android.os.Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SidebarEditState.setListener(this::updateEditBadge);
        updateEditBadge();
    }

    @Override
    public void onDestroyView() {
        SidebarEditState.setListener(null);
        mEditBadge = null;
        super.onDestroyView();
    }

    /** Fork: shows a hint at the bottom of the sidebar while the edit mode is active */
    private void updateEditBadge() {
        if (!(getView() instanceof android.widget.RelativeLayout)) {
            return;
        }
        if (mEditBadge == null) {
            float density = getResources().getDisplayMetrics().density;
            mEditBadge = new android.widget.TextView(getContext());
            mEditBadge.setText("EDIT  -  OK: pick / drop  -  Back: done");
            mEditBadge.setTextColor(android.graphics.Color.WHITE);
            mEditBadge.setBackgroundColor(0xCC000000);
            mEditBadge.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, 11 * density);
            mEditBadge.setPadding(Math.round(8 * density), Math.round(4 * density), Math.round(8 * density), Math.round(4 * density));
            android.widget.RelativeLayout.LayoutParams lp = new android.widget.RelativeLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM);
            ((android.widget.RelativeLayout) getView()).addView(mEditBadge, lp);
        }
        mEditBadge.setVisibility(SidebarEditState.isActive() ? View.VISIBLE : View.GONE);
    }

    public void setOnHeaderLongPressedListener(OnHeaderLongPressedListener listener) {
        mOnHeaderLongPressedListener = listener;
    }

    private final ItemBridgeAdapter.AdapterListener mCustomAdapterListener =
            new ItemBridgeAdapter.AdapterListener() {
                @Override
                public void onCreate(final ItemBridgeAdapter.ViewHolder viewHolder) {
                    ItemBridgeAdapter.Wrapper wrapper = (ItemBridgeAdapter.Wrapper) Helpers.getField(ExtendedHeadersSupportFragment.this, "mWrapper");
                    OnLayoutChangeListener layoutChangeListener = (OnLayoutChangeListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "sLayoutChangeListener");

                    View headerView = viewHolder.getViewHolder().view;
                    headerView.setOnClickListener(v -> {
                        OnHeaderClickedListener onHeaderClickedListener =
                                (OnHeaderClickedListener) Helpers.getField(ExtendedHeadersSupportFragment.this, "mOnHeaderClickedListener");
                        if (onHeaderClickedListener != null) {
                            onHeaderClickedListener.onHeaderClicked(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                        }
                    });

                    // NEW CODE
                    headerView.setOnLongClickListener(v -> {
                        if (mOnHeaderLongPressedListener != null) {
                            mOnHeaderLongPressedListener.onHeaderLongPressed(
                                    (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                    (Row) viewHolder.getItem());
                            return true; // don't provoke single click event
                        }

                        return false; // work as usual
                    });

                    // NEW CODE
                    headerView.setOnKeyListener((v, keyCode, event) -> {
                        // Fork: sidebar edit mode
                        if (SidebarEditState.isActive()) {
                            return handleEditKey(v, keyCode, event, (int) ((Row) viewHolder.getItem()).getHeaderItem().getId(), String.valueOf(((Row) viewHolder.getItem()).getHeaderItem().getName()));
                        }

                        if (mOnHeaderLongPressedListener != null) {
                            if (KeyHelpers.isMenuKey(keyCode)) {
                                if (event.getAction() == KeyEvent.ACTION_DOWN) {
                                    mOnHeaderLongPressedListener.onHeaderLongPressed(
                                            (RowHeaderPresenter.ViewHolder) viewHolder.getViewHolder(),
                                            (Row) viewHolder.getItem());
                                }
                            }
                        }

                        return false; // enable navigation events
                    });

                    if (wrapper != null) {
                        viewHolder.itemView.addOnLayoutChangeListener(layoutChangeListener);
                    } else {
                        headerView.addOnLayoutChangeListener(layoutChangeListener);
                    }
                }

            };
}
