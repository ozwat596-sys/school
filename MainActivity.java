package com.school.widget;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) { super.onCreate(b);
  LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,36,24,24); root.setBackgroundColor(Color.rgb(17,19,25));
  TextView title=new TextView(this); title.setText("SCHOOL"); title.setTextColor(Color.WHITE); title.setTextSize(28); title.setTypeface(null,Typeface.BOLD); root.addView(title);
  TextView sub=new TextView(this); sub.setText("РАСПИСАНИЕ ЗВОНКОВ"); sub.setTextColor(0xff9fa9bb); sub.setPadding(0,8,0,20); root.addView(sub);
  for(int i=0;i<7;i++){ TextView row=new TextView(this); row.setText((i+1)+" урок     "+SchoolData.TIMES[i]); row.setTextColor(Color.WHITE); row.setTextSize(16); row.setPadding(16,14,16,14); row.setBackgroundColor(0xff252a34); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=8; root.addView(row,lp); }
  TextView hint=new TextView(this); hint.setText("Чтобы добавить виджет: удерживай пустое место на главном экране → Виджеты → SCHOOL."); hint.setTextColor(0xffb6bfce); hint.setPadding(0,20,0,0); root.addView(hint);
  ScrollView sc=new ScrollView(this); sc.addView(root); setContentView(sc);
 }
}
