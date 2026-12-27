package com.peso.prayer;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;
public class Scheduler {
    public static final String PREFS="prefs";
    public static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREFS,Context.MODE_PRIVATE);}
    public static void scheduleAll(Context ctx){
        AlarmManager am=(AlarmManager)ctx.getSystemService(Context.ALARM_SERVICE);
        SharedPreferences p=prefs(ctx);
        boolean adhanOn=p.getBoolean("adhan",true);
        boolean preOn=p.getBoolean("pre",true);
        boolean salawatOn=p.getBoolean("salawat",true);
        int salawatMin=p.getInt("salawat_min",30);
        long now=System.currentTimeMillis();
        // next 2 days of prayers
        for(int dayOff=0;dayOff<2;dayOff++){
            Calendar day=Calendar.getInstance(); day.add(Calendar.DAY_OF_YEAR,dayOff);
            Calendar[] times=PrayerCalc.timesFor(day);
            for(int i=0;i<6;i++){
                if(i==1) continue; // sunrise: no adhan
                long at=times[i].getTimeInMillis();
                if(adhanOn && at>now) set(ctx,am,at,1000+dayOff*10+i,"adhan",PrayerCalc.NAMES[i],i);
                long pre=at-5*60*1000;
                if(preOn && pre>now) set(ctx,am,pre,2000+dayOff*10+i,"pre",PrayerCalc.NAMES[i],i);
            }
        }
        // salawat reminder chain
        if(salawatOn){
            long next=now+salawatMin*60*1000L;
            set(ctx,am,next,3000,"salawat","",-1);
        } else {
            cancel(ctx,am,3000);
        }
        // daily reschedule at 00:05
        Calendar mid=Calendar.getInstance();
        mid.add(Calendar.DAY_OF_YEAR,1);
        mid.set(Calendar.HOUR_OF_DAY,0);mid.set(Calendar.MINUTE,5);
        mid.set(Calendar.SECOND,0);mid.set(Calendar.MILLISECOND,0);
        set(ctx,am,mid.getTimeInMillis(),4000,"reschedule","",-1);
    }
    static void set(Context ctx,AlarmManager am,long at,int code,String type,String name,int idx){
        Intent i=new Intent(ctx,AlarmReceiver.class);
        i.putExtra("type",type); i.putExtra("name",name); i.putExtra("idx",idx);
        PendingIntent pi=PendingIntent.getBroadcast(ctx,code,i,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        try{
            if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()){
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
            }
        }catch(SecurityException e){
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
        }
    }
    static void cancel(Context ctx,AlarmManager am,int code){
        Intent i=new Intent(ctx,AlarmReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(ctx,code,i,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }
}
