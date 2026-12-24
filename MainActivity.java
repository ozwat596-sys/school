package com.school.widget;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import java.util.Calendar;

public class MainActivity extends Activity {
    private int nextSchoolDay(int day) {
        int d = day;
        do { d = (d + 1) % 7; } while (d == 0 || d == 6);
        return d;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        Calendar c = Calendar.getInstance();
        int day = c.get(Calendar.DAY_OF_WEEK) - 1;
        int now = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
        int count = SchoolData.SUBJECTS[day].length;
        boolean ended = count == 0;
        if (!ended) {
            int lastEnd = SchoolData.minutes(SchoolData.TIMES[count - 1], true);
            ended = now >= lastEnd;
        }
        int showDay = ended ? nextSchoolDay(day) : day;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 28, 20, 24);
        root.setBackgroundColor(Color.rgb(17, 21, 31));

        TextView title = new TextView(this);
        title.setText("SCHOOL");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText(ended ? "РАСПИСАНИЕ НА ЗАВТРА" : "ТВОЁ РАСПИСАНИЕ");
        sub.setTextColor(0xffb8c8de);
        sub.setTextSize(12);
        sub.setPadding(0, 5, 0, 16);
        root.addView(sub);

        TextView dayTitle = new TextView(this);
        dayTitle.setText(SchoolData.DAYS[showDay] + "  •  " + SchoolData.SUBJECTS[showDay].length + " уроков");
        dayTitle.setTextColor(Color.WHITE);
        dayTitle.setTextSize(18);
        dayTitle.setTypeface(null, Typeface.BOLD);
        dayTitle.setPadding(0, 0, 0, 12);
        root.addView(dayTitle);

        for (int i = 0; i < SchoolData.SUBJECTS[showDay].length; i++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(15, 12, 15, 12);
            card.setBackgroundColor(0xff29364a);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = 9;
            root.addView(card, lp);

            TextView subject = new TextView(this);
            subject.setText((i + 1) + ".  " + SchoolData.SUBJECTS[showDay][i]);
            subject.setTextColor(Color.WHITE);
            subject.setTextSize(16);
            subject.setTypeface(null, Typeface.BOLD);
            card.addView(subject);

            TextView info = new TextView(this);
            info.setText("Кабинет " + SchoolData.ROOMS[showDay][i] + "     •     " + SchoolData.TIMES[i]);
            info.setTextColor(0xffc2d0e2);
            info.setTextSize(12);
            info.setPadding(0, 5, 0, 0);
            card.addView(info);
        }

        TextView hint = new TextView(this);
        hint.setText("Нажми на виджет на главном экране, чтобы открыть полное расписание.");
        hint.setTextColor(0xffaebbd0);
        hint.setTextSize(12);
        hint.setPadding(0, 12, 0, 0);
        root.addView(hint);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }
}