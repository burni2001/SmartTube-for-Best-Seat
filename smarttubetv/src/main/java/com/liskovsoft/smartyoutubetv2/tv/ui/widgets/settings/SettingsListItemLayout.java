package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * Settings list item that is dimmed until highlighted (like the sidebar items).<br/>
 * The highlight state is pushed by the owning grid, which tracks the real focus.
 */
public class SettingsListItemLayout extends LinearLayout {
    private static final float UNSELECTED_ALPHA = 0.5f;
    private static final float SELECTED_SCALE = 1.2f;
    private static final long SCALE_DURATION_MS = 150;
    private float mScale = 1f;

    public SettingsListItemLayout(Context context) {
        super(context);
    }

    public SettingsListItemLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        setHighlighted(false, false);
    }

    public void setHighlighted(boolean highlighted, boolean animate) {
        float alpha = highlighted ? 1f : UNSELECTED_ALPHA;
        float scale = highlighted ? SELECTED_SCALE : 1f;

        setChildAlpha(R.id.settings_image, alpha);
        setChildAlpha(R.id.settings_title, alpha);

        // The item's own alpha stays 1: list item animators can leave it at a partial value.
        setAlpha(1f);

        // Enlarge like the sidebar. Scale the children, not the item: leanback's focus animator
        // resets the item's own scale after every focus change.
        if (scale != mScale) {
            mScale = scale;
            setChildScale(R.id.settings_image, scale, 0f, animate);
            // Push the text aside by the icon's growth so the two don't overlap
            View icon = findViewById(R.id.settings_image);
            float shift = icon != null && icon.getVisibility() == VISIBLE ? icon.getWidth() * (scale - 1f) : 0f;
            setChildScale(R.id.settings_title, scale, shift, animate);
        }
    }

    private void setChildScale(int id, float scale, float shiftX, boolean animate) {
        View child = findViewById(id);
        if (child == null) {
            return;
        }

        // Left edge stays fixed (like the sidebar): items grow only up, down and to the right
        child.setPivotX(isLayoutRtl() ? child.getWidth() : 0);
        child.setPivotY(child.getHeight() / 2f);
        child.animate().cancel();
        if (animate) {
            child.animate().scaleX(scale).scaleY(scale).translationX(shiftX).setDuration(SCALE_DURATION_MS).start();
        } else {
            child.setScaleX(scale);
            child.setScaleY(scale);
            child.setTranslationX(shiftX);
        }
    }

    private boolean isLayoutRtl() {
        return getLayoutDirection() == LAYOUT_DIRECTION_RTL;
    }

    private void setChildAlpha(int id, float alpha) {
        View child = findViewById(id);
        if (child != null) {
            child.setAlpha(alpha);
        }
    }
}
