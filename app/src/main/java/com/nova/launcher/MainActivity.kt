package com.nova.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.nova.launcher.music.MusicActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nova_settings", MODE_PRIVATE)
        setContent {
            var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
            val colors = if (dark) darkColorScheme(background=Color(0xFF08090A), surface=Color(0xFF17191B), primary=Color(0xFFE8F05A))
                else lightColorScheme(background=Color(0xFFF4F4F0), surface=Color.White, primary=Color(0xFF25282A))
            MaterialTheme(colorScheme=colors) {
                Surface(Modifier.fillMaxSize(), color=MaterialTheme.colorScheme.background) {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement=Arrangement.SpaceBetween) {
                        Column {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text("NOVA", fontSize=13.sp, letterSpacing=5.sp, fontWeight=FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick={ dark=!dark; prefs.edit().putBoolean("dark",dark).apply() }) {
                                    Text(if (dark) "DARK" else "LIGHT")
                                }
                            }
                            Spacer(Modifier.height(40.dp))
                            Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()), fontSize=72.sp, fontWeight=FontWeight.Light)
                            Text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()).uppercase(),
                                fontSize=11.sp, letterSpacing=2.sp)
                        }
                        Column(verticalArrangement=Arrangement.spacedBy(16.dp)) {
                            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                                .clickable { startActivity(Intent(this@MainActivity, MusicActivity::class.java)) }
                                .padding(18.dp), verticalAlignment=Alignment.CenterVertically) {
                                Icon(Icons.Default.MusicNote, null)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("NOVA MUSIC", fontSize=12.sp, letterSpacing=2.sp, fontWeight=FontWeight.Bold)
                                    Text("Your offline music library", fontSize=11.sp)
                                }
                                Text("OPEN  →", fontSize=10.sp)
                            }
                            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp)).padding(18.dp),
                                verticalAlignment=Alignment.CenterVertically) {
                                Icon(Icons.Default.Search, null)
                                Spacer(Modifier.width(12.dp))
                                Text("App drawer foundation", fontSize=12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
