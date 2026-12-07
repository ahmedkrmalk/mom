
package com.wardiyati.plus
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
class AlarmReceiver:BroadcastReceiver(){
 override fun onReceive(c:Context,intent:Intent){
  val action=intent.getStringExtra("action")?:"adhan"
  // Salawat: SOUND ONLY — no notification, no banner, no vibration, no generic beep. The voice itself plays.
  if(action==AlarmScheduler.ACT_SALAWAT){ AlertForegroundService.start(c,action); return }
  val i=Intent(c,AlarmActivity::class.java).apply{ addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP); putExtra("action",action) }
  c.startActivity(i)
  AlertForegroundService.start(c,action)
  // reschedule for tomorrow
  AlarmScheduler.scheduleAll(c)
 }
}
class BootReceiver:BroadcastReceiver(){
 override fun onReceive(c:Context,intent:Intent){ if(intent.action=="android.intent.action.BOOT_COMPLETED"||intent.action=="android.intent.action.MY_PACKAGE_REPLACED"){ AlarmScheduler.scheduleAll(c) } }
}
