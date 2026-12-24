package se.plockatavpierre.visualist;
import android.content.*;
public final class BirthdayReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context context,Intent intent){BirthdayReminders.check(context);BirthdayReminders.schedule(context);}
}
