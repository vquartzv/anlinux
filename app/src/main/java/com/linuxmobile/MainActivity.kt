package com.linuxmobile

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF0B1220)
private val Panel = Color(0xFF151F30)
private val Green = Color(0xFF35D07F)
private val Muted = Color(0xFF9AA9BD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LinuxMobileScreen(
            onStart = { runTermuxCommand("$HOME/linux-mobile/start-linux.sh") },
            onStop = { runTermuxCommand("$HOME/linux-mobile/stop-linux.sh") },
            onTerminal = { openPackage("com.termux") },
            onDesktop = { openPackage("com.termux.x11") },
            onSetup = { openUrl("https://github.com/termux/termux-x11") }
        ) }
    }

    private fun runTermuxCommand(script: String) {
        val intent = Intent("com.termux.RUN_COMMAND").apply {
            component = ComponentName("com.termux", "com.termux.app.RunCommandService")
            putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-lc", script))
            putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", true)
        }
        try {
            startService(intent)
            Toast.makeText(this, "Команда отправлена в Termux", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось запустить Termux. Проверьте установку и разрешение RUN_COMMAND.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openPackage(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch)
        else Toast.makeText(this, "Приложение $packageName не найдено", Toast.LENGTH_LONG).show()
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

@Composable
private fun LinuxMobileScreen(
    onStart: () -> Unit,
    onStop: () -> Unit,
    onTerminal: () -> Unit,
    onDesktop: () -> Unit,
    onSetup: () -> Unit
) {
    var showHelp by remember { mutableStateOf(false) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Green,
            background = Bg,
            surface = Panel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF173C31)) {
                        Icon(Icons.Default.Terminal, null, tint = Green, modifier = Modifier.padding(12.dp).size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Linux Mobile", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("Debian ARM64 • Android без root", color = Muted, fontSize = 12.sp)
                    }
                    Surface(color = Color(0xFF173C31), shape = RoundedCornerShape(50)) {
                        Text("v0.1", color = Green, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 12.sp)
                    }
                }

                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("LINUX ENVIRONMENT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Debian + XFCE", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.Default.Laptop, null, tint = Green, modifier = Modifier.size(32.dp))
                    }
                    Text("Состояние среды определяется командами Termux. Кнопка запуска отправляет скрипт в Termux.", color = Muted, fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill("ARM64")
                        Spacer(Modifier.width(8.dp))
                        StatusPill("NO ROOT")
                        Spacer(Modifier.width(8.dp))
                        StatusPill("GPU: TEST")
                    }
                }

                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Запустить Linux", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionTile("Рабочий стол", Icons.Default.DesktopWindows, Modifier.weight(1f), onDesktop)
                    ActionTile("Терминал", Icons.Default.Terminal, Modifier.weight(1f), onTerminal)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionTile("Остановить", Icons.Default.StopCircle, Modifier.weight(1f), onStop)
                    ActionTile("Настройка", Icons.Default.Settings, Modifier.weight(1f)) { showHelp = true }
                }

                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Аппаратное ускорение", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, null, tint = Color(0xFFFFC857))
                        Spacer(Modifier.width(8.dp))
                        Text("Vulkan / Turnip пока не подтверждены", color = Color(0xFFFFD27A), fontSize = 13.sp)
                    }
                    Text("KGSL доступен, но текущий Turnip не распознаёт GPU ID 6812. Статус станет активным только после успешного теста Vulkan.", color = Muted, fontSize = 12.sp)
                }

                Text("Linux Mobile — управляющее приложение. Debian, Termux и Termux:X11 устанавливаются отдельно.", color = Muted, fontSize = 11.sp)
            }
        }

        if (showHelp) {
            AlertDialog(
                onDismissRequest = { showHelp = false },
                title = { Text("Первоначальная настройка") },
                text = {
                    Text(
                        "1. Установите Termux и Termux:X11.\n" +
                        "2. В Termux установите proot-distro и Debian.\n" +
                        "3. Разрешите внешние команды: ~/.termux/termux.properties → allow-external-apps=true.\n" +
                        "4. Создайте скрипты ~/linux-mobile/start-linux.sh и stop-linux.sh.\n" +
                        "5. Перезапустите Termux.\n\n" +
                        "Подробная инструкция находится в README проекта."
                    )
                },
                confirmButton = { TextButton(onClick = { showHelp = false }) { Text("Понятно") } },
                dismissButton = { TextButton(onClick = onSetup) { Text("Termux:X11") } }
            )
        }
    }
}

@Composable
private fun StatusPill(label: String) {
    Surface(color = Color(0xFF243247), shape = RoundedCornerShape(50)) {
        Text(label, color = Color(0xFFB9C8DA), fontSize = 10.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
    }
}

@Composable
private fun ActionTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.height(62.dp), shape = RoundedCornerShape(14.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(icon, null)
            Text(label, fontSize = 12.sp)
        }
    }
}
