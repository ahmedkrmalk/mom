
package com.wardiyati.plus
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
class WardiyatiApp: Application(){
 override fun onCreate(){ super.onCreate()
  if(Build.VERSION.SDK_INT>=26){ val nm=getSystemService(NotificationManager::class.java)
   nm.createNotificationChannel(NotificationChannel("wardiyati_alerts","تنبيهات الورديات",NotificationManager.IMPORTANCE_HIGH))
   nm.createNotificationChannel(NotificationChannel("wardiyati_service","خدمة الورديات",NotificationManager.IMPORTANCE_LOW)) }
 }
}
