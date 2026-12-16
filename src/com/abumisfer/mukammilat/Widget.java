package com.abumisfer.mukammilat;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONObject;
public class Widget extends AppWidgetProvider {
  @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { update(c); }
  static void update(Context c) {
    try {
      AppWidgetManager m = AppWidgetManager.getInstance(c);
      int[] ids = m.getAppWidgetIds(new ComponentName(c, Widget.class));
      if (ids == null || ids.length == 0) return;
      RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
      PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      v.setOnClickPendingIntent(R.id.w_root, open);
      int[] rows = {R.id.row_am, R.id.row_asr, R.id.row_mag};
      int[] lbls = {R.id.lbl_am, R.id.lbl_asr, R.id.lbl_mag};
      int[] btns = {R.id.btn_am, R.id.btn_asr, R.id.btn_mag};
      int total = 0, done = 0;
      for (int i = 0; i < 3; i++) {
        String p = Alarms.PERIODS[i];
        JSONObject o = Alarms.find(c, p);
        if (o == null) { v.setViewVisibility(rows[i], View.GONE); continue; }
        total++;
        v.setViewVisibility(rows[i], View.VISIBLE);
        String time = o.optString("time");
        v.setTextViewText(lbls[i], o.optString("label") + (time.length() > 0 ? "  ·  " + time : ""));
        boolean d = Alarms.isDone(c, p);
        if (d) {
          done++;
          v.setTextViewText(btns[i], "✓ تم");
          v.setInt(btns[i], "setBackgroundResource", R.drawable.wdone);
          v.setOnClickPendingIntent(btns[i], open);
        } else {
          v.setTextViewText(btns[i], "أخذتها");
          v.setInt(btns[i], "setBackgroundResource", R.drawable.wbtn);
          v.setOnClickPendingIntent(btns[i], PendingIntent.getBroadcast(c, 200 + i, Reminder.doneIntent(c, p), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
      }
      v.setTextViewText(R.id.w_count, total == 0 ? "" : (done == total ? "أنهيت اليوم ✓" : done + "/" + total));
      m.updateAppWidget(ids, v);
    } catch (Exception e) {}
  }
}
