package com.school.widget;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.bluetooth.BluetoothAdapter;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Calendar;

public class MainActivity extends Activity {
    private LinearLayout root, content, nav;
    private int page = 0;
    private final int white = Color.WHITE, muted = 0xffA6A9B4;
    private int dp(float v) { return (int)(v*getResources().getDisplayMetrics().density+.5f); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xff090A0D);
        getWindow().setNavigationBarColor(0xff090A0D);
        buildShell();
        showPage();
    }
    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{color, 0xee15171d});
        d.setCornerRadius(dp(24));
        d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold?Typeface.BOLD:Typeface.NORMAL));
        return t;
    }
    private LinearLayout column() { LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    private void buildShell() {
        root=column(); root.setBackgroundColor(0xff090A0D);
        ScrollView scroll=new ScrollView(this); content=column(); content.setPadding(dp(20),dp(24),dp(20),dp(22)); scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(dp(8),dp(10),dp(8),dp(12)); nav.setBackground(shape(0xff17191f,0x33ffffff));
        String[] labels={"⌂\nГлавная","▦\nРасписание","⚙\nНастройки"};
        for(int i=0;i<3;i++){ final int p=i; TextView v=text(labels[i],13,muted,true); v.setGravity(Gravity.CENTER); v.setPadding(dp(8),dp(5),dp(8),dp(5)); nav.addView(v,new LinearLayout.LayoutParams(0,-2,1)); v.setOnClickListener(w->{page=p;showPage();}); }
        root.addView(nav,new LinearLayout.LayoutParams(-1,-2)); setContentView(root);
    }
    private void card(LinearLayout parent, View child) {
        LinearLayout wrap=column(); wrap.setPadding(dp(16),dp(15),dp(16),dp(15)); wrap.setBackground(shape(0xff252830,0x44ffffff));
        wrap.addView(child); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(12); parent.addView(wrap,lp);
    }
    private void heading(String title, String sub) {
        content.removeAllViews();
        TextView h=text(title,30,white,true); content.addView(h);
        TextView s=text(sub,13,muted,false); s.setPadding(0,dp(3),0,dp(18)); content.addView(s);
    }
    private void showPage() {
        if(page==0) home(); else if(page==1) schedule(); else settings();
        for(int i=0;i<nav.getChildCount();i++) ((TextView)nav.getChildAt(i)).setTextColor(i==page?white:muted);
    }
    private int day(){ return Calendar.getInstance().get(Calendar.DAY_OF_WEEK)-1; }
    private void home() {
        heading("SCHOOL","ТВОЙ ШКОЛЬНЫЙ ПОМОЩНИК");
        int d=day(), now=Calendar.getInstance().get(Calendar.HOUR_OF_DAY)*60+Calendar.getInstance().get(Calendar.MINUTE);
        int current=-1, next=-1;
        for(int i=0;i<SchoolData.SUBJECTS[d].length;i++){
            String st=SchoolData.TIMES[i].substring(0,5); String[] z=st.split(":"); int m=Integer.parseInt(z[0])*60+Integer.parseInt(z[1]);
            if(now>=m && now<m+40) current=i;
            if(now<m && next<0) next=i;
        }
        LinearLayout hero=column(); hero.addView(text(current>=0?"ТЕКУЩИЙ УРОК": "СЛЕДУЮЩИЙ УРОК",11,muted,true));
        String subject=current>=0?SchoolData.SUBJECTS[d][current]:(next>=0?SchoolData.SUBJECTS[d][next]:"Уроки закончились");
        hero.addView(text(subject,25,white,true));
        hero.addView(text(current>=0?"Кабинет "+SchoolData.room(d,subject):next>=0?"Кабинет "+SchoolData.room(d,subject):"Расписание на завтра",14,muted,false));
        card(content,hero);
        LinearLayout stats=new LinearLayout(this); stats.setGravity(Gravity.CENTER_VERTICAL);
        int left=Math.max(0,SchoolData.SUBJECTS[d].length-(current>=0?current+1:next>=0?next:SchoolData.SUBJECTS[d].length));
        stats.addView(text("ОСТАЛОСЬ УРОКОВ   "+left,14,white,true),new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(text("ДО КОНЦА ДНЯ   "+(SchoolData.SUBJECTS[d].length>0?SchoolData.TIMES[SchoolData.SUBJECTS[d].length-1].substring(6):"—"),12,muted,true));
        card(content,stats);
        TextView sh=text("РАСПИСАНИЕ НА СЕГОДНЯ",17,white,true); sh.setPadding(0,dp(6),0,dp(10)); content.addView(sh);
        for(int i=0;i<SchoolData.SUBJECTS[d].length;i++) {
            String name=SchoolData.SUBJECTS[d][i];
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            TextView a=text(name+"\nКабинет "+SchoolData.room(d,name),14,white,true); row.addView(a,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(text(SchoolData.TIMES[i],12,muted,false)); card(content,row);
        }
        deviceCard();
    }
    private void schedule() {
        heading("Расписание","УРОКИ ПО ДНЯМ НЕДЕЛИ");
        for(int d=1;d<=5;d++){
            TextView dayTitle=text(SchoolData.DAYS[d],13,muted,true); dayTitle.setPadding(0,dp(10),0,dp(8)); content.addView(dayTitle);
            TextView list=text(SchoolData.scheduleFor(d),14,white,false); list.setLineSpacing(dp(7),1f); card(content,list);
        }
    }
    private void deviceCard() {
        TextView title=text("СТАТУС УСТРОЙСТВА",16,white,true); title.setPadding(0,dp(5),0,dp(10)); content.addView(title);
        LinearLayout info=column();
        Intent battery=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level= battery==null? -1 : battery.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
        int scale= battery==null?100:battery.getIntExtra(BatteryManager.EXTRA_SCALE,100);
        int pct=level<0?0:Math.round(level*100f/scale);
        int status=battery==null?-1:battery.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
        info.addView(text("Батарея   "+(level<0?"—":pct+"%")+(status==BatteryManager.BATTERY_STATUS_CHARGING?"  ·  Заряжается":""),
                16,white,true));
        ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        Network n=cm==null?null:cm.getActiveNetwork(); NetworkCapabilities caps=cm==null||n==null?null:cm.getNetworkCapabilities(n);
        boolean wifi=caps!=null&&caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        info.addView(text("Wi-Fi   ·   "+(wifi?"Подключён":"Не подключён"),14,muted,false));
        BluetoothAdapter bt=BluetoothAdapter.getDefaultAdapter();
        String btState = "Нет адаптера";
        if (bt != null) {
            try { btState = bt.isEnabled() ? "Включён" : "Выключен"; }
            catch (SecurityException ignored) { btState = "Нужно разрешение Android"; }
        }
        info.addView(text("Bluetooth   ·   "+btState,14,muted,false));
        AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE); boolean headset=false;
        if(am!=null) for(AudioDeviceInfo dev:am.getDevices(AudioManager.GET_DEVICES_OUTPUTS))
            if(dev.getType()==AudioDeviceInfo.TYPE_WIRED_HEADPHONES||dev.getType()==AudioDeviceInfo.TYPE_WIRED_HEADSET||dev.getType()==AudioDeviceInfo.TYPE_BLUETOOTH_A2DP||dev.getType()==AudioDeviceInfo.TYPE_BLE_HEADSET) headset=true;
        info.addView(text("Наушники   ·   "+(headset?"Подключены":"Не подключены"),14,muted,false));
        info.addView(text("Сеть и аксессуары обновляются при открытии приложения.",11,muted,false));
        card(content,info);
    }
    private void settings() {
        heading("Настройки","ПАРАМЕТРЫ SCHOOL");
        TextView about=text("Визуальный стиль\nMonochrome Minimal Premium\n\nШрифт: системный sans-serif\nВиджет: Hybrid Glass\n\nСтатус устройства показывает только сведения, доступные Android приложению.",15,white,false);
        card(content,about);
        TextView hint=text("Чтобы добавить виджет: удерживай пустое место на главном экране → Виджеты → SCHOOL.",13,muted,false); card(content,hint);
    }
}
