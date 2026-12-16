package com.abumisfer.mukammilat;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
public class Reminder extends BroadcastReceiver {
  static final String DONE = "com.abumisfer.mukammilat.DONE";
  static final long[] VIBE = {0, 400, 200, 400, 200, 400};
  static Intent doneIntent(Context c, String period) { return new Intent(c, Reminder.class).setAction(DONE).putExtra("period", period); }
  static Uri sound(Context c) { return Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.chime); }
  static boolean loud(Context c) { return Alarms.prefs(c).getBoolean("loud", false); }
  @SuppressWarnings("deprecation")
  static Notification.Builder builder(Context c, NotificationManager nm) {
    boolean loud = loud(c);
    if (Build.VERSION.SDK_INT >= 26) {
      String id = loud ? "doses_loud" : "doses_chime";
      if (nm.getNotificationChannel(id) == null) {
        NotificationChannel ch = new NotificationChannel(id, loud ? "تنبيه قوي (يرن حتى في الصامت)" : "مواعيد المكملات", NotificationManager.IMPORTANCE_HIGH);
        ch.setSound(sound(c), new AudioAttributes.Builder()
          .setUsage(loud ? AudioAttributes.USAGE_ALARM : AudioAttributes.USAGE_NOTIFICATION)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
        ch.enableVibration(true);
        ch.setVibrationPattern(VIBE);
        ch.enableLights(true);
        ch.setLightColor(0xfff5a524);
        nm.createNotificationChannel(ch);
      }
      try { if (nm.getNotificationChannel("doses") != null) nm.deleteNotificationChannel("doses"); } catch (Exception e) {}
      return new Notification.Builder(c, id);
    }
    Notification.Builder b = new Notification.Builder(c).setPriority(Notification.PRIORITY_MAX).setVibrate(VIBE).setLights(0xfff5a524, 800, 800);
    if (loud) b.setSound(sound(c), AudioManager.STREAM_ALARM); else b.setSound(sound(c));
    return b;
  }
  static void show(Context c, String period, String title, String text) {
    NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    Notification.Builder b = builder(c, nm);
    int nid = Alarms.base(period);
    PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    PendingIntent done = PendingIntent.getBroadcast(c, 100 + nid, doneIntent(c, period), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    b.setSmallIcon(R.drawable.ni).setColor(0xff1c3461)
      .setContentTitle(title).setContentText(text)
      .setStyle(new Notification.BigTextStyle().bigText(text))
      .setCategory(Notification.CATEGORY_REMINDER)
      .setContentIntent(open).setAutoCancel(true)
      .addAction(new Notification.Action.Builder(Icon.createWithResource(c, R.drawable.ni), "أخذتها ✓", done).build());
    try { nm.notify(nid, b.build()); } catch (Exception e) {}
  }
  @Override public void onReceive(Context c, Intent in) {
    String period = in.getStringExtra("period");
    if (period == null) period = "asr";
    if (DONE.equals(in.getAction())) {
      Alarms.setDone(c, period, Alarms.today(), true);
      ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(Alarms.base(period));
      Widget.update(c);
      return;
    }
    if (!Alarms.isDone(c, period) && Alarms.find(c, period) != null) show(c, period, in.getStringExtra("title"), in.getStringExtra("text"));
    Alarms.schedule(c);
    Widget.update(c);
  }
}
