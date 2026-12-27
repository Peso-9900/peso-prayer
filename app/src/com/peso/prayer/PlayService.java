package com.peso.prayer;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
public class PlayService extends Service {
    private MediaPlayer player;
    private PowerManager.WakeLock wl;
    public static final String CH="prayer_alerts";
    public static void ensureChannel(android.content.Context ctx){
        if(Build.VERSION.SDK_INT>=26){
            NotificationManager nm=(NotificationManager)ctx.getSystemService(NOTIFICATION_SERVICE);
            NotificationChannel ch=new NotificationChannel(CH,"تنبيهات الصلاة",NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("الأذان وتذكيرات الصلاة والصلاة على النبي");
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        ensureChannel(this);
        String type=intent!=null?intent.getStringExtra("type"):null;
        String name=intent!=null?intent.getStringExtra("name"):"";
        if("stop".equals(type)){ stopSelf(); return START_NOT_STICKY; }
        SharedPreferences p=Scheduler.prefs(this);
        int res; String title, text;
        if("adhan".equals(type)||"test_adhan".equals(type)){
            int muezzin=p.getInt("muezzin",0);
            res=muezzin==1?R.raw.adhan_tobar:R.raw.adhan_qatami;
            title="حان وقت صلاة "+name+" 🕌";
            text="الله أكبر، الله أكبر — "+(muezzin==1?"بصوت الشيخ نصر الدين طوبار":"بصوت الشيخ ناصر القطامي");
        } else if("pre".equals(type)){
            int idx=intent!=null?intent.getIntExtra("idx",-1):-1;
            int[] preClips={R.raw.suzi_pre_fajr,R.raw.suzi_pre_generic,R.raw.suzi_pre_dhuhr,
                    R.raw.suzi_pre_asr,R.raw.suzi_pre_maghrib,R.raw.suzi_pre_isha};
            res=(idx>=0&&idx<6)?preClips[idx]:R.raw.suzi_pre_generic;
            title="فاضل خمس دقايق على صلاة "+name+" يا بيسو";
            text="قوم يا بطل اتوضى وصلي، ربنا يباركلك";
        } else if("test_voice".equals(type)){
            res=R.raw.suzi_salawat_1;
            title="صوت سوزي يا بيسو";
            text="صلّي على النبي، ربنا يشرح صدرك";
        } else {
            int[] clips={R.raw.suzi_salawat_1,R.raw.suzi_salawat_2,R.raw.suzi_salawat_3,
                    R.raw.suzi_dhikr_1,R.raw.suzi_dhikr_2,R.raw.suzi_dhikr_3};
            int rot=p.getInt("salawat_rot",0);
            res=clips[rot%clips.length];
            p.edit().putInt("salawat_rot",rot+1).apply();
            title="يا بيسو، صلّي على النبي ﷺ";
            text="اللهم صلِّ وسلِّم وبارك على سيدنا محمد";
        }
        Intent open=new Intent(this,MainActivity.class);
        PendingIntent openPi=PendingIntent.getActivity(this,0,open,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Intent stopI=new Intent(this,PlayService.class); stopI.putExtra("type","stop");
        PendingIntent stopPi=PendingIntent.getService(this,1,stopI,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b=Build.VERSION.SDK_INT>=26
            ?new Notification.Builder(this,CH):new Notification.Builder(this);
        Notification n=b.setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title).setContentText(text)
            .setContentIntent(openPi).setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause,"إيقاف الصوت",stopPi)
            .build();
        if(Build.VERSION.SDK_INT>=29)
            startForeground(7,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(7,n);
        PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);
        wl=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"prayer:play");
        wl.acquire(10*60*1000L);
        if(player!=null){try{player.stop();player.release();}catch(Exception e){}}
        player=MediaPlayer.create(this,res);
        if(player==null){stopSelf();return START_NOT_STICKY;}
        player.setAudioAttributes(new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
        player.setOnCompletionListener(mp->stopSelf());
        player.start();
        return START_NOT_STICKY;
    }
    @Override public void onDestroy(){
        if(player!=null){try{player.stop();player.release();}catch(Exception e){} player=null;}
        if(wl!=null&&wl.isHeld())wl.release();
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i){return null;}
}
