package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.PageRow;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.RowHeaderPresenter;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.liskovsoft.sharedutils.mylogger.Log;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

public class IconHeaderItemPresenter extends RowHeaderPresenter {
    private static final String TAG = IconHeaderItemPresenter.class.getSimpleName();
    private float mUnselectedAlpha;
    private final int mResId;
    private final String mIconUrl;
    private Drawable mDefaultIcon;

    public IconHeaderItemPresenter(int resId, String iconUrl) {
        mResId = resId;
        mIconUrl = iconUrl;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup) {
        mUnselectedAlpha = viewGroup.getResources()
                .getFraction(R.fraction.lb_browse_header_unselect_alpha, 1, 1);
        LayoutInflater inflater = (LayoutInflater) viewGroup.getContext()
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mDefaultIcon = new ColorDrawable(ContextCompat.getColor(viewGroup.getContext(), R.color.lb_grey));

        View view = inflater.inflate(R.layout.icon_header_item, null);
        // Fork: center icon and label vertically to each other
        if (view instanceof android.widget.LinearLayout) {
            ((android.widget.LinearLayout) view).setGravity(android.view.Gravity.CENTER_VERTICAL);
            View label = view.findViewById(R.id.header_label);
            if (label != null && label.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) label.getLayoutParams()).topMargin = 0;
            }
        }
        com.liskovsoft.smartyoutubetv2.tv.util.ForkViewScaler.scale(view, com.liskovsoft.smartyoutubetv2.tv.util.ForkViewScaler.SIDE_UI_SCALE);
        // Fork: span the whole panel, so the edit mode highlight covers the full width
        int panelWidth = viewGroup.getResources().getDimensionPixelSize(R.dimen.lb_browse_headers_width)
                - viewGroup.getResources().getDimensionPixelSize(R.dimen.lb_browse_header_padding_end);
        view.setLayoutParams(new ViewGroup.LayoutParams(panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT));
        view.setTranslationX(-viewGroup.getPaddingStart());
        view.setPaddingRelative(view.getPaddingStart() + viewGroup.getPaddingStart(), view.getPaddingTop(),
                view.getPaddingEnd(), view.getPaddingBottom());
        view.setAlpha(mUnselectedAlpha); // Initialize icons to be at half-opacity.

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        HeaderItem headerItem;

        if (item instanceof PageRow) {
            headerItem = ((PageRow) item).getHeaderItem();
        } else {
            headerItem = ((ListRow) item).getHeaderItem();
        }

        View rootView = viewHolder.view;
        rootView.setFocusable(true);


        ImageView iconView = rootView.findViewById(R.id.header_icon);
        if (iconView != null) {
            iconView.setTag(R.id.header_icon, mIconUrl == null);
            if (mIconUrl != null) {
                Glide.with(rootView.getContext())
                        .load(mIconUrl)
                        .apply(ViewUtil.glideOptions().error(mDefaultIcon))
                        .listener(mErrorListener)
                        .into(iconView);

                //ViewUtil.makeMonochrome(iconView);
            } else {
                Drawable icon = mResId > 0 ? ContextCompat.getDrawable(rootView.getContext(), mResId) : mDefaultIcon;
                iconView.setImageDrawable(icon);
            }
        }

        TextView label = rootView.findViewById(R.id.header_label);
        if (label != null) {
            label.setText(headerItem.getName());
        }

        applyEditVisual(rootView, (int) headerItem.getId(), headerItem.getName());
    }

    /**
     * Fork: sidebar edit mode. A grabbed item gets a light background and "< name >".
     */
    public static void applyEditVisual(View root, int id, String name) {
        root.setTag(R.id.header_icon, id);
        boolean grabbed = com.liskovsoft.smartyoutubetv2.common.app.presenters.SidebarEditState.getGrabbedId() == id;
        TextView label = root.findViewById(R.id.header_label);
        if (label != null) {
            label.setText(grabbed ? "< " + name + " >" : name);
            applyEditLook(root);
        } else {
            SeparatorHeaderPresenter.applyGrab(root, grabbed);
            SeparatorHeaderPresenter.applyLook(root);
        }
    }

    /** Selection level (0..1) of the item, kept on the root view */
    static float getLevel(View root) {
        Object level = root.getTag(R.id.header_label);
        return level instanceof Float ? (Float) level : 0f;
    }

    /** True if the item is focused in the edit mode and not grabbed (a grabbed item shows only < >) */
    static boolean isEditHighlighted(View root) {
        Object id = root.getTag(R.id.header_icon);
        return com.liskovsoft.smartyoutubetv2.common.app.presenters.SidebarEditState.isActive() && getLevel(root) > 0.5f
                && !(id instanceof Integer && (Integer) id == com.liskovsoft.smartyoutubetv2.common.app.presenters.SidebarEditState.getGrabbedId());
    }

    private static void applyEditLook(View root) {
        boolean highlight = isEditHighlighted(root);
        root.setBackgroundColor(highlight ? 0xFFFFFFFF : 0);

        TextView label = root.findViewById(R.id.header_label);
        if (label.getTag(R.id.header_label) == null) {
            label.setTag(R.id.header_label, label.getTextColors());
        }
        if (highlight) {
            label.setTextColor(android.graphics.Color.BLACK);
        } else {
            label.setTextColor((android.content.res.ColorStateList) label.getTag(R.id.header_label));
        }

        // Dark icon on the white background (only for built-in icons, not for channel avatars)
        ImageView icon = root.findViewById(R.id.header_icon);
        if (icon != null && Boolean.TRUE.equals(icon.getTag(R.id.header_icon))) {
            if (highlight) {
                icon.setColorFilter(android.graphics.Color.BLACK, android.graphics.PorterDuff.Mode.SRC_IN);
            } else {
                icon.clearColorFilter();
            }
        }
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        // NOP
    }

    // TODO: This is a temporary fix. Remove me when leanback onCreateViewHolder no longer sets the
    // mUnselectAlpha, and also assumes the xml inflation will return a RowHeaderView.
    @Override
    protected void onSelectLevelChanged(RowHeaderPresenter.ViewHolder holder) {
        holder.view.setAlpha(mUnselectedAlpha + holder.getSelectLevel() *
                (1.0f - mUnselectedAlpha));

        // Fork: sidebar edit mode shows the focused item with a white background and dark text
        holder.view.setTag(R.id.header_label, holder.getSelectLevel());
        if (holder.view.findViewById(R.id.header_label) != null) {
            applyEditLook(holder.view);
        }
    }

    private final RequestListener<Drawable> mErrorListener = new RequestListener<Drawable>() {
        @Override
        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
            Log.e(TAG, "Glide load failed: " + e);
            return false;
        }

        @Override
        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
            return false;
        }
    };
}
