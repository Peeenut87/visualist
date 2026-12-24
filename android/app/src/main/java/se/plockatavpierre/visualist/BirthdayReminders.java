package se.plockatavpierre.visualist;
import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;
import java.time.*;
import java.util.*;

final class BirthdayReminders {
 private static final String PREF="birthday_reminders_v1", CHANNEL="birthday_due", ACTION="se.plockatavpierre.visualist.BIRTHDAY_DUE";
 static final int NOTICE=51, REQUEST_PERMISSION=52;
 private static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences(PREF,Context.MODE_PRIVATE);}
 static boolean permission(Context c){NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);return n!=null&&n.areNotificationsEnabled()&&(Build.VERSION.SDK_INT<33||c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED);}
 static boolean save(Context c,String raw){
  if(raw==null||raw.length()>18000)return false;
  try{
   JSONObject data=new JSONObject(raw);boolean enabled=data.optBoolean("enabled",false);JSONArray input=data.optJSONArray("dates"),dates=new JSONArray();if(input==null||input.length()>100)return false;
   Set<String> seen=new HashSet<>();
   for(int i=0;i<input.length();i++){
    JSONObject v=input.getJSONObject(i);String id=v.getString("id");int month=v.getInt("month"),day=v.getInt("day"),lead=v.getInt("lead");
    if(!id.matches("[A-Za-z0-9_-]{1,50}")||!seen.add(id)||month<1||month>12||day<1||day>YearMonth.of(2024,month).lengthOfMonth()||lead<0||lead>90)return false;
    JSONObject item=new JSONObject();item.put("id",id);item.put("month",month);item.put("day",day);item.put("lead",lead);dates.put(item);
   }
   if(!prefs(c).edit().putBoolean("enabled",enabled).putString("dates",dates.toString()).commit())return false;
   if(!enabled){cancel(c);NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(n!=null)n.cancel(NOTICE);}else{check(c);schedule(c);}return true;
  }catch(Exception e){return false;}
 }
 private static PendingIntent alarm(Context c){return PendingIntent.getBroadcast(c,NOTICE,new Intent(c,BirthdayReceiver.class).setAction(ACTION),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 private static void cancel(Context c){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a!=null)a.cancel(alarm(c));}
 static void schedule(Context c){
  if(!prefs(c).getBoolean("enabled",false)){cancel(c);return;}
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(am==null)return;
  ZonedDateTime now=ZonedDateTime.now(),next=now.toLocalDate().atTime(9,0).atZone(now.getZone());if(!next.isAfter(now))next=next.plusDays(1);
  // Inexact, permission-free. Android power management may delay the delivery.
  try{am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),alarm(c));}catch(Exception ignored){}
 }
 static void check(Context c){
  if(!prefs(c).getBoolean("enabled",false)||!permission(c))return;
  try{
   JSONArray a=new JSONArray(prefs(c).getString("dates","[]"));LocalDate day=LocalDate.now();Set<String> notified=new HashSet<>(prefs(c).getStringSet("notified",Collections.emptySet()));Set<String> valid=new HashSet<>();List<String> newly=new ArrayList<>();
   for(int i=0;i<a.length();i++){JSONObject v=a.getJSONObject(i);String key=v.getString("id")+"/"+BirthdayPolicy.next(day,v.getInt("month"),v.getInt("day"));valid.add(key);if(!notified.contains(key)&&BirthdayPolicy.due(day,v.getInt("month"),v.getInt("day"),v.getInt("lead")))newly.add(key);}
   notified.retainAll(valid);if(newly.isEmpty()){prefs(c).edit().putStringSet("notified",notified).apply();return;}
   NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(n==null)return;
   NotificationChannel ch=new NotificationChannel(CHANNEL,"Födelsedagar",NotificationManager.IMPORTANCE_DEFAULT);ch.setDescription("Lokala påminnelser om att planera presenter");n.createNotificationChannel(ch);
   if(n.getNotificationChannel(CHANNEL).getImportance()==NotificationManager.IMPORTANCE_NONE)return;
   Intent open=new Intent(c,MainActivity.class).putExtra("open_birthdays",true).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);
   PendingIntent tap=PendingIntent.getActivity(c,NOTICE,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
   Notification note=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("VisuAList · Födelsedagar").setContentText("Dags att planera presentförslag.").setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(tap).setAutoCancel(true).build();
   n.notify(NOTICE,note);notified.addAll(newly);prefs(c).edit().putStringSet("notified",notified).apply();
  }catch(Exception ignored){}
 }
}
