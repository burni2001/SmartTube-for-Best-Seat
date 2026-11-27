package com.liskovsoft.smartyoutubetv2.tv.util;

import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * Fork: scales a freshly inflated view tree (sizes, margins, paddings, text) by a constant factor.<br/>
 * Used to make the sidebar and the settings smaller than the content area.
 */
public final class ForkViewScaler {
    /** Sidebar and settings are 25% smaller than the content area */
    public static final float SIDE_UI_SCALE = 0.75f;

    private ForkViewScaler() {
    }

    public static void scale(View view, float factor) {
        if (view == null || factor == 1f) {
            return;
        }

        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp != null) {
            if (lp.width > 0) {
                lp.width = Math.round(lp.width * factor);
            }
            if (lp.height > 0) {
                lp.height = Math.round(lp.height * factor);
            }
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                if (mlp.isMarginRelative()) {
                    int start = Math.round(mlp.getMarginStart() * factor);
                    int end = Math.round(mlp.getMarginEnd() * factor);
                    mlp.setMargins(0, Math.round(mlp.topMargin * factor), 0, Math.round(mlp.bottomMargin * factor));
                    mlp.setMarginStart(start);
                    mlp.setMarginEnd(end);
                } else {
                    mlp.setMargins(Math.round(mlp.leftMargin * factor), Math.round(mlp.topMargin * factor),
                            Math.round(mlp.rightMargin * factor), Math.round(mlp.bottomMargin * factor));
                }
            }
        }

        view.setPadding(Math.round(view.getPaddingLeft() * factor), Math.round(view.getPaddingTop() * factor),
                Math.round(view.getPaddingRight() * factor), Math.round(view.getPaddingBottom() * factor));

        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, textView.getTextSize() * factor);
            if (textView.getMaxWidth() > 0 && textView.getMaxWidth() < Integer.MAX_VALUE) {
                textView.setMaxWidth(Math.round(textView.getMaxWidth() * factor));
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                scale(group.getChildAt(i), factor);
            }
        }
    }
}
