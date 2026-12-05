package app.pege;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import java.util.Locale;

public class Feed extends AccessibilityService {
    private Study study;
    private Button badge;
    private final FeedTransitions transitions = new FeedTransitions();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final String[] CAPTIONS = {"video_desc_new", "video_desc", "desc"};
    private String activePackage;
    static String diagnostic = "—";

    private final Runnable sample = new Runnable() {
        @Override public void run() {
            if (activePackage == null) return;
            AccessibilityNodeInfo root = getRootInActiveWindow();
            String caption = null;
            if (root != null) {
                try {
                    if (activePackage.contentEquals(String.valueOf(root.getPackageName())))
                        caption = visibleCaption(root);
                } finally { root.recycle(); }
            }
            if (caption != null) captionSeen = true;
            if (transitions.caption(caption, SystemClock.uptimeMillis())) countSwipe();
            report();
            if (activePackage != null) handler.postDelayed(this, 350);
        }
    };
    private boolean captionSeen;
    private int scrollEvents, indexedEvents;
    private String lastClass = "—";
    private void report() {
        diagnostic = "Scroll=" + scrollEvents + " · Index=" + indexedEvents
            + " · Caption=" + (captionSeen ? "+" : "−") + " · " + lastClass;
    }
    private void enter(String pkg) {
        if (!pkg.equals(activePackage)) {
            leave();
            activePackage = pkg;
            captionSeen = false;
            scrollEvents = indexedEvents = 0;
            lastClass = "—";
            handler.post(sample);
        }
        showBadge();
    }
    private void leave() {
        activePackage = null;
        handler.removeCallbacks(sample);
        transitions.reset();
        hideBadge();
    }
    private String visibleCaption(AccessibilityNodeInfo root) {
        for (String id : CAPTIONS) {
            List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByViewId(activePackage + ":id/" + id);
            String found = null;
            boolean ambiguous = false;
            for (AccessibilityNodeInfo node : nodes) {
                try {
                    if (!node.isVisibleToUser()) continue;
                    CharSequence text = node.getText();
                    if (text == null || text.length() == 0) text = node.getContentDescription();
                    if (text == null || text.length() == 0) continue;
                    String value = text.toString().trim();
                    if (value.isEmpty()) continue;
                    if (found != null && !found.equals(value)) ambiguous = true;
                    found = value;
                } finally { node.recycle(); }
            }
            if (!ambiguous && found != null) return found;
        }
        return null;
    }
    private void countSwipe() {
        boolean due = study.swipe();
        updateBadge();
        if (due && study.prefs.getBoolean("immediate", true)) open("quiz");
    }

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
                enter(pkg);
            } else if (leavesFeed(pkg, type, getPackageName(), e.isFullScreen())) {
                leave();
            }
            return;
        }
        if (!target(pkg)) return;
        enter(pkg);
        boolean selected = e.getEventType() == AccessibilityEvent.TYPE_VIEW_SELECTED;
        if (!selected) scrollEvents++;
        lastClass = type;
        String lower = type.toLowerCase(Locale.ROOT);
        boolean pager = lower.contains("pager");
        int viewportHeight = 0;
        if (!selected) {
            // Some clients expose the vertical video viewport as a generic or obfuscated view.
            AccessibilityNodeInfo source = e.getSource();
            if (source != null) {
                try {
                    Rect bounds = new Rect();
                    source.getBoundsInScreen(bounds);
                    android.util.DisplayMetrics screen = getResources().getDisplayMetrics();
                    boolean fullHeight = bounds.height() >= screen.heightPixels * 0.72
                        && bounds.width() >= screen.widthPixels * 0.85
                        && (android.os.Build.VERSION.SDK_INT < 28 || e.getScrollDeltaX() == 0);
                    pager |= fullHeight;
                    if (fullHeight) viewportHeight = bounds.height();
                } finally { source.recycle(); }
            }
        }
        int page = PageCounter.position(selected, e.getCurrentItemIndex(), e.getFromIndex(), e.getToIndex());
        if (pager && page >= 0) {
            indexedEvents++;
            if (transitions.page(e.getWindowId(), page, SystemClock.uptimeMillis())) countSwipe();
        } else if (!selected && android.os.Build.VERSION.SDK_INT >= 28 && viewportHeight > 0
                && transitions.motion(e.getScrollDeltaY(), viewportHeight, SystemClock.uptimeMillis())) {
            countSwipe();
        }
        report();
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
    @Override public void onInterrupt() { leave(); }
    @Override public void onDestroy() { leave(); super.onDestroy(); }
}

