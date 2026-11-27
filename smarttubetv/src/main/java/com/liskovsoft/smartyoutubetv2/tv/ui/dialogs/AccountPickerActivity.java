package com.liskovsoft.smartyoutubetv2.tv.ui.dialogs;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.liskovsoft.mediaserviceinterfaces.oauth.Account;
import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs.AccountSelectionPresenter;

import java.util.List;

/**
 * Fork: fullscreen account picker shown on boot. Big round avatars side by side, "Guest" as small text below.
 */
public class AccountPickerActivity extends Activity {
    private static final int AVATAR_DP = 150;
    private static final int GAP_DP = 48;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        List<Account> accounts = AccountSelectionPresenter.getPendingAccounts();
        List<Drawable> icons = AccountSelectionPresenter.getPendingIcons();

        if (accounts == null || accounts.isEmpty()) {
            finish();
            return;
        }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        TextView title = new TextView(this);
        title.setText(R.string.settings_accounts);
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        column.addView(title, linear(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, dp(56)));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        column.addView(row, linear(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0));

        View initialFocus = null;

        for (int i = 0; i < accounts.size(); i++) {
            final Account account = accounts.get(i);
            Drawable icon = icons != null && icons.size() == accounts.size() ? icons.get(i) : null;
            View item = createAccountItem(account, icon);
            row.addView(item, linear(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    i == 0 ? 0 : dp(GAP_DP), 0, 0, 0));

            if (initialFocus == null || account.isSelected()) {
                initialFocus = item;
            }
        }

        TextView guest = new TextView(this);
        guest.setText(R.string.account_guest);
        guest.setTextSize(18);
        guest.setPadding(dp(24), dp(10), dp(24), dp(10));
        guest.setFocusable(true);
        guest.setClickable(true);
        applyFocusLook(guest, guest, 1.1f);
        guest.setOnClickListener(v -> select(null));
        column.addView(guest, linear(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, dp(56), 0, 0));

        setContentView(root);

        if (initialFocus != null) {
            initialFocus.requestFocus();
        }
    }

    private View createAccountItem(Account account, Drawable icon) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setFocusable(true);
        item.setClickable(true);
        item.setPadding(dp(16), dp(16), dp(16), dp(16));

        ImageView avatar = new ImageView(this);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (icon != null) {
            avatar.setImageDrawable(icon);
        } else {
            GradientDrawable placeholder = new GradientDrawable();
            placeholder.setShape(GradientDrawable.OVAL);
            placeholder.setColor(Color.DKGRAY);
            avatar.setBackground(placeholder);
        }
        avatar.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        avatar.setClipToOutline(true);
        item.addView(avatar, linear(dp(AVATAR_DP), dp(AVATAR_DP), 0, 0, 0, 0));

        TextView name = new TextView(this);
        name.setText(account.getName());
        name.setTextSize(22);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        item.addView(name, linear(dp(AVATAR_DP + 32), ViewGroup.LayoutParams.WRAP_CONTENT, 0, dp(16), 0, 0));

        applyFocusLook(item, name, 1.15f);
        item.setOnClickListener(v -> select(account));

        return item;
    }

    private static void applyFocusLook(View scaled, TextView label, float focusedScale) {
        setFocusLook(scaled, label, false, focusedScale);
        scaled.setOnFocusChangeListener((v, hasFocus) -> setFocusLook(scaled, label, hasFocus, focusedScale));
    }

    private static void setFocusLook(View scaled, TextView label, boolean focused, float focusedScale) {
        label.setTextColor(focused ? Color.WHITE : Color.GRAY);
        // White 3dp ring around the selected avatar (stroke is centered on the edge, the outline clips the outer half)
        if (scaled instanceof ViewGroup && ((ViewGroup) scaled).getChildAt(0) instanceof ImageView) {
            View avatar = ((ViewGroup) scaled).getChildAt(0);
            if (focused) {
                GradientDrawable ring = new GradientDrawable();
                ring.setShape(GradientDrawable.OVAL);
                ring.setColor(Color.TRANSPARENT);
                ring.setStroke(Math.round(6 * scaled.getResources().getDisplayMetrics().density), Color.WHITE);
                avatar.setForeground(ring);
            } else {
                avatar.setForeground(null);
            }
        }
        scaled.animate().scaleX(focused ? focusedScale : 1f).scaleY(focused ? focusedScale : 1f).setDuration(120).start();
    }

    private void select(Account account) {
        AccountSelectionPresenter.selectPending(account);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        AccountSelectionPresenter.clearPending();
    }

    private static LinearLayout.LayoutParams linear(int w, int h, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
        lp.setMargins(left, top, right, bottom);
        return lp;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
