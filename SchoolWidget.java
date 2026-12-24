package com.school.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import java.util.Calendar;

public class SchoolWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        Calendar c = Calendar.getInstance();
        int day = c.get(Calendar.DAY_OF_WEEK)-1;
        int now = c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);
        int count = SchoolData.SUBJECTS[day].length;
        int current = -1, next = -1;
        for (int i=0;i<count;i++) {
            int start=SchoolData.minutes(SchoolData.TIMES[i],false);
            int end=SchoolData.minutes(SchoolData.TIMES[i],true);
            if (now>=start && now<end) current=i;
            if (now<start && next==-1) next=i;
        }
        String headline, detail, remaining;
        if (current>=0) {
            headline="СЕЙЧАС  •  "+SchoolData.SUBJECTS[day][current];
            detail=SchoolData.TIMES[current]+"  •  кабинет "+SchoolData.ROOMS[day][current];
            int mins=SchoolData.minutes(SchoolData.TIMES[current],true)-now;
            remaining="До конца урока: "+mins+" мин.  •  Осталось уроков: "+(count-current-1);
        } else if (next>=0) {
            headline="СЛЕДУЮЩИЙ УРОК  •  "+SchoolData.SUBJECTS[day][next];
            detail=SchoolData.TIMES[next]+"  •  кабинет "+SchoolData.ROOMS[day][next];
            remaining="До начала: "+(SchoolData.minutes(SchoolData.TIMES[next],false)-now)+" мин.  •  Осталось уроков: "+(count-next);
        } else {
            headline=count==0 ? "СЕГОДНЯ ВЫХОДНОЙ" : "УРОКИ НА СЕГОДНЯ ЗАКОНЧИЛИСЬ";
            detail=count==0 ? "Отдыхай!" : "До завтра!";
            remaining="Всего уроков сегодня: "+count;
        }
        StringBuilder later=new StringBuilder();
        int from=current>=0?current+1:(next>=0?next+1:count);
        for(int i=from;i<count && i<from+3;i++) {
            if(later.length()>0) later.append("\n");
            later.append(SchoolData.SUBJECTS[day][i]).append("  ").append(SchoolData.TIMES[i].substring(0,5));
        }
        if(later.length()==0) later.append("Больше уроков нет");
        for (int id:ids) {
            RemoteViews v=new RemoteViews(context.getPackageName(),R.layout.widget_school);
            v.setTextViewText(R.id.day,SchoolData.DAYS[day]);
            v.setTextViewText(R.id.next,headline);
            v.setTextViewText(R.id.detail,detail);
            v.setTextViewText(R.id.remaining,remaining);
            v.setTextViewText(R.id.lessons,later.toString());
            v.setTextViewText(R.id.footer,count+" уроков сегодня  •  SCHOOL");
            manager.updateAppWidget(id,v);
        }
    }
}