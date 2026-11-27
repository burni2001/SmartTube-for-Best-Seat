package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build.VERSION;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Presenter;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.SettingsItem;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

public class SettingsCardPresenter extends Presenter {
    private int mDefaultBackgroundColor;
    private int mDefaultTextColor;
    private int mSelectedBackgroundColor;
    private int mSelectedTextColor;
    private int mColumns;

    private static final float SIDE_PADDING_DP = 56f;

    private static int getGridWidthPx(Context context) {
        android.util.DisplayMetrics dm = context.getResources().getDisplayMetrics();
        return Math.round(dm.widthPixels - 2 * SIDE_PADDING_DP * dm.density);
    }

    /** Fork: number of tiles per row for the big icon grid */
    public static int getColumns(Context context) {
        int spacing = context.getResources().getDimensionPixelSize(R.dimen.grid_item_horizontal_spacing);
        float card = context.getResources().getDimensionPixelSize(R.dimen.settings_card_width)
                * com.liskovsoft.smartyoutubetv2.tv.util.ForkViewScaler.SIDE_UI_SCALE;
        return Math.max(1, (int) ((getGridWidthPx(context) + spacing) / (card + spacing)));
    }

    private static int getTileWidthPx(Context context, int columns) {
        int spacing = context.getResources().getDimensionPixelSize(R.dimen.grid_item_horizontal_spacing);
        return (getGridWidthPx(context) - (columns - 1) * spacing) / columns;
    }

    /** Fork: tiles of the big icon grid stretch to the full grid width */
    public void setColumns(int columns) {
        mColumns = columns;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        Context context = parent.getContext();

        mDefaultBackgroundColor =
                ContextCompat.getColor(context, Helpers.getThemeAttr(context, R.attr.cardDefaultBackground));
        mDefaultTextColor =
                ContextCompat.getColor(context, R.color.card_default_text);
        mSelectedBackgroundColor =
                ContextCompat.getColor(context, R.color.card_selected_background_white);
        mSelectedTextColor =
                ContextCompat.getColor(context, R.color.card_selected_text_grey);

        @SuppressLint("InflateParams")
        View container = LayoutInflater.from(context).inflate(
                MainUIData.instance(context).isSettingsListEnabled() ? R.layout.settings_card_list : R.layout.settings_card, null);
        boolean isList = MainUIData.instance(context).isSettingsListEnabled();
        com.liskovsoft.smartyoutubetv2.tv.util.ForkViewScaler.scale(container, com.liskovsoft.smartyoutubetv2.tv.util.ForkViewScaler.SIDE_UI_SCALE);
        if (!isList) {
            // Big icon tiles: icon a bit smaller than the scaled default
            View icon = container.findViewById(R.id.settings_image);
            if (icon != null && icon.getLayoutParams() != null) {
                icon.getLayoutParams().width = Math.round(icon.getLayoutParams().width * 0.85f);
                icon.getLayoutParams().height = Math.round(icon.getLayoutParams().height * 0.85f);
            }
            container.setBackgroundColor(mDefaultBackgroundColor);
            if (mColumns > 0) {
                container.findViewById(R.id.settings_title).getLayoutParams().width = getTileWidthPx(context, mColumns);
            }
        }
        //if (VERSION.SDK_INT >= 23 && MainUIData.instance(context).isUiTweakEnabled(MainUIData.UI_TWEAK_ROUNDED_CORNERS)) {
        //    container.setForeground(ContextCompat.getDrawable(context, R.drawable.lb_card_outline));
        //}

        TextView textView = container.findViewById(R.id.settings_title);
        if (isList) {
            // Same look as the sidebar: dimmed until focused
            // Dimming is handled by the item layout itself
            return new ViewHolder(container);
        }

        textView.setBackgroundColor(mDefaultBackgroundColor);
        textView.setTextColor(mDefaultTextColor);

        ViewUtil.setTextScrollSpeed(textView, getCardTextScrollSpeed(context));

        container.setOnFocusChangeListener((v, hasFocus) -> {
            int backgroundColor = hasFocus ? mSelectedBackgroundColor : mDefaultBackgroundColor;
            int textColor = hasFocus ? mSelectedTextColor : mDefaultTextColor;
            
            textView.setBackgroundColor(backgroundColor);
            textView.setTextColor(textColor);

            if (hasFocus) {
                ViewUtil.enableMarquee(textView);
            } else {
                ViewUtil.disableMarquee(textView);
            }
        });

        return new ViewHolder(container);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        SettingsItem settingsItem = (SettingsItem) item;

        if (MainUIData.instance(viewHolder.view.getContext()).isSettingsListEnabled()) {
            // Views may be re-bound with the default alpha: re-apply the dimmed state
            viewHolder.view.setAlpha(viewHolder.view.hasFocus() ? 1f : viewHolder.view.getResources().getFraction(R.fraction.lb_browse_header_unselect_alpha, 1, 1));
        }

        TextView textView = viewHolder.view.findViewById(R.id.settings_title);

        textView.setText(settingsItem.title);

        if (settingsItem.imageResId > 0) {
            Context context = viewHolder.view.getContext();
            ImageView imageView = viewHolder.view.findViewById(R.id.settings_image);
            imageView.setImageDrawable(ContextCompat.getDrawable(context, settingsItem.imageResId));
            imageView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onUnbindViewHolder(ViewHolder viewHolder) {
    }

    protected boolean isCardTextAutoScrollEnabled(Context context) {
        return MainUIData.instance(context).isCardTextAutoScrollEnabled();
    }

    protected float getCardTextScrollSpeed(Context context) {
        return MainUIData.instance(context).getCardTextScrollSpeed();
    }
}
