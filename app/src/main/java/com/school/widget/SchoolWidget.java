package com.school.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.widget.RemoteViews;
import java.util.Calendar;

public class SchoolWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        Calendar c=Calendar.getInstance(); int day=c.get(Calendar.DAY_OF_WEEK)-1;
        int now=c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);
        String current="Уроки закончились";
        for(int i=0;i<SchoolData.SUBJECTS[day].length;i++){
            String[] p=SchoolData.TIMES[i].substring(0,5).split(":");
            int start=Integer.parseInt(p[0])*60+Integer.parseInt(p[1]);
            if(now>=start&&now<start+40){current=SchoolData.SUBJECTS[day][i]+"  ·  каб. "+SchoolData.room(day,SchoolData.SUBJECTS[day][i]);break;}
            if(now<start){current="ДАЛЕЕ  ·  "+SchoolData.SUBJECTS[day][i]+"  ·  "+SchoolData.TIMES[i];break;}
        }
        Intent b=context.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level=b==null?-1:b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
        int scale=b==null?100:b.getIntExtra(BatteryManager.EXTRA_SCALE,100);
        String battery=level<0?"—":Math.round(level*100f/scale)+"%";
        ConnectivityManager cm=(ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network n=cm==null?null:cm.getActiveNetwork(); NetworkCapabilities caps=cm==null||n==null?null:cm.getNetworkCapabilities(n);
        String wifi=caps!=null&&caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi подключён":"Wi-Fi нет";
        for(int id:ids){
            RemoteViews v=new RemoteViews(context.getPackageName(),R.layout.widget_school);
            v.setTextViewText(R.id.day,SchoolData.DAYS[day]);
            v.setTextViewText(R.id.next,current);
            v.setTextViewText(R.id.lessons,SchoolData.scheduleFor(day));
            v.setTextViewText(R.id.footer,"Батарея "+battery+"  •  "+wifi);
            manager.updateAppWidget(id,v);
        }
    }
}
