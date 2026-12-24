package com.school.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.util.Calendar;

public class SchoolWidget extends AppWidgetProvider {
    private int nextSchoolDay(int day) {
        int d = day;
        do { d = (d + 1) % 7; } while (d == 0 || d == 6);
        return d;
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        Calendar c = Calendar.getInstance();
        int day = c.get(Calendar.DAY_OF_WEEK) - 1;
        int now = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
        int count = SchoolData.SUBJECTS[day].length;
        int current = -1, next = -1;

        for (int i = 0; i < count; i++) {
            int start = SchoolData.minutes(SchoolData.TIMES[i], false);
            int end = SchoolData.minutes(SchoolData.TIMES[i], true);
            if (now >= start && now < end) current = i;
            if (now < start && next == -1) next = i;
        }

        boolean tomorrowMode = (count == 0) || (current == -1 && next == -1);
        int displayDay = tomorrowMode ? nextSchoolDay(day) : day;
        String headline, detail, remaining, footer;
        StringBuilder later = new StringBuilder();

        if (tomorrowMode) {
            int tomorrowCount = SchoolData.SUBJECTS[displayDay].length;
            headline = "РАСПИСАНИЕ НА ЗАВТРА";
            detail = SchoolData.DAYS[displayDay] + "  •  Собирай портфель";
            remaining = "Завтра уроков: " + tomorrowCount;
            footer = "Полное расписание  •  SCHOOL DEMO";
            for (int i = 0; i < tomorrowCount; i++) {
                if (later.length() > 0) later.append("\n");
                later.append(i + 1).append(". ").append(SchoolData.SUBJECTS[displayDay][i])
                    .append("  •  ").append(SchoolData.ROOMS[displayDay][i])
                    .append("  •  ").append(SchoolData.TIMES[i]);
            }
            if (later.length() == 0) later.append("Выходной 🎉");
        } else if (current >= 0) {
            headline = "СЕЙЧАС  •  " + SchoolData.SUBJECTS[day][current];
            detail = SchoolData.TIMES[current] + "  •  кабинет " + SchoolData.ROOMS[day][current];
            int mins = SchoolData.minutes(SchoolData.TIMES[current], true) - now;
            remaining = "До конца урока: " + mins + " мин.  •  Осталось: " + (count - current - 1);
            footer = "Прогресс: " + (current + 1) + " из " + count + " уроков";
            for (int i = current + 1; i < count && i < current + 4; i++) {
                if (later.length() > 0) later.append("\n");
                later.append(SchoolData.SUBJECTS[day][i]).append("  •  каб. ")
                    .append(SchoolData.ROOMS[day][i]).append("  •  ").append(SchoolData.TIMES[i]);
            }
            if (later.length() == 0) later.append("Больше уроков нет");
        } else {
            headline = "СЛЕДУЮЩИЙ УРОК  •  " + SchoolData.SUBJECTS[day][next];
            detail = SchoolData.TIMES[next] + "  •  кабинет " + SchoolData.ROOMS[day][next];
            remaining = "До начала: " + (SchoolData.minutes(SchoolData.TIMES[next], false) - now)
                + " мин.  •  Осталось уроков: " + (count - next);
            footer = "Сегодня " + count + " уроков  •  SCHOOL DEMO";
            for (int i = next + 1; i < count && i < next + 4; i++) {
                if (later.length() > 0) later.append("\n");
                later.append(SchoolData.SUBJECTS[day][i]).append("  •  каб. ")
                    .append(SchoolData.ROOMS[day][i]).append("  •  ").append(SchoolData.TIMES[i]);
            }
            if (later.length() == 0) later.append("Больше уроков нет");
        }

        for (int id : ids) {
            RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_school);
            v.setTextViewText(R.id.day, SchoolData.DAYS[displayDay]);
            v.setTextViewText(R.id.next, headline);
            v.setTextViewText(R.id.detail, detail);
            v.setTextViewText(R.id.remaining, remaining);
            v.setTextViewText(R.id.lessons, later.toString());
            v.setTextViewText(R.id.footer, footer);
            Intent open = new Intent(context, MainActivity.class);
            PendingIntent pi = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.widget_root, pi);
            manager.updateAppWidget(id, v);
        }
    }
}