package com.school.widget;

import java.util.*;

public final class SchoolData {
    public static final String[] DAYS = {"ВОСКРЕСЕНЬЕ","ПОНЕДЕЛЬНИК","ВТОРНИК","СРЕДА","ЧЕТВЕРГ","ПЯТНИЦА","СУББОТА"};
    public static final String[] TIMES = {"11:50–12:30","12:50–13:30","13:50–14:30","14:40–15:20","15:30–16:10","16:20–17:00","17:10–17:50"};
    public static final String[][] SUBJECTS = {
        {},
        {"Разговоры о важном","История","Государственный язык","Русский язык","Литература","Математика"},
        {"Труд","Труд","Английский язык","Русский язык","Математика","Литература","Музыка"},
        {"Биология","Мой город","Математика","География","Английский язык","Русский язык"},
        {"Физкультура","Родная литература","Математика","История","Английский язык","Русский язык"},
        {"Математика","ИЗО","История","Литература","Физкультура","Русский язык"},
        {}
    };
    public static String scheduleFor(int day) {
        StringBuilder b = new StringBuilder();
        String[] s = SUBJECTS[day];
        for (int i=0;i<s.length;i++) b.append(String.format(Locale.getDefault(), "%s  %s", TIMES[i], s[i])).append(i==s.length-1?"":"\n");
        return b.length()==0 ? "Выходной 🎉" : b.toString();
    }
    private SchoolData() {}
}
