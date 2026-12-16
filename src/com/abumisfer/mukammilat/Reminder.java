package com.abumisfer.mukammilat;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
public class Reminder extends BroadcastReceiver {
  static final String DONE = "com.abumisfer.mukammilat.DONE";
  static Intent doneIntent(Context c, String period) { return new Intent(c, Reminder.class).setAction(DONE).putExtra("period", period); }
  @Override public void onReceive(Context c, Intent in) {
    NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    String period = in.getStringExtra("period");
    if (period == null) period = "asr";
    if (DONE.equals(in.getAction())) {
      Alarms.setDone(c, period, Alarms.today(), true);
      nm.cancel(Alarms.base(period));
      Widget.update(c);
      return;
    }
    if (!Alarms.isDone(c, period) && Alarms.find(c, period) != null) {
      Notification.Builder b;
      if (Build.VERSION.SDK_INT >= 26) {
        nm.createNotificationChannel(new NotificationChannel("doses", "مواعيد المكملات", NotificationManager.IMPORTANCE_HIGH));
        b = new Notification.Builder(c, "doses");
      } else {
        b = new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_ALL);
      }
      int nid = Alarms.base(period);
      PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      PendingIntent done = PendingIntent.getBroadcast(c, 100 + nid, doneIntent(c, period), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      String text = in.getStringExtra("text");
      b.setSmallIcon(R.drawable.ni).setColor(0xff1c3461)
        .setContentTitle(in.getStringExtra("title")).setContentText(text)
        .setStyle(new Notification.BigTextStyle().bigText(text))
        .setContentIntent(open).setAutoCancel(true)
        .addAction(new Notification.Action.Builder(Icon.createWithResource(c, R.drawable.ni), "أخذتها ✓", done).build());
      try { nm.notify(nid, b.build()); } catch (Exception e) {}
    }
    Alarms.schedule(c);
    Widget.update(c);
  }
}
