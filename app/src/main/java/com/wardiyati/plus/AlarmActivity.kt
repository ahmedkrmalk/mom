
package com.wardiyati.plus
import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
class AlarmActivity:ComponentActivity(){
 override fun onCreate(saved:Bundle?){ super.onCreate(saved)
  window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  val action=intent.getStringExtra("action")?:"adhan"
  setContent{ MaterialTheme{ Surface(Modifier.fillMaxSize()){ Column(Modifier.padding(24.dp), verticalArrangement=Arrangement.spacedBy(16.dp)){
   Text(if(action=="pre_prayer") "اقتربت الصلاة" else "حان الآن وقت الصلاة", style=MaterialTheme.typography.headlineMedium)
   Text("اضغط إيقاف لإسكات التنبيه")
   Button(onClick={ AlertForegroundService.start(this@AlarmActivity,"stop"); finish() }){ Text("إيقاف") }
   Button(onClick={ finish() }){ Text("تمام") }
  } } } }
 }
}
