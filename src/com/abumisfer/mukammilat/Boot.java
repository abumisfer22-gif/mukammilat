package com.abumisfer.mukammilat;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class Boot extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent in) {
    if (Intent.ACTION_BOOT_COMPLETED.equals(in.getAction())) { Alarms.schedule(c); Widget.update(c); }
  }
}
