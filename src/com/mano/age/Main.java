package com.mano.age;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#190B14"), CARD = Color.parseColor("#2D1424"), ACC = Color.parseColor("#F9A8D4"),
            TXT = Color.parseColor("#FFEFF7"), SUB = Color.parseColor("#C29AB1"), GLD = Color.parseColor("#FBBF24");
    static final String[] DAYS = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    int by = 0, bm = 0, bd = 0, ty, tm, td; TextView b1, b2; LinearLayout res;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String ds(int y, int m, int d) { return d + "/" + (m + 1) + "/" + y; }
    static Calendar cal(int y, int m, int d) { Calendar c = Calendar.getInstance(); c.clear(); c.set(y, m, d, 12, 0, 0); return c; }
    static long days(Calendar a, Calendar b) { return Math.round((b.getTimeInMillis() - a.getTimeInMillis()) / 86400000.0); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Calendar n = Calendar.getInstance(); ty = n.get(Calendar.YEAR); tm = n.get(Calendar.MONTH); td = n.get(Calendar.DAY_OF_MONTH);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🎂 حاسبة العمر", 28, ACC, true));
        c.addView(tv("عمرك بالسنين والشهور والأيام، وكام يوم على عيد ميلادك. وتقدر تحسب الفرق بين أي تاريخين", 14, SUB, false));
        b1 = btn("📅 تاريخ الميلاد (أو البداية)"); b2 = btn("📅 اليوم (أو النهاية): " + ds(ty, tm, td));
        b1.setOnClickListener(v -> new DatePickerDialog(this, (d0, y, m, d) -> { by = y; bm = m; bd = d; b1.setText("📅 " + ds(y, m, d)); calc(); }, by == 0 ? 2000 : by, bm, by == 0 ? 1 : bd).show());
        b2.setOnClickListener(v -> new DatePickerDialog(this, (d0, y, m, d) -> { ty = y; tm = m; td = d; b2.setText("📅 النهاية: " + ds(y, m, d)); calc(); }, ty, tm, td).show());
        c.addView(b1, lp(16)); c.addView(b2, lp(8));
        res = new LinearLayout(this); res.setOrientation(LinearLayout.VERTICAL); c.addView(res, lp(10));
        setContentView(sv);
    }

    TextView btn(String s) { TextView t = tv(s, 15, Color.BLACK, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(12), dp(13), dp(12), dp(13)); t.setBackground(bg(ACC, 12)); return t; }

    void card(String label, String val, int col) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(11), dp(14), dp(11)); c.setBackground(bg(CARD, 12));
        c.addView(tv(label, 12, SUB, false)); c.addView(tv(val, 18, col, true), lp(2)); res.addView(c, lp(8));
    }

    void calc() {
        res.removeAllViews();
        if (by == 0) return;
        Calendar a = cal(by, bm, bd), z = cal(ty, tm, td);
        if (z.before(a)) { res.addView(tv("تاريخ النهاية قبل البداية", 15, GLD, true)); return; }
        int y = ty - by, m = tm - bm, d = td - bd;
        if (d < 0) { m--; Calendar pm = cal(ty, tm - 1, 1); d += pm.getActualMaximum(Calendar.DAY_OF_MONTH); }
        if (m < 0) { y--; m += 12; }
        long total = days(a, z);
        card("الفرق", y + " سنة و " + m + " شهر و " + d + " يوم", ACC);
        card("بالأيام", total + " يوم (" + (total / 7) + " أسبوع و " + (total % 7) + " يوم)", TXT);
        card("بالشهور تقريباً", (y * 12 + m) + " شهر", TXT);
        card("بالساعات تقريباً", String.format(Locale.US, "%,d", total * 24) + " ساعة", TXT);
        card("يوم الميلاد كان", DAYS[a.get(Calendar.DAY_OF_WEEK) - 1], TXT);
        Calendar nb = cal(ty, bm, bd);
        if (bm == 1 && bd == 29 && !new GregorianCalendar().isLeapYear(ty)) nb = cal(ty, 1, 28);
        if (nb.before(z)) { int ny = ty + 1; nb = cal(ny, bm, bd); if (bm == 1 && bd == 29 && !new GregorianCalendar().isLeapYear(ny)) nb = cal(ny, 1, 28); }
        long left = days(z, nb);
        card("عيد الميلاد الجاي", left == 0 ? "النهاردة! كل سنة وأنت طيب 🎉" : "بعد " + left + " يوم (" + DAYS[nb.get(Calendar.DAY_OF_WEEK) - 1] + ")", GLD);
    }
}
