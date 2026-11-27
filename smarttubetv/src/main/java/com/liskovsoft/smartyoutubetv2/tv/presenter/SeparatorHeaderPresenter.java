package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.RowHeaderPresenter;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * Fork: sidebar separator. A thin line. Not focusable: it is moved/removed via the menu of the section above it.
 */
public class SeparatorHeaderPresenter extends RowHeaderPresenter {
    private static final int HEIGHT_DP = 28;
    private static final int LINE_DP = 2;
    private static final int MARGIN_DP = 24;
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
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.round(LINE_DP * density));
        lp.leftMargin = Math.round(MARGIN_DP * density);
        lp.rightMargin = Math.round(MARGIN_DP * density);
        lp.gravity = android.view.Gravity.CENTER_VERTICAL;
        root.addView(line, lp);

        return new ViewHolder(root);
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        // Nothing to bind
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        // NOP
    }

    @Override
    protected void onSelectLevelChanged(RowHeaderPresenter.ViewHolder holder) {
        View line = ((ViewGroup) holder.view).getChildAt(0);
        int level = Math.round(holder.getSelectLevel() * 255);
        line.setBackgroundColor(Color.rgb(
                Color.red(COLOR_IDLE) + (255 - Color.red(COLOR_IDLE)) * level / 255,
                Color.green(COLOR_IDLE) + (255 - Color.green(COLOR_IDLE)) * level / 255,
                Color.blue(COLOR_IDLE) + (255 - Color.blue(COLOR_IDLE)) * level / 255));
    }
}
