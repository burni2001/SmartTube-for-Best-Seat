package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.RowHeaderPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SidebarEditState;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * Fork: sidebar separator. A thin line. Focusable only in the sidebar edit mode.
 */
public class SeparatorHeaderPresenter extends RowHeaderPresenter {
    private static final float SCALE = com.liskovsoft.smartyoutubetv2.tv.util.ForkViewScaler.SIDE_UI_SCALE;
    private static final int HEIGHT_DP = Math.round(28 * SCALE);
    private static final int HIDDEN_HEIGHT_DP = Math.round(10 * SCALE); // tighter gap while separators are hidden
    private static final float LINE_DP = 1.28f; // 36% thinner than 2dp
    private static final int MARGIN_DP = Math.round(24 * SCALE);
    private static final int COLOR_IDLE = 0xFF4A4A4A;

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        float density = parent.getResources().getDisplayMetrics().density;

        FrameLayout root = new FrameLayout(parent.getContext());
        // The list has a start padding that shifts all rows. Make the row span the whole visible panel instead,
        // so the line is centered in the panel.
        int panelWidth = parent.getResources().getDimensionPixelSize(R.dimen.lb_browse_headers_width)
                - parent.getResources().getDimensionPixelSize(R.dimen.lb_browse_header_padding_end);
        root.setLayoutParams(new ViewGroup.LayoutParams(panelWidth, Math.round(HEIGHT_DP * density)));
        root.setTranslationX(-parent.getPaddingStart());
        root.setFocusable(false); // skipped by navigation; managed via the menu of the section above

        View line = new View(parent.getContext());
        line.setBackgroundColor(COLOR_IDLE);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(LINE_DP * density)));
        lp.leftMargin = Math.round(MARGIN_DP * density);
        lp.rightMargin = Math.round(MARGIN_DP * density);
        lp.gravity = android.view.Gravity.CENTER_VERTICAL;
        root.addView(line, lp);

        // Markers shown while the separator is grabbed in the sidebar edit mode
        for (int i = 0; i < 2; i++) {
            android.widget.TextView mark = new android.widget.TextView(parent.getContext());
            mark.setText(i == 0 ? "<" : ">");
            mark.setTextColor(Color.WHITE);
            mark.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            mark.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, 18 * density);
            mark.setVisibility(View.GONE);
            FrameLayout.LayoutParams mlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.gravity = android.view.Gravity.CENTER;
            // "<" and ">" with a gap in the middle, where the line is hidden
            mark.setTranslationX((i == 0 ? -1 : 1) * Math.round(40 * density));
            root.addView(mark, mlp);
        }

        return new ViewHolder(root);
    }

    public static void applyGrab(View root, boolean grabbed) {
        ViewGroup group = (ViewGroup) root;
        group.getChildAt(0).setVisibility(grabbed ? View.INVISIBLE : View.VISIBLE); // only "< >" while grabbed
        for (int i = 1; i < group.getChildCount(); i++) {
            group.getChildAt(i).setVisibility(grabbed ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        // Focusable only in the sidebar edit mode, so the separator can be moved
        androidx.leanback.widget.HeaderItem headerItem = ((androidx.leanback.widget.Row) item).getHeaderItem();
        viewHolder.view.setFocusable(SidebarEditState.isActive());
        IconHeaderItemPresenter.applyEditVisual(viewHolder.view, (int) headerItem.getId(), "");
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        // NOP
    }

    @Override
    protected void onSelectLevelChanged(RowHeaderPresenter.ViewHolder holder) {
        holder.view.setTag(R.id.header_label, holder.getSelectLevel());
        applyLook(holder.view);
    }

    static void applyLook(View root) {
        View line = ((ViewGroup) root).getChildAt(0);
        boolean highlight = IconHeaderItemPresenter.isEditHighlighted(root);
        boolean hidden = com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData.instance(root.getContext()).isSeparatorsHidden();
        ViewGroup.LayoutParams rootLp = root.getLayoutParams();
        if (rootLp != null) {
            int height = Math.round((hidden && !highlight ? HIDDEN_HEIGHT_DP : HEIGHT_DP) * root.getResources().getDisplayMetrics().density);
            if (rootLp.height != height) {
                rootLp.height = height;
                root.setLayoutParams(rootLp);
            }
        }
        root.setBackgroundColor(highlight ? 0xFFFFFFFF : 0); // Fork: edit mode, same look as the other items
        if (highlight) {
            line.setBackgroundColor(Color.DKGRAY);
            return;
        }
        if (hidden) {
            line.setBackgroundColor(0); // transparent: shows the sidebar background
            return;
        }
        int level = Math.round(IconHeaderItemPresenter.getLevel(root) * 255);
        line.setBackgroundColor(Color.rgb(
                Color.red(COLOR_IDLE) + (255 - Color.red(COLOR_IDLE)) * level / 255,
                Color.green(COLOR_IDLE) + (255 - Color.green(COLOR_IDLE)) * level / 255,
                Color.blue(COLOR_IDLE) + (255 - Color.blue(COLOR_IDLE)) * level / 255));
    }
}
