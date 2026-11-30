package com.z2ron.keytoggle;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityService.SoftKeyboardController;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.service.quicksettings.TileService;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

/**
 * 접근성 서비스: 소프트(화상) 키보드 표시 방식을 SHOW_MODE_HIDDEN(차단) / SHOW_MODE_AUTO(자동)로 전환하고,
 * 화면 위에 반투명 플로팅 버튼을 띄웁니다. 화면 내용은 읽지 않습니다.
 */
public class KbService extends AccessibilityService {
    static volatile KbService inst;
    private WindowManager wm;
    private FloatView fv;
    private SharedPreferences sp;

    private final SharedPreferences.OnSharedPreferenceChangeListener pl = (p, k) -> {
        if ("show".equals(k) || "alpha".equals(k) || "size".equals(k) || "reset".equals(k)) rebuildFloat();
    };
    private final SoftKeyboardController.OnShowModeChangedListener ml = (c, mode) -> {
        boolean h = mode == SoftKeyboardController.SHOW_MODE_HIDDEN;
        if (sp != null) sp.edit().putBoolean("hidden", h).apply();
        if (fv != null) fv.setBlocked(h);
        updateTile();
    };

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        inst = this;
        sp = getSharedPreferences("kt", MODE_PRIVATE);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        SoftKeyboardController c = getSoftKeyboardController();
        c.addOnShowModeChangedListener(ml);
        c.setShowMode(sp.getBoolean("hidden", false) ? SoftKeyboardController.SHOW_MODE_HIDDEN : SoftKeyboardController.SHOW_MODE_AUTO);
        sp.registerOnSharedPreferenceChangeListener(pl);
        rebuildFloat();
        updateTile();
    }

    boolean isHidden() { return getSoftKeyboardController().getShowMode() == SoftKeyboardController.SHOW_MODE_HIDDEN; }

    void setHidden(boolean h) {
        getSoftKeyboardController().setShowMode(h ? SoftKeyboardController.SHOW_MODE_HIDDEN : SoftKeyboardController.SHOW_MODE_AUTO);
        sp.edit().putBoolean("hidden", h).apply();
        if (fv != null) fv.setBlocked(h);
        updateTile();
    }

    void toggle() { setHidden(!isHidden()); }

    private void updateTile() {
        try { TileService.requestListeningState(this, new ComponentName(this, KbTile.class)); } catch (Exception ignored) { }
    }

    private void removeFloat() {
        if (fv != null) { try { wm.removeView(fv); } catch (Exception ignored) { } fv = null; }
    }

    private void rebuildFloat() {
        removeFloat();
        if (!sp.getBoolean("show", true)) return;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int size = Math.round(sp.getInt("size", 52) * dm.density);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(size, size,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        int fx = sp.getInt("fx", -1), fy = sp.getInt("fy", -1);
        lp.x = fx < 0 ? dm.widthPixels - size : fx;
        lp.y = fy < 0 ? dm.heightPixels / 3 : fy;
        lp.x = Math.max(0, Math.min(lp.x, dm.widthPixels - size));
        lp.y = Math.max(0, Math.min(lp.y, dm.heightPixels - size));
        fv = new FloatView(this, wm, lp, this::toggle,
                () -> sp.edit().putInt("fx", lp.x).putInt("fy", lp.y).apply());
        fv.setAlpha(sp.getInt("alpha", 55) / 100f);
        fv.setBlocked(isHidden());
        wm.addView(fv, lp);
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration c) {
        super.onConfigurationChanged(c);
        if (sp != null && wm != null) rebuildFloat();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    @Override public boolean onUnbind(android.content.Intent i) {
        removeFloat();
        if (sp != null) sp.unregisterOnSharedPreferenceChangeListener(pl);
        inst = null;
        return super.onUnbind(i);
    }
}
