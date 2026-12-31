package kr.gym.note;
import android.app.*;import android.content.*;import android.media.*;import android.net.Uri;import android.os.Build;
public class Alarm extends BroadcastReceiver{
 static final int ID=1;static final long[] VIB={0,500,200,500,200,700};
 static PendingIntent fire(Context c){return PendingIntent.getBroadcast(c,1,new Intent(c,Alarm.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static PendingIntent open(Context c){return PendingIntent.getActivity(c,2,new Intent(c,Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static AlarmManager am(Context c){return(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);}
 static NotificationManager nm(Context c){return(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);}
 static void cancel(Context c){am(c).cancel(fire(c));nm(c).cancel(ID);}
 static void set(Context c,long at){cancel(c);
  try{am(c).setAlarmClock(new AlarmManager.AlarmClockInfo(at,open(c)),fire(c));}
  catch(SecurityException e){am(c).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,fire(c));}}
 // 알림 채널은 API 26 기능이라 리플렉션으로 부름 (빌드용 SDK가 23)
 static void channel(Context c,String id,String name,boolean sound)throws Exception{
  Class<?> K=Class.forName("android.app.NotificationChannel");
  Object ch=K.getConstructor(String.class,CharSequence.class,int.class).newInstance(id,name,4);
  K.getMethod("enableVibration",boolean.class).invoke(ch,true);
  K.getMethod("setVibrationPattern",long[].class).invoke(ch,(Object)VIB);
  K.getMethod("setLockscreenVisibility",int.class).invoke(ch,1);
  Uri u=sound?RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION):null;
  AudioAttributes a=sound?new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build():null;
  K.getMethod("setSound",Uri.class,AudioAttributes.class).invoke(ch,u,a);
  NotificationManager.class.getMethod("createNotificationChannel",K).invoke(nm(c),ch);}
 static void channels(Context c){try{channel(c,"rest_sound","휴식 끝 (소리+진동)",true);channel(c,"rest_vib","휴식 끝 (진동만)",false);}catch(Exception e){android.util.Log.e("gym","channel",e);}}
 @Override public void onReceive(Context c,Intent i){
  channels(c);boolean vib="vib".equals(Main.sp(c).getString("gym-alarm",""));
  try{Notification.Builder b=(Notification.Builder)Notification.Builder.class.getConstructor(Context.class,String.class).newInstance(c,vib?"rest_vib":"rest_sound");
   b.setSmallIcon(R.drawable.st).setColor(0xFFE0322B).setContentTitle("휴식 끝!").setContentText("다음 세트 시작하세요").setContentIntent(open(c)).setAutoCancel(true)
    .setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC);
   nm(c).notify(ID,b.build());
  }catch(Exception e){android.util.Log.e("gym","notify",e);}}
}
