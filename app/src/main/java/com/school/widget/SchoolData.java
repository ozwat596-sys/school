package com.school.widget;

import java.util.Locale;

public final class SchoolData {
    public static final String[] DAYS = {"ВОСКРЕСЕНЬЕ","ПОНЕДЕЛЬНИК","ВТОРНИК","СРЕДА","ЧЕТВЕРГ","ПЯТНИЦА","СУББОТА"};
    public static final String[] TIMES = {"11:50–12:30","12:50–13:30","13:50–14:30","14:40–15:20","15:30–16:10","16:20–17:00","17:10–17:50"};
    public static final String[][] SUBJECTS = {
        {},
        {"Разговоры о важном","История","Государственный язык","Русский язык","Литература","Математика"},
        {"Труд","Труд","Русский язык","Математика","Литература","Музыка"},
        {"Биология","Мой город","Математика","География","Русский язык"},
        {"Россич","Мои горизонты","Физкультура","Математика","Русский язык"},
        {"Математика","История","Литература","Физкультура","Русский язык"},
        {}
    };
    public static String room(int day, String subject) {
        if (subject.contains("Математика")) return "324";
        if (subject.contains("История")) return day == 5 ? "303" : "308";
        if (day == 1 && subject.equals("Разговоры о важном")) return "324";
        if (day == 2 && subject.equals("Труд")) return "324";
        if (day == 3 && subject.equals("Мой город")) return "313";
        return "—";
    }
    public static String scheduleFor(int day) {
        StringBuilder b = new StringBuilder();
        String[] subjects = SUBJECTS[day];
        for (int i=0;i<subjects.length;i++) {
            b.append(TIMES[i]).append("   ").append(subjects[i]).append("   ·   каб. ").append(room(day,subjects[i]));
            if (i < subjects.length-1) b.append("\n");
        }
        return b.length()==0 ? "Выходной" : b.toString();
    }
    private SchoolData() {}
}
