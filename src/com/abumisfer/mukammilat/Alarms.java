package com.abumisfer.mukammilat;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
public class Alarms {
  static final String PREFS = "alarms";
  static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
  static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }
  static boolean isDone(Context c, String period) { return prefs(c).getBoolean("done_" + period + "_" + today(), false); }
  static void setDone(Context c, String period, String date, boolean v) { prefs(c).edit().putBoolean("done_" + period + "_" + date, v).apply(); }
  static void schedule(Context c) {
    SharedPreferences p = prefs(c);
    int asr = p.getInt("asr", 15 * 60 + 30), mag = p.getInt("mag", 22 * 60 + 15);
    String magName = p.getString("magName", "المغنيسيوم");
    set(c, 1, "asr", asr, "مكملات العصر", "حان وقت مكملات العصر مع الوجبة: د، ك2، Q10، الزنك، السيلينيوم");
    set(c, 3, "asr", asr + 60, "تذكير: مكملات العصر", "لم تؤشّر على مكملات العصر بعد. خذها مع وجبتك.");
    set(c, 2, "mag", mag, "قبل النوم", "حان وقت " + magName + " (كبسولة واحدة فقط)");
    set(c, 4, "mag", mag + 30, "تذكير: المغنيسيوم", "لم تأخذ " + magName + " بعد. كبسولة واحدة قبل النوم.");
  }
  private static void set(Context c, int id, String period, int minutes, String title, String text) {
    minutes = ((minutes % 1440) + 1440) % 1440;
    Calendar t = Calendar.getInstance();
    t.set(Calendar.HOUR_OF_DAY, minutes / 60);
    t.set(Calendar.MINUTE, minutes % 60);
    t.set(Calendar.SECOND, 0);
    t.set(Calendar.MILLISECOND, 0);
    if (t.getTimeInMillis() <= System.currentTimeMillis() + 30000) t.add(Calendar.DAY_OF_YEAR, 1);
    Intent i = new Intent(c, Reminder.class).putExtra("id", id).putExtra("period", period).putExtra("title", title).putExtra("text", text);
    PendingIntent pi = PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
  }
}
