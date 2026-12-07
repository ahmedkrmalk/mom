
package com.wardiyati.plus
import android.app.*
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
class AlertForegroundService:Service(){
 companion object{
  fun start(c:Context,action:String){ val i=Intent(c,AlertForegroundService::class.java).apply{ putExtra("action",action) }; if(Build.VERSION.SDK_INT>=26) c.startForegroundService(i) else c.startService(i) }
 }
 private var player:MediaPlayer?=null
 override fun onBind(i:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  val action=intent?.getStringExtra("action")?:"adhan"
  val nm=getSystemService(NotificationManager::class.java)
  val notif=Notification.Builder(this,"wardiyati_service").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("الورديات بلس").setContentText(if(action=="salawat") "صلّ على النبي محمد ﷺ" else "تنبيه الصلاة").build()
  startForeground(101,notif)
  player?.release()
  val res=if(action=="salawat") R.raw.salawat else R.raw.adhan
  player=MediaPlayer.create(this,res)?.apply{ setOnCompletionListener{ stopSelf() }; start() }
  return START_NOT_STICKY
 }
 override fun onDestroy(){ player?.release(); player=null; super.onDestroy() }
}
