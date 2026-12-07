
package com.wardiyati.plus
import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * FIX for "permissions never open":
 * Old version asked for everything at once / via WebView bridge, and asked for
 * Exact Alarm + Battery Optimisation as if they were runtime permissions — Android
 * NEVER shows a dialog for those, they MUST be opened via Settings intents.
 * This activity asks ONE permission at a time, in order, each with its own launcher
 * and its own Settings intent where needed. No step is skipped silently.
 */
class PermissionActivity:ComponentActivity(){
 private var step by mutableStateOf(0)
 private var statusText by mutableStateOf("جاهز للبدء — هنطلب الأذونات واحد واحد")
 private val notifLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()){ granted ->
   statusText = if(granted) "تم: إذن الإشعارات" else "تم تخطي إذن الإشعارات (التنبيهات الصوتية ستعمل)"
   step = 1; checkExactAlarm()
 }
 private val exactAlarmLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
   // User returns from Settings — re-check for real, don't assume
   checkExactAlarmResult()
 }
 private val batteryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
   checkBatteryResult()
 }
 private fun hasNotif() = if(Build.VERSION.SDK_INT>=33) ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED else true
 private fun canExact():Boolean { val am=getSystemService(Context.ALARM_SERVICE) as AlarmManager; return if(Build.VERSION.SDK_INT>=31) am.canScheduleExactAlarms() else true }
 private fun ignoringBattery():Boolean { val pm=getSystemService(Context.POWER_SERVICE) as PowerManager; return pm.isIgnoringBatteryOptimizations(packageName) }

 fun startFlow(){
  step=0; statusText="الخطوة 1 من 3: إذن الإشعارات"
  if(hasNotif()){ step=1; checkExactAlarm() } else { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
 }
 fun checkExactAlarm(){
  step=1; statusText="الخطوة 2 من 3: إذن المنبّه الدقيق (عشان يرن في وضع الخمول)"
  if(canExact()){ step=2; checkBattery() }
  else{
   // MUST open Settings — there is NO runtime dialog for this permission
   val i=Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{ data=Uri.parse("package:$packageName") }
   try{ exactAlarmLauncher.launch(i) }catch(e:Exception){ exactAlarmLauncher.launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply{ data=Uri.parse("package:$packageName") }) }
  }
 }
 fun checkExactAlarmResult(){
  if(canExact()){ statusText="تم: إذن المنبّه الدقيق"; step=2; checkBattery() }
  else{ statusText="لسه إذن المنبّه الدقيق ما اتوافقش عليه — اضغط (حاول تاني) وفعّله من الإعدادات"; step=1 }
 }
 fun checkBattery(){
  step=2; statusText="الخطوة 3 من 3: تجاوز تحسين البطارية (عشان يرن والجهاز نايم)"
  if(ignoringBattery()){ goMain() }
  else{
   val i=Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply{ data=Uri.parse("package:$packageName") }
   try{ batteryLauncher.launch(i) }catch(e:Exception){ batteryLauncher.launch(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
  }
 }
 fun checkBatteryResult(){
  if(ignoringBattery()) goMain() else { statusText="لسه تحسين البطارية شغال — اضغط (حاول تاني) واختر (عدم التحسين)"; step=2 }
 }
 fun goMain(){
  statusText="تم كل الأذونات — داخل على التطبيق"
  AlarmScheduler.scheduleAll(this)
  startActivity(Intent(this, MainActivity::class.java)); finish()
 }
 override fun onCreate(saved:Bundle?){ super.onCreate(saved)
  setContent{ MaterialTheme{ Surface(Modifier.fillMaxSize()){ Column(Modifier.padding(24.dp), verticalArrangement=Arrangement.spacedBy(16.dp)){
   Text("الورديات بلس", style=MaterialTheme.typography.headlineLarge)
   Text("قبل ما ندخل، التطبيق محتاج 3 أذونات — هنطلبهم واحد واحد، وكل واحد هيفتح لك شاشته بنفسه:")
   Text("1) الإشعارات  •  2) المنبّه الدقيق (يرن في الخمول)  •  3) تجاوز تحسين البطارية")
   Text(statusText)
   LinearProgressIndicator(progress={ step/3f }, modifier=Modifier.fillMaxWidth())
   Button(onClick={ when(step){ 0->startFlow(); 1->checkExactAlarm(); 2->checkBattery(); else->goMain() } }){ Text(if(step==0) "ابدأ طلب الأذونات" else "حاول تاني / كمّل") }
   OutlinedButton(onClick={ goMain() }){ Text("تخطي والدخول") }
   Text("ملحوظة: إذن المنبّه الدقيق وتجاوز البطارية مالهمش نافذة منبثقة — لازم يفتحوا صفحة الإعدادات، وده اللي بيحصل دلوقتي.", style=MaterialTheme.typography.bodySmall)
  } } } }
 }
}
