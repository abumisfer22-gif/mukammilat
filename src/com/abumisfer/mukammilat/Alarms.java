package com.abumisfer.mukammilat;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
public class Alarms {
  static final String PREFS = "alarms";
  static final String[] PERIODS = {"am", "asr", "mag"};
  static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
  static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }
  static boolean isDone(Context c, String period) { return prefs(c).getBoolean("done_" + period + "_" + today(), false); }
  static void setDone(Context c, String period, String date, boolean v) { prefs(c).edit().putBoolean("done_" + period + "_" + date, v).apply(); }
  static int base(String p) { return "am".equals(p) ? 5 : "mag".equals(p) ? 2 : 1; }
  static int remCode(String p) { return "am".equals(p) ? 6 : "mag".equals(p) ? 4 : 3; }
  static JSONArray plan(Context c) {
    try {
      String s = prefs(c).getString("plan", null);
      if (s != null) return new JSONArray(s);
      SharedPreferences p = prefs(c);
      int asr = p.getInt("asr", 15 * 60 + 30), mag = p.getInt("mag", 22 * 60 + 15);
      JSONArray a = new JSONArray();
      a.put(new JSONObject().put("p", "asr").put("m", asr).put("rm", (asr + 60) % 1440).put("title", "مكملات العصر")
        .put("text", "حان وقت مكملات العصر مع الوجبة").put("rtitle", "تذكير: مكملات العصر").put("rtext", "لم تؤشّر على مكملات العصر بعد").put("label", "العصر").put("time", ""));
      a.put(new JSONObject().put("p", "mag").put("m", mag).put("rm", (mag + 30) % 1440).put("title", "قبل النوم")
        .put("text", "حان وقت المغنيسيوم قبل النوم").put("rtitle", "تذكير: قبل النوم").put("rtext", "لم تأخذ مكملات قبل النوم بعد").put("label", "قبل النوم").put("time", ""));
      return a;
    } catch (Exception e) { return new JSONArray(); }
  }
  static JSONObject find(Context c, String p) {
    JSONArray a = plan(c);
    for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); if (o != null && p.equals(o.optString("p"))) return o; }
    return null;
  }
  static void schedule(Context c) {
    for (String p : PERIODS) {
      JSONObject o = find(c, p);
      if (o == null) { cancel(c, base(p)); cancel(c, remCode(p)); continue; }
      set(c, base(p), p, o.optInt("m"), o.optString("title"), o.optString("text"));
      set(c, remCode(p), p, o.optInt("rm"), o.optString("rtitle"), o.optString("rtext"));
    }
  }
  private static PendingIntent pi(Context c, int code, Intent i) {
    return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }
  private static void cancel(Context c, int code) {
    ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(pi(c, code, new Intent(c, Reminder.class)));
  }
  private static void set(Context c, int code, String period, int minutes, String title, String text) {
    minutes = ((minutes % 1440) + 1440) % 1440;
    Calendar t = Calendar.getInstance();
    t.set(Calendar.HOUR_OF_DAY, minutes / 60);
    t.set(Calendar.MINUTE, minutes % 60);
    t.set(Calendar.SECOND, 0);
    t.set(Calendar.MILLISECOND, 0);
    if (t.getTimeInMillis() <= System.currentTimeMillis() + 30000) t.add(Calendar.DAY_OF_YEAR, 1);
    Intent i = new Intent(c, Reminder.class).putExtra("period", period).putExtra("title", title).putExtra("text", text);
    ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi(c, code, i));
  }
}
