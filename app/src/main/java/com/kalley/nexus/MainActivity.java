package com.kalley.nexus;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(5, 11, 24);
    private final int CYAN = Color.rgb(32, 200, 255);
    private final int WHITE = Color.WHITE;
    private LinearLayout root;
    private TextView clock;
    private final Handler handler = new Handler();
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (clock != null) clock.setText(new SimpleDateFormat("HH:mm  |  EEE, d MMM", new Locale("es", "CO")).format(new Date()));
            handler.postDelayed(this, 30000);
        }
    };

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        getWindow().setNavigationBarColor(BG);
        getWindow().setStatusBarColor(BG);
        buildScreen();
        handler.post(tick);
    }

    @Override protected void onDestroy() { handler.removeCallbacks(tick); super.onDestroy(); }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) handler.postDelayed(() -> {
            if (getCurrentFocus() == null) focusApps();
        }, 350);
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        View focused = getCurrentFocus();
        if (focused == null) {
            focusApps();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN &&
                focused.getTop() < dp(220)) {
            focusApps();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP &&
                focused.getTop() > dp(300)) {
            if (root != null && root.getChildCount() > 1) {
                root.getChildAt(1).requestFocus();
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }


    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable panel(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{color, Color.rgb(10, 24, 48)});
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView text(String s, int size, boolean bold, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setGravity(Gravity.CENTER_VERTICAL); t.setIncludeFontPadding(true); return t;
    }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void buildScreen() {
        ScrollView page = new ScrollView(this); page.setFillViewport(true); page.setBackgroundColor(BG);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(34), dp(16), dp(34), dp(24));
        page.addView(root); setContentView(page);

        LinearLayout header = row();
        TextView brand = text("KALLEY", 25, true, WHITE); header.addView(brand, new LinearLayout.LayoutParams(dp(130), dp(48)));
        TextView tv = text("▣  Google TV", 15, false, 0xffC8D8EA); header.addView(tv, new LinearLayout.LayoutParams(dp(150), dp(48)));
        String[] tabs = {"⌂  Inicio", "▣  Películas", "▣  Series", "▦  Apps", "♧  Juegos", "⚙  Ajustes"};
        LinearLayout nav = row(); nav.setBackground(panel(0xff0A1B32, 0xff24577D, 28)); nav.setPadding(dp(8), dp(4), dp(8), dp(4));
        for (int i=0;i<tabs.length;i++) {
            TextView b = text(tabs[i], 14, i==0, WHITE); b.setGravity(Gravity.CENTER); b.setFocusable(true); b.setPadding(dp(12),0,dp(12),0);
            if (i==0) b.setBackground(panel(0xff07517A, CYAN, 24));
            final int index=i; b.setOnClickListener(v -> { if(index==3) focusApps(); else if(index==5) openSettings(); else if(index==0) pageTop(); });
            nav.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)));
        }
        header.addView(nav, new LinearLayout.LayoutParams(0, dp(50), 1));
        clock = text("", 15, true, WHITE); clock.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL); header.addView(clock, new LinearLayout.LayoutParams(dp(190), dp(48)));
        root.addView(header);

        TextView hero = text("TU ENTRETENIMIENTO, A TU MANERA\n\nKALLEY  •  NEXUS\n\nAccede rápido a tus aplicaciones, contenido y ajustes. Todo desde un solo lugar.\n\n▶  Explorar aplicaciones", 20, true, WHITE);
        hero.setPadding(dp(42), dp(24), dp(24), dp(24)); hero.setGravity(Gravity.CENTER_VERTICAL); hero.setFocusable(true);
        hero.setBackground(panel(0xff17243A, 0xff168BD0, 24));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(190)); hp.setMargins(0, dp(20), 0, dp(18)); root.addView(hero, hp);

        addSectionTitle("Mis aplicaciones");
        HorizontalScrollView appScroll = new HorizontalScrollView(this); appScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout apps = row(); apps.setPadding(dp(2), dp(8), dp(2), dp(10));
        List<ResolveInfo> installed = getLaunchableApps();
        if (installed.isEmpty()) {
            TextView empty = text("No se encontraron aplicaciones. Revisa los permisos del sistema.", 16, false, WHITE); apps.addView(empty);
        } else {
            for (ResolveInfo info : installed) {
                String label = info.loadLabel(getPackageManager()).toString();
                String pkg = info.activityInfo.packageName;
                LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setGravity(Gravity.CENTER);
                card.setBackground(panel(0xff10223B, 0xff1A739F, 18)); card.setFocusable(true); card.setClickable(true); card.setPadding(dp(10), dp(8), dp(10), dp(8));
                ImageView icon = new ImageView(this); icon.setImageDrawable(info.loadIcon(getPackageManager())); icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                card.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
                TextView name = text(label, 12, true, WHITE); name.setGravity(Gravity.CENTER); name.setMaxLines(1); name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                card.addView(name, new LinearLayout.LayoutParams(dp(94), dp(28)));
                card.setOnClickListener(v -> launch(pkg));
                card.setOnFocusChangeListener((v, focused) -> card.setBackground(panel(focused ? 0xff07517A : 0xff10223B, focused ? CYAN : 0xff1A739F, 18)));
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(116), dp(104)); cp.setMargins(0,0,dp(12),0); apps.addView(card, cp);
            }
        }
        appScroll.addView(apps); root.addView(appScroll);

        addSectionTitle("Recomendado para ti");
        HorizontalScrollView recScroll = new HorizontalScrollView(this); recScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout recs = row(); recs.setPadding(dp(2), dp(8), dp(2), dp(10));
        String[] titles = {"Cine y series", "Acción", "Aventura", "Documentales", "Anime", "Música"};
        int[] colors = {0xff17395A,0xff34213B,0xff174B55,0xff49351D,0xff1B2B59,0xff173D42};
        for (int i=0;i<titles.length;i++) {
            TextView tile = text(titles[i], 17, true, WHITE); tile.setGravity(Gravity.BOTTOM|Gravity.LEFT); tile.setPadding(dp(14),dp(10),dp(10),dp(12)); tile.setFocusable(true); tile.setBackground(panel(colors[i],0xff23618A,16));
            tile.setOnFocusChangeListener((v,f)->tile.setBackground(panel(f?0xff07517A:colors[0],f?CYAN:0xff23618A,16)));
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(dp(178),dp(94)); tp.setMargins(0,0,dp(12),0); recs.addView(tile,tp);
        }
        recScroll.addView(recs); root.addView(recScroll);

        LinearLayout footer = row(); footer.setPadding(0,dp(14),0,0);
        String[] info = {"☼  Valledupar", "▤  Tus aplicaciones", "⌘  Entradas HDMI / USB"};
        for(String s:info) { TextView chip=text(s,13,false,0xffC5D7EA); chip.setGravity(Gravity.CENTER); chip.setBackground(panel(0xff0B1B30,0xff174D70,16)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1); p.setMargins(0,0,dp(10),0); footer.addView(chip,p); }
        root.addView(footer);
        // Initial focus works with a TV remote without requiring touch.
        // El foco se asigna cuando la ventana ya está lista.\n        hero.setFocusable(true);
    }

    private void addSectionTitle(String title) {
        TextView t=text(title,18,true,WHITE); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(34)); p.setMargins(dp(2),dp(4),0,0); root.addView(t,p);
    }
    private List<ResolveInfo> getLaunchableApps() {
        PackageManager pm=getPackageManager(); Intent lean=new Intent(Intent.ACTION_MAIN); lean.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> list=pm.queryIntentActivities(lean,0);
        Intent normal=new Intent(Intent.ACTION_MAIN); normal.addCategory(Intent.CATEGORY_LAUNCHER);
        for(ResolveInfo r:pm.queryIntentActivities(normal,0)) { boolean exists=false; for(ResolveInfo x:list) if(x.activityInfo.packageName.equals(r.activityInfo.packageName)){exists=true;break;} if(!exists) list.add(r); }
        Collections.sort(list,(a,b)->a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
        return list;
    }
    private void launch(String pkg) { try { Intent i=getPackageManager().getLaunchIntentForPackage(pkg); if(i!=null) startActivity(i); } catch(Exception ignored){} }
    private void focusApps() { if(root!=null) { for(int i=0;i<root.getChildCount();i++) if(root.getChildAt(i) instanceof HorizontalScrollView){ HorizontalScrollView h=(HorizontalScrollView)root.getChildAt(i); if(h.getChildCount()>0 && ((ViewGroup)h.getChildAt(0)).getChildCount()>0){ ((ViewGroup)h.getChildAt(0)).getChildAt(0).requestFocus(); return; }} } }
    private void openSettings() { try { startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); } catch(Exception ignored){} }
    private void pageTop() { if(root!=null && root.getParent() instanceof ScrollView) ((ScrollView)root.getParent()).smoothScrollTo(0,0); }
}
