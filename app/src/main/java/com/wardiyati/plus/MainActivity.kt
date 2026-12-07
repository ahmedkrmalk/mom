
package com.wardiyati.plus
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

class MainActivity:ComponentActivity(){
 override fun onCreate(saved:Bundle?){ super.onCreate(saved)
  setContent{ WardiyatiScreen(
   onOpenPermissions={ startActivity(Intent(this, PermissionActivity::class.java)) },
   onPlaySalawat={ MediaPlayer.create(this, R.raw.salawat)?.start() },
   onPlayAdhan={ MediaPlayer.create(this, R.raw.adhan)?.start() },
   onReschedule={ AlarmScheduler.scheduleAll(this) },
   ctx=this
  ) }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardiyatiScreen(onOpenPermissions:()->Unit, onPlaySalawat:()->Unit, onPlayAdhan:()->Unit, onReschedule:()->Unit, ctx: android.content.Context){
 var activated by remember{ mutableStateOf(Prefs.isActivated(ctx)) }
 var code by remember{ mutableStateOf("") }
 var codeErr by remember{ mutableStateOf("") }
 var tab by remember{ mutableStateOf(0) }
 // Settings state — persisted locally (SharedPreferences) even after shutdown
 var city by remember{ mutableStateOf(Prefs.get(ctx,"city","القاهرة")) }
 var alPre by remember{ mutableStateOf(Prefs.getBool(ctx,"alPrePrayer",false)) }
 var alAdhan by remember{ mutableStateOf(Prefs.getBool(ctx,"alAdhan",true)) }
 var alSalawat by remember{ mutableStateOf(Prefs.getBool(ctx,"alSalawat",true)) }
 var salPeriod by remember{ mutableStateOf(Prefs.getInt(ctx,"salawatPeriod",60).toString()) }
 var salRate by remember{ mutableStateOf(Prefs.getInt(ctx,"salawatRate",1).toString()) }
 var shiftSystem by remember{ mutableStateOf(Prefs.get(ctx,"shiftSystem","8 ساعات - 3 ورديات")) }
 var tomorrow by remember{ mutableStateOf(Prefs.get(ctx,"tomorrow","صباحية")) }
 var breakMin by remember{ mutableStateOf(Prefs.getInt(ctx,"breakMin",30).toString()) }
 var salary by remember{ mutableStateOf(Prefs.get(ctx,"salary","")) }
 var adv by remember{ mutableStateOf(Prefs.get(ctx,"adv","0")) }
 var meal by remember{ mutableStateOf(Prefs.get(ctx,"meal","0")) }
 var salaryOut by remember{ mutableStateOf("") }
 var breakRunning by remember{ mutableStateOf(false) }
 var breakLeft by remember{ mutableStateOf(0) }
 LaunchedEffect(breakRunning){ while(breakRunning && breakLeft>0){ kotlinx.coroutines.delay(1000); breakLeft-- } if(breakLeft==0) breakRunning=false }
 val now = remember{ Calendar.getInstance() }
 val (lat,lng,tz)=PrayerTimes.cityCoords(city)
 val times=PrayerTimes.forDate(now,lat,lng,tz)
 MaterialTheme{ Surface(Modifier.fillMaxSize()){ Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement=Arrangement.spacedBy(12.dp)){
  Row(horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()){ Text("الورديات بلس", style=MaterialTheme.typography.headlineMedium); Button(onClick=onOpenPermissions){ Text("ضبط الأذونات") } }
  if(!activated){
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("تفعيل التطبيق", style=MaterialTheme.typography.titleLarge)
    OutlinedTextField(code,{code=it}, label={Text("كود التفعيل")}, placeholder={Text("442-244-2412-1224")}, modifier=Modifier.fillMaxWidth())
    if(codeErr.isNotEmpty()) Text(codeErr, color=MaterialTheme.colorScheme.error)
    Button(onClick={ if(code.trim()=="442-244-2412-1224"){ Prefs.setActivated(ctx,true); activated=true } else codeErr="الكود غلط — جرّب: 442-244-2412-1224" }){ Text("تفعيل") }
   } }
  }
  // Tabs — same two tabs as before
  Row{ FilterChip(tab==0,{tab=0}, label={Text("الورديات والصلاة")}); Spacer(Modifier.width(8.dp)); FilterChip(tab==1,{tab=1}, label={Text("الحضور والراتب")}) }
  if(tab==0){
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).format(now.time), style=MaterialTheme.typography.titleLarge)
    Text("الساعة الآن: "+SimpleDateFormat("HH:mm", Locale("ar")).format(now.time))
    Text("المدينة: $city")
    Row{ listOf("القاهرة","الإسكندرية","الجيزة","بورسعيد","أسوان","الأقصر","المنصورة").forEach{ c-> FilterChip(city==c,{ city=c; Prefs.set(ctx,"city",c); onReschedule() }, label={Text(c)}); Spacer(Modifier.width(4.dp)) } }
   } }
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("البريك", style=MaterialTheme.typography.titleLarge)
    OutlinedTextField(breakMin,{breakMin=it; Prefs.setInt(ctx,"breakMin",it.toIntOrNull()?:30)}, label={Text("مدة البريك (دقيقة)")})
    Text(if(breakRunning) "متبقي: ${breakLeft/60}:${String.format("%02d",breakLeft%60)}" else "اضغط لبدء البريك")
    Row{ Button(onClick={ breakLeft=(breakMin.toIntOrNull()?:30)*60; breakRunning=true }){ Text("ابدأ البريك") }; Spacer(Modifier.width(8.dp)); OutlinedButton(onClick={breakRunning=false}){ Text("إيقاف") } }
   } }
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("مواقيت الصلاة", style=MaterialTheme.typography.titleLarge)
    listOf("الفجر" to times.fajr,"الشروق" to times.sunrise,"الظهر" to times.dhuhr,"العصر" to times.asr,"المغرب" to times.maghrib,"العشاء" to times.isha).forEach{ (n,v)-> Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){ Text(n); Text(v) } }
    Text("الحساب: الهيئة المصرية العامة للمساحة — الفجر 19.5°، العشاء 17.5°", style=MaterialTheme.typography.bodySmall)
   } }
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("نظام الورديات", style=MaterialTheme.typography.titleLarge)
    listOf("8 ساعات - 3 ورديات","12 ساعة - ورديتين","24 ساعة","مرن").forEach{ s-> FilterChip(shiftSystem==s,{shiftSystem=s; Prefs.set(ctx,"shiftSystem",s)}, label={Text(s)}) }
    Text("بكرة شغال إيه؟")
    listOf("صباحية","مسائية","ليلية","إجازة").forEach{ s-> FilterChip(tomorrow==s,{tomorrow=s; Prefs.set(ctx,"tomorrow",s)}, label={Text(s)}) }
   } }
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("التنبيهات", style=MaterialTheme.typography.titleLarge)
    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){ Text("إشعار «اقتربت الصلاة» قبل الصلاة بـ 15 دقيقة"); Switch(alPre,{alPre=it; Prefs.setBool(ctx,"alPrePrayer",it); onReschedule()}) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){ Text("تشغيل الأذان عند مواقيت الصلاة"); Switch(alAdhan,{alAdhan=it; Prefs.setBool(ctx,"alAdhan",it); onReschedule()}) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween){ Text("التذكير بالصلاة على النبي ﷺ — صوت فقط"); Switch(alSalawat,{alSalawat=it; Prefs.setBool(ctx,"alSalawat",it); onReschedule()}) }
    Text("صوت «صلّ على النبي محمد ﷺ» نفسه شغال — بدون إشعار وبدون اهتزاز — يعمل حتى في وضع الخمول", style=MaterialTheme.typography.bodySmall)
    OutlinedTextField(salPeriod,{salPeriod=it; Prefs.setInt(ctx,"salawatPeriod",it.toIntOrNull()?:60); onReschedule()}, label={Text("فترة التذكير (دقيقة)")})
    OutlinedTextField(salRate,{salRate=it; Prefs.setInt(ctx,"salawatRate",it.toIntOrNull()?:1); onReschedule()}, label={Text("عدد مرات التذكير في الساعة")})
    Row{ Button(onClick=onPlaySalawat){ Text("جرّب صوت الصلاة على النبي") }; Spacer(Modifier.width(8.dp)); OutlinedButton(onClick=onPlayAdhan){ Text("جرّب الأذان") } }
   } }
  } else {
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("حاسبة الراتب والسلف والبدلات", style=MaterialTheme.typography.titleLarge)
    OutlinedTextField(salary,{salary=it; Prefs.set(ctx,"salary",it)}, label={Text("إجمالي الراتب (جنيه)")})
    OutlinedTextField(adv,{adv=it; Prefs.set(ctx,"adv",it)}, label={Text("سلفة شهرية (جنيه)")})
    OutlinedTextField(meal,{meal=it; Prefs.set(ctx,"meal",it)}, label={Text("بدل وجبة يومي (جنيه)")})
    Button(onClick={ val s=salary.toDoubleOrNull()?:0.0; val a=adv.toDoubleOrNull()?:0.0; val m=(meal.toDoubleOrNull()?:0.0)*26; salaryOut="الصافي التقريبي = ${String.format("%.0f", s - a + m)} جنيه (الراتب - السلفة + بدل الوجبة × 26 يوم)" }){ Text("احسب الراتب") }
    if(salaryOut.isNotEmpty()) Text(salaryOut)
   } }
   Card{ Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("سجّل كل يوم", style=MaterialTheme.typography.titleLarge)
    Text("سجّل حضورك وانصرافك هنا — البيانات محفوظة على الجهاز حتى بعد إيقاف تشغيله.")
    var note by remember{ mutableStateOf(Prefs.get(ctx,"attNote","")) }
    OutlinedTextField(note,{note=it; Prefs.set(ctx,"attNote",it)}, label={Text("ملاحظة اليوم")}, modifier=Modifier.fillMaxWidth())
    Text("الأيام السبعة الجاية وتقويم الشهر والأعياد ورمضان موجودين في النسخة الكاملة — النسخة دي مركّزة على الورديات والصلاة والراتب عشان تبقى Kotlin صافي من غير WebView.", style=MaterialTheme.typography.bodySmall)
   } }
  }
 } } }
}
