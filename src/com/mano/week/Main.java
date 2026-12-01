package com.mano.week;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0B0B1F"), CARD = Color.parseColor("#17173A"), ACC = Color.parseColor("#818CF8"),
            TXT = Color.parseColor("#F0F0FD"), SUB = Color.parseColor("#9A9AC0"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), DEEP = Color.parseColor("#2A2A6A");
    static final String[] DAYS = {"السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"};
    SharedPreferences sp; JSONArray ev; LinearLayout body, tabs; int day;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String hm(int m) { int h = m / 60, mm = m % 60; return String.format(Locale.US, "%d:%02d %s", h % 12 == 0 ? 12 : h % 12, mm, h < 12 ? "ص" : "م"); }
    int todayIdx() { int d = Calendar.getInstance().get(Calendar.DAY_OF_WEEK); return (d + 0) % 7; } // SAT=7 ->0, SUN=1 ->1
    void save() { sp.edit().putString("e", ev.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0); day = todayIdx();
        try { ev = new JSONArray(sp.getString("e", "[]")); } catch (Exception e) { ev = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🗓️ جدولي", 30, ACC, true));
        c.addView(tv("جدولك الأسبوعي: محاضرات، شغل، تمرين", 14, SUB, false));
        tabs = new LinearLayout(this); HorizontalScrollView hs = new HorizontalScrollView(this); hs.addView(tabs); c.addView(hs, lp(12));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(10));
        setContentView(sv); render();
    }

    void render() {
        tabs.removeAllViews(); int td = todayIdx();
        for (int i = 0; i < 7; i++) { final int k = i; int n = 0; for (int j = 0; j < ev.length(); j++) if (ev.optJSONObject(j).optInt("d") == i) n++;
            TextView t = tv(DAYS[i] + (n > 0 ? " (" + n + ")" : ""), 14, day == i ? Color.BLACK : (i == td ? ACC : TXT), true); t.setPadding(dp(13), dp(10), dp(13), dp(10)); t.setBackground(bg(day == i ? ACC : CARD, 14));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.setMarginEnd(dp(6)); t.setOnClickListener(v -> { day = k; render(); }); tabs.addView(t, p); }
        body.removeAllViews();
        TextView hd = tv(DAYS[day] + (day == td ? "  •  النهارده" : ""), 20, TXT, true); body.addView(hd);
        TextView add = tv("＋ موعد", 15, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(13), dp(14), dp(13)); add.setBackground(bg(ACC, 14)); add.setOnClickListener(v -> addEv()); body.addView(add, lp(10));
        List<Integer> idx = new ArrayList<>(); for (int j = 0; j < ev.length(); j++) if (ev.optJSONObject(j).optInt("d") == day) idx.add(j);
        Collections.sort(idx, (a, b) -> Integer.compare(ev.optJSONObject(a).optInt("s"), ev.optJSONObject(b).optInt("s")));
        if (idx.isEmpty()) body.addView(tv("يوم فاضي. دوس \"موعد\" لتضيف محاضرة أو شغل أو أي ارتباط.", 14, SUB, false), lp(14));
        Calendar now = Calendar.getInstance(); int nm = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        for (final int j : idx) { JSONObject o = ev.optJSONObject(j); int s = o.optInt("s"), e = o.optInt("e"); boolean live = day == td && nm >= s && nm < e, past = day == td && nm >= e;
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(live ? Color.parseColor("#14432B") : CARD, 14));
            c.addView(tv(o.optString("n"), 17, past ? SUB : TXT, true)); c.addView(tv(hm(s) + "  →  " + hm(e) + (live ? "   🟢 دلوقتي" : past ? "   ✔ خلص" : "") + (o.optString("p").isEmpty() ? "" : "   •   📍 " + o.optString("p")), 13, live ? GRN : SUB, false), lp(3));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف الموعد؟").setPositiveButton("حذف", (y, w) -> { ev.remove(j); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(8)); }
        body.addView(tv("الأسبوع يبدأ بالسبت. الرقم بين قوسين عدد مواعيد اليوم. ضغطة طويلة تحذف موعد. مفيش تنبيهات.", 12, SUB, false), lp(14));
    }

    void addEv() {
        final EditText n = new EditText(this); n.setHint("الاسم (مثال: محاضرة فيزياء)"); n.setSingleLine(true);
        final EditText p = new EditText(this); p.setHint("المكان (اختياري)"); p.setSingleLine(true);
        final int[] t = {9 * 60, 10 * 60};
        final TextView ts = tv("🕘 البداية: " + hm(t[0]) + " (دوس للتغيير)", 14, ACC, true), te = tv("🕙 النهاية: " + hm(t[1]) + " (دوس للتغيير)", 14, ACC, true);
        ts.setPadding(0, dp(12), 0, dp(6)); te.setPadding(0, dp(6), 0, dp(6));
        ts.setOnClickListener(v -> new TimePickerDialog(this, (pk, h, m) -> { t[0] = h * 60 + m; if (t[1] <= t[0]) t[1] = Math.min(1439, t[0] + 60); ts.setText("🕘 البداية: " + hm(t[0]) + " (دوس للتغيير)"); te.setText("🕙 النهاية: " + hm(t[1]) + " (دوس للتغيير)"); }, t[0] / 60, t[0] % 60, false).show());
        te.setOnClickListener(v -> new TimePickerDialog(this, (pk, h, m) -> { t[1] = h * 60 + m; te.setText("🕙 النهاية: " + hm(t[1]) + " (دوس للتغيير)"); }, t[1] / 60, t[1] % 60, false).show());
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); f.addView(n); f.addView(p); f.addView(ts); f.addView(te);
        new AlertDialog.Builder(this).setTitle("موعد يوم " + DAYS[day]).setView(f).setPositiveButton("حفظ", (x, w) -> {
            String s = n.getText().toString().trim(); if (s.isEmpty()) { Toast.makeText(this, "اكتب الاسم", Toast.LENGTH_SHORT).show(); return; } if (t[1] <= t[0]) { Toast.makeText(this, "النهاية لازم تكون بعد البداية", Toast.LENGTH_SHORT).show(); return; }
            try { JSONObject o = new JSONObject(); o.put("d", day); o.put("n", s); o.put("p", p.getText().toString().trim()); o.put("s", t[0]); o.put("e", t[1]); ev.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
