package com.z2ron.keytoggle;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private SharedPreferences sp;
    private TextView status;
    private Button toggleBtn;

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView tv(String s, int sp_, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp_);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(8), 0, dp(4));
        return t;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("kt", MODE_PRIVATE);
        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(dp(20), dp(20), dp(20), dp(30));
        sv.addView(ll);
        setContentView(sv);

        ll.addView(tv("⌨ z2roN 키보드 스위치", 22, true));
        ll.addView(tv("웹사이트·앱에서 자동으로 올라오는 화상(터치) 키보드를 화면의 반투명 버튼으로 바로 켜고 끕니다.", 14, false));

        status = tv("", 16, true);
        ll.addView(status);

        Button acc = new Button(this);
        acc.setText("① 접근성 설정 열기 → 'z2roN 키보드 스위치' 켜기");
        acc.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        ll.addView(acc);

        toggleBtn = new Button(this);
        toggleBtn.setOnClickListener(v -> { KbService s = KbService.inst; if (s != null) { s.toggle(); refresh(); } });
        ll.addView(toggleBtn);

        Switch sw = new Switch(this);
        sw.setText("플로팅 버튼 표시");
        sw.setChecked(sp.getBoolean("show", true));
        sw.setOnCheckedChangeListener((CompoundButton c, boolean on) -> sp.edit().putBoolean("show", on).apply());
        sw.setPadding(0, dp(12), 0, dp(12));
        ll.addView(sw);

        ll.addView(tv("버튼 투명도", 14, true));
        SeekBar a = new SeekBar(this);
        a.setMax(80);   // 20~100 %
        a.setProgress(sp.getInt("alpha", 55) - 20);
        a.setOnSeekBarChangeListener(new SimpleSeek(p -> sp.edit().putInt("alpha", p + 20).apply()));
        ll.addView(a);

        ll.addView(tv("버튼 크기", 14, true));
        SeekBar z = new SeekBar(this);
        z.setMax(60);   // 36~96 dp
        z.setProgress(sp.getInt("size", 52) - 36);
        z.setOnSeekBarChangeListener(new SimpleSeek(p -> sp.edit().putInt("size", p + 36).apply()));
        ll.addView(z);

        Button rs = new Button(this);
        rs.setText("버튼 위치 초기화");
        rs.setOnClickListener(v -> sp.edit().remove("fx").remove("fy").putLong("reset", System.currentTimeMillis()).apply());
        ll.addView(rs);

        ll.addView(tv("사용 방법", 16, true));
        ll.addView(tv("• 파란 버튼 = 키보드 허용(평소처럼 자동 표시)\n• 빨간 버튼(사선) = 키보드 차단(입력칸을 눌러도 올라오지 않음)\n• 버튼을 한 번 터치하면 전환, 길게 끌면 위치 이동(좌우 가장자리에 붙음)\n• 상단 빠른 설정 패널의 '키보드 차단' 타일로도 전환할 수 있습니다.\n• 차단을 풀면 입력칸을 다시 한 번 눌러야 키보드가 나타날 수 있습니다.\n• 안드로이드 13 이상에서 접근성 항목이 회색이면: 설정 → 앱 → z2roN 키보드 스위치 → ⋮ → '제한된 설정 허용' 후 다시 켜세요.\n• 이 앱은 화면 내용을 읽거나 저장하지 않으며 인터넷 권한도 없습니다.", 14, false));
    }

    interface IntCb { void on(int p); }
    static class SimpleSeek implements SeekBar.OnSeekBarChangeListener {
        final IntCb cb; SimpleSeek(IntCb cb) { this.cb = cb; }
        public void onProgressChanged(SeekBar s, int p, boolean u) { }
        public void onStartTrackingTouch(SeekBar s) { }
        public void onStopTrackingTouch(SeekBar s) { cb.on(s.getProgress()); }
    }

    private boolean serviceOn() {
        String en = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (en == null) return false;
        ComponentName cn = new ComponentName(this, KbService.class);
        return en.contains(cn.flattenToString()) || en.contains(cn.flattenToShortString());
    }

    private void refresh() {
        boolean on = serviceOn() && KbService.inst != null;
        status.setText(on ? "● 서비스 켜짐" : "○ 서비스 꺼짐 — 아래 ①을 먼저 하세요");
        status.setTextColor(on ? 0xFF1B8A4B : 0xFFC62828);
        KbService s = KbService.inst;
        toggleBtn.setEnabled(s != null);
        toggleBtn.setText(s == null ? "키보드 차단/허용 전환 (서비스 켜진 뒤 사용)" : (s.isHidden() ? "지금: 키보드 차단 중 → 터치하면 허용" : "지금: 키보드 허용 → 터치하면 차단"));
    }

    @Override protected void onResume() { super.onResume(); refresh(); }
}
