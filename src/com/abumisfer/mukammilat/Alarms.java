package com.abumisfer.mukammilat;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Calendar;
public class Alarms {
  static final String PREFS = "alarms";
  static void schedule(Context c) {
    SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    int asr = p.getInt("asr", 15 * 60 + 30), mag = p.getInt("mag", 22 * 60 + 15);
    String magName = p.getString("magName", "المغنيسيوم");
    set(c, 1, asr, "مكملات العصر", "حان وقت مكملات العصر مع الوجبة: د، ك2، Q10، الزنك، السيلينيوم");
    set(c, 2, mag, "قبل النوم", "حان وقت " + magName + " (كبسولة واحدة فقط)");
  }
  private static void set(Context c, int id, int minutes, String title, String text) {
    minutes = ((minutes % 1440) + 1440) % 1440;
    Calendar t = Calendar.getInstance();
    t.set(Calendar.HOUR_OF_DAY, minutes / 60);
    t.set(Calendar.MINUTE, minutes % 60);
    t.set(Calendar.SECOND, 0);
    t.set(Calendar.MILLISECOND, 0);
    if (t.getTimeInMillis() <= System.currentTimeMillis() + 30000) t.add(Calendar.DAY_OF_YEAR, 1);
    Intent i = new Intent(c, Reminder.class).putExtra("id", id).putExtra("title", title).putExtra("text", text);
    PendingIntent pi = PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
  }
}
