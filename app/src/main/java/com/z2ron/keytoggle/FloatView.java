package com.z2ron.keytoggle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;

/** 반투명 둥근 플로팅 버튼. 탭 = 키보드 차단/허용 전환, 드래그 = 위치 이동(좌우 가장자리로 붙음) */
class FloatView extends View {
    private final WindowManager wm;
    private final WindowManager.LayoutParams lp;
    private final Runnable onTap, onSave;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private final int slop;
    private boolean blocked;
    private boolean drag;
    private float dx, dy;
    private int sx, sy;

    FloatView(Context c, WindowManager wm, WindowManager.LayoutParams lp, Runnable onTap, Runnable onSave) {
        super(c);
        this.wm = wm; this.lp = lp; this.onTap = onTap; this.onSave = onSave;
        this.slop = ViewConfiguration.get(c).getScaledTouchSlop();
        setContentDescription("키보드 차단/허용 전환");
    }

    void setBlocked(boolean b) { blocked = b; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(blocked ? 0xFFE0566B : 0xFF3E8EF7);   // 차단=빨강, 허용=파랑
        c.drawCircle(w / 2, h / 2, r - 1, p);
        // 키보드 아이콘
        float kw = r * 1.25f, kh = r * 0.80f, l = w / 2 - kw / 2, t = h / 2 - kh / 2;
        p.setColor(0xFFFFFFFF);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, r * 0.08f));
        rf.set(l, t, l + kw, t + kh);
        c.drawRoundRect(rf, r * 0.12f, r * 0.12f, p);
        p.setStyle(Paint.Style.FILL);
        float k = kw / 9f;
        for (int row = 0; row < 2; row++)
            for (int i = 0; i < 4; i++) {
                float x = l + k * (1.2f + i * 2f), y = t + kh * (0.2f + row * 0.28f);
                c.drawRect(x, y, x + k, y + k * 0.9f, p);
            }
        c.drawRect(l + k * 2.2f, t + kh * 0.76f, l + kw - k * 2.2f, t + kh * 0.76f + k * 0.8f, p);
        if (blocked) {   // 차단 표시: 사선
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(Math.max(3f, r * 0.14f));
            c.drawLine(w / 2 - r * 0.7f, h / 2 + r * 0.7f, w / 2 + r * 0.7f, h / 2 - r * 0.7f, p);
        }
    }

    private void clamp() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        lp.x = Math.max(0, Math.min(lp.x, dm.widthPixels - lp.width));
        lp.y = Math.max(0, Math.min(lp.y, dm.heightPixels - lp.height));
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dx = e.getRawX(); dy = e.getRawY(); sx = lp.x; sy = lp.y; drag = false;
                return true;
            case MotionEvent.ACTION_MOVE: {
                float mx = e.getRawX() - dx, my = e.getRawY() - dy;
                if (!drag && Math.hypot(mx, my) > slop) drag = true;
                if (drag) { lp.x = (int) (sx + mx); lp.y = (int) (sy + my); clamp(); wm.updateViewLayout(this, lp); }
                return true;
            }
            case MotionEvent.ACTION_UP:
                if (!drag) {
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    onTap.run();
                } else {
                    DisplayMetrics dm = getResources().getDisplayMetrics();
                    lp.x = (lp.x + lp.width / 2 < dm.widthPixels / 2) ? 0 : dm.widthPixels - lp.width;
                    clamp(); wm.updateViewLayout(this, lp); onSave.run();
                }
                return true;
            default:
                return true;
        }
    }
}
