package app.pege;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import java.util.Locale;

public class Feed extends AccessibilityService {
    private Study study;
    private Button badge;
    private final PageCounter pages = new PageCounter();

    @Override public void onServiceConnected() { study = new Study(this); }

    private boolean target(String name) {
        return name.equals("com.zhiliaoapp.musically") || name.equals("com.ss.android.ugc.trill")
            || name.equals(study.prefs.getString("customPackage", "com.zhiliaoapp.musically.go"));
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if (study == null || e.getPackageName() == null) return;
        String pkg = e.getPackageName().toString();
        String type = String.valueOf(e.getClassName());
        if (e.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            if (target(pkg)) {
                showBadge();
            } else if (leavesFeed(pkg, type, getPackageName(), e.isFullScreen())) {
                hideBadge();
                pages.reset();
            }
            return;
        }
        if (!target(pkg)) return;
        // A scroll can restore the badge after a transient system window closes.
        showBadge();
        boolean selected = e.getEventType() == AccessibilityEvent.TYPE_VIEW_SELECTED;
        if (!type.toLowerCase(Locale.ROOT).contains("pager")) return;
        int page = PageCounter.position(selected, e.getCurrentItemIndex(), e.getFromIndex(), e.getToIndex());
        if (pages.advance(e.getWindowId(), page, page)) {
            boolean due = study.swipe();
            updateBadge();
            if (due && study.prefs.getBoolean("immediate", true)) open("quiz");
        }
    }

    static boolean leavesFeed(String pkg, String type, String ownPackage, boolean fullScreen) {
        if (ownPackage.equals(pkg)) return Home.class.getName().equals(type);
        return fullScreen || type.endsWith("Activity");
    }

    private void open(String tab) {
        Intent intent = new Intent(this, Home.class).putExtra("tab", tab);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }
    private void showBadge() {
        if (badge == null) {
            badge = new Button(this);
            badge.setTextColor(0xffffffff);
            badge.setTextSize(13);
            badge.setAllCaps(false);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xec005c62);
            bg.setCornerRadius(48);
            badge.setBackground(bg);
            badge.setPadding(22, 8, 22, 8);
            badge.setOnClickListener(v -> open(study.current() == null ? "settings" : "quiz"));
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2,-2,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.y = (int)(68 * getResources().getDisplayMetrics().density);
            getSystemService(WindowManager.class).addView(badge, lp);
        }
        updateBadge();
    }
    private void updateBadge() {
        String caption = "ЕГЭ  " + study.prefs.getInt("progress",0) + "/" + study.interval()
            + (study.queue().length() > 0 ? "  •  " + study.queue().length() : "");
        if (!caption.contentEquals(badge.getText())) badge.setText(caption);
    }
    private void hideBadge() {
        if (badge != null) { getSystemService(WindowManager.class).removeView(badge); badge = null; }
    }
    @Override public void onInterrupt() { hideBadge(); pages.reset(); }
    @Override public void onDestroy() { hideBadge(); super.onDestroy(); }
}

