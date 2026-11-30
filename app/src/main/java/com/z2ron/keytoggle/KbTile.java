package com.z2ron.keytoggle;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/** 빠른 설정(상단 알림창) 타일: 켜짐 = 키보드 차단 중 */
public class KbTile extends TileService {
    @Override public void onStartListening() { refresh(); }

    @Override public void onClick() {
        KbService s = KbService.inst;
        if (s == null) { Toast.makeText(this, "접근성에서 'z2roN 키보드 스위치'를 먼저 켜 주세요.", Toast.LENGTH_LONG).show(); return; }
        s.toggle();
        refresh();
    }

    private void refresh() {
        Tile t = getQsTile();
        if (t == null) return;
        KbService s = KbService.inst;
        boolean h = s != null && s.isHidden();
        t.setState(s == null ? Tile.STATE_INACTIVE : (h ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE));
        t.setLabel(h ? "키보드 차단 중" : "키보드 허용");
        t.updateTile();
    }
}
