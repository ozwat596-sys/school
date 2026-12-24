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
        int hour = c.get(Calendar.HOUR_OF_DAY), minute = c.get(Calendar.MINUTE);
        String next = "Расписание на сегодня";
        int now = hour*60+minute;
        for (int i=0;i<SchoolData.SUBJECTS[day].length;i++) {
            String[] p=SchoolData.TIMES[i].substring(0,5).split(":");
            int start=Integer.parseInt(p[0])*60+Integer.parseInt(p[1]);
            if (now < start) { next="ДАЛЕЕ  •  "+SchoolData.SUBJECTS[day][i]+" в "+SchoolData.TIMES[i].substring(0,5); break; }
            if (now >= start && now < start+40) { next="СЕЙЧАС  •  "+SchoolData.SUBJECTS[day][i]+"  "+SchoolData.TIMES[i]; break; }
        }
        for (int id:ids) {
            RemoteViews v=new RemoteViews(context.getPackageName(),R.layout.widget_school);
            v.setTextViewText(R.id.day,SchoolData.DAYS[day]);
            v.setTextViewText(R.id.next,next);
            v.setTextViewText(R.id.lessons,SchoolData.scheduleFor(day));
            v.setTextViewText(R.id.footer, SchoolData.SUBJECTS[day].length+" уроков  •  Первый звонок 11:50");
            manager.updateAppWidget(id,v);
        }
    }
}
