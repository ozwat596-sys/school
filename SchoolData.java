package com.school.widget;

import java.util.Locale;

public final class SchoolData {
    public static final String[] DAYS = {"ВОСКРЕСЕНЬЕ","ПОНЕДЕЛЬНИК","ВТОРНИК","СРЕДА","ЧЕТВЕРГ","ПЯТНИЦА","СУББОТА"};
    public static final String[] TIMES = {"11:50–12:30","12:50–13:30","13:50–14:30","14:40–15:20","15:30–16:10","16:20–17:00","17:10–17:50"};
    public static final String[][] SUBJECTS = {
        {},
        {"Математика","Разговоры о важном","История","Государственный язык ЧР","Русский язык","Литература"},
        {"Труд","Труд","Английский язык","Русский язык","Математика","Литература","Музыка"},
        {"Биология","Мой город","Математика","География","Английский язык","Русский язык"},
        {"Физкультура","Родная литература","Математика","Английский язык","Русский язык","Россия — мои горизонты"},
        {"Математика","ИЗО","История","Литература","Физкультура","Русский язык"},
        {}
    };
    public static final String[][] ROOMS = {
        {},
        {"324","303","308","205","312","312"},
        {"121 / 306","121 / 306","206 / 326","312","324","312","309"},
        {"303","313","324","303","206 / 326","312"},
        {"—","313","324","206 / 326","312","303"},
        {"324","234","303","312","—","312"},
        {}
    };

    public static int minutes(String time, boolean end) {
        String part = time.substring(end ? 6 : 0, end ? 11 : 5);
        String[] p = part.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }
    public static String scheduleFor(int day) {
        StringBuilder b = new StringBuilder();
        for (int i=0;i<SUBJECTS[day].length;i++) {
            b.append(String.format(Locale.getDefault(), "%d. %s  •  каб. %s  •  %s",
                i+1, SUBJECTS[day][i], ROOMS[day][i], TIMES[i]));
            if (i < SUBJECTS[day].length-1) b.append("\n");
        }
        return b.length()==0 ? "Выходной 🎉" : b.toString();
    }
    private SchoolData() {}
}