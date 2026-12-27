package com.peso.prayer;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx,Intent intent){
        String type=intent.getStringExtra("type");
        String name=intent.getStringExtra("name");
        if("reschedule".equals(type)){ Scheduler.scheduleAll(ctx); return; }
        Intent svc=new Intent(ctx,PlayService.class);
        svc.putExtra("type",type); svc.putExtra("name",name); svc.putExtra("idx",intent.getIntExtra("idx",-1));
        if(Build.VERSION.SDK_INT>=26) ctx.startForegroundService(svc);
        else ctx.startService(svc);
        Scheduler.scheduleAll(ctx);
    }
}
