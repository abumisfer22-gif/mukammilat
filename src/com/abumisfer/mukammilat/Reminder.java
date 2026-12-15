package com.abumisfer.mukammilat;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
public class Reminder extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent in) {
    NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    Notification.Builder b;
    if (Build.VERSION.SDK_INT >= 26) {
      nm.createNotificationChannel(new NotificationChannel("doses", "مواعيد المكملات", NotificationManager.IMPORTANCE_HIGH));
      b = new Notification.Builder(c, "doses");
    } else {
      b = new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_ALL);
    }
    PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    String text = in.getStringExtra("text");
    b.setSmallIcon(R.drawable.ni).setColor(0xff1c3461)
      .setContentTitle(in.getStringExtra("title")).setContentText(text)
      .setStyle(new Notification.BigTextStyle().bigText(text))
      .setContentIntent(open).setAutoCancel(true);
    try { nm.notify(in.getIntExtra("id", 1), b.build()); } catch (Exception e) {}
    Alarms.schedule(c);
  }
}
