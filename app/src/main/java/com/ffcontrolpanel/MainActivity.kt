package com.ffcontrolpanel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Background = Color(0xFF0B0D12)
private val Panel = Color(0xFF171B24)
private val Accent = Color(0xFF7C5CFC)
private val Muted = Color(0xFF9AA3B2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FFControlPanel() }
    }
}

@Composable
fun FFControlPanel() {
    var selected by remember { mutableStateOf("Início") }
    var seconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    var sessions by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            seconds++
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Background,
        surface = Panel,
        primary = Accent,
        onBackground = Color.White,
        onSurface = Color.White
    )) {
        Scaffold(containerColor = Background, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Início", "Treino", "Notas").forEach { item ->
                    NavigationBarItem(
                        selected = selected == item,
                        onClick = { selected = item },
                        icon = {
                            Icon(
                                when (item) {
                                    "Treino" -> Icons.Default.Timer
                                    "Notas" -> Icons.Default.EditNote
                                    else -> Icons.Default.Dashboard
                                }, contentDescription = item
                            )
                        },
                        label = { Text(item) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = Accent,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("FF CONTROL PANEL", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        when (selected) {
                            "Treino" -> "Central de treino"
                            "Notas" -> "Suas anotações"
                            else -> "Painel de controle"
                        },
                        color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold
                    )
                    Text("Ferramentas independentes para organizar sua prática.", color = Muted, fontSize = 13.sp)
                }
                when (selected) {
                    "Início" -> {
                        item {
                            PanelCard {
                                Text("RESUMO", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Stat("Sessões", sessions.toString())
                                    Stat("Tempo atual", formatTime(seconds))
                                }
                            }
                        }
                        item {
                            PanelCard {
                                Text("ACESSO RÁPIDO", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { selected = "Treino" }, modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                                    Icon(Icons.Default.PlayArrow, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Abrir cronômetro")
                                }
                                OutlinedButton(onClick = { selected = "Notas" }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.EditNote, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Abrir anotações")
                                }
                            }
                        }
                        item {
                            PanelCard {
                                Text("LEMBRETE", color = Accent, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text("Use as ferramentas para acompanhar sua evolução. O aplicativo não altera nem controla o Free Fire.", color = Muted)
                            }
                        }
                    }
                    "Treino" -> {
                        item {
                            PanelCard {
                                Text("CRONÔMETRO DE SESSÃO", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(18.dp))
                                Text(formatTime(seconds), fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Accent)
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { running = !running },
                                        colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                                        Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (running) "Pausar" else "Iniciar")
                                    }
                                    OutlinedButton(onClick = { running = false; seconds = 0 }) {
                                        Icon(Icons.Default.Refresh, null)
                                        Text(" Zerar")
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { sessions++; running = false; seconds = 0 },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Finalizar e registrar sessão") }
                            }
                        }
                        item {
                            PanelCard {
                                Text("DICA DE TREINO", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text("Faça pausas regulares e priorize a consistência. Registre o que deseja melhorar em cada sessão.", color = Muted)
                            }
                        }
                    }
                    else -> {
                        item {
                            PanelCard {
                                Text("ANOTAÇÕES", fontWeight = FontWeight.Bold)
                                Text("Registre observações e configurações que você queira consultar depois.", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp),
                                    placeholder = { Text("Digite suas anotações...") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Accent,
                                        unfocusedBorderColor = Muted,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                                Text("As anotações ficam nesta tela enquanto o app estiver aberto.", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
                item {
                    Text("FF Control Panel • versão 1.0.0", color = Muted, fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                }
            }
        }
    }
}

@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

private fun formatTime(total: Int): String {
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val secs = total % 60
    return if (hours > 0) "%02d:%02d:%02d".format(hours, minutes, secs)
    else "%02d:%02d".format(minutes, secs)
}
