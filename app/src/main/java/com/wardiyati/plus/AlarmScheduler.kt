
package com.wardiyati.plus
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.*
object AlarmScheduler{
 const val ACT_ADHAN="adhan"; const val ACT_SALAWAT="salawat"; const val ACT_PRE="pre_prayer"
 fun scheduleAll(c:Context){
  val prefs=Prefs.of(c); val cal=Calendar.getInstance()
  val (lat,lng,tz)=PrayerTimes.cityCoords(Prefs.get(c,"city","القاهرة"))
  val t=PrayerTimes.forDate(cal,lat,lng,tz)
  if(Prefs.getBool(c,"alAdhan",true)){ listOf(t.fajr,t.dhuhr,t.asr,t.maghrib,t.isha).forEachIndexed{ i,time-> scheduleAt(c,100+i,time,ACT_ADHAN) } }
  if(Prefs.getBool(c,"alPrePrayer",false)){ listOf(t.fajr,t.dhuhr,t.asr,t.maghrib,t.isha).forEachIndexed{ i,time-> scheduleAt(c,200+i,shift(time,-15),ACT_PRE) } }
  if(Prefs.getBool(c,"alSalawat",true)){
   val period=Prefs.getInt(c,"salawatPeriod",60); val rate=Prefs.getInt(c,"salawatRate",1)
   var idx=0
   for(min in 0 until 24*60 step period){ for(r in 0 until rate){ scheduleAt(c,300+idx++, String.format(Locale.US,"%02d:%02d",min/60,min%60), ACT_SALAWAT) } }
  }
 }
 fun shift(time:String, mins:Int):String{ val p=time.split(":"); var m=p[0].toInt()*60+p[1].toInt()+mins; if(m<0)m+=1440; return String.format(Locale.US,"%02d:%02d",m/60,m%60) }
 fun scheduleAt(c:Context, id:Int, time:String, action:String){
  val p=time.split(":"); val cal=Calendar.getInstance().apply{ set(Calendar.HOUR_OF_DAY,p[0].toInt()); set(Calendar.MINUTE,p[1].toInt()); set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0); if(before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR,1) }
  val intent=Intent(c,AlarmReceiver::class.java).apply{ putExtra("action",action); putExtra("id",id) }
  val pi=PendingIntent.getBroadcast(c,id,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
  try{ if(Build.VERSION.SDK_INT>=31 && am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.timeInMillis,pi) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.timeInMillis,pi) }catch(e:Exception){ am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.timeInMillis,pi) }
 }
}
