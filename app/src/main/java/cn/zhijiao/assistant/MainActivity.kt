package cn.zhijiao.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AssistantApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssistantApp() {
    var selected by remember { mutableStateOf("MOOC / AI 优课") }
    var status by remember { mutableStateOf("尚未连接平台") }
    MaterialTheme(colorScheme = lightColorScheme()) {
        Scaffold(topBar = {
            TopAppBar(title = { Text("智慧职教助手") })
        }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Text("平台选择", style = MaterialTheme.typography.titleMedium) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MOOC / AI 优课", "资源库").forEach { platform ->
                            OutlinedButton(
                                onClick = { selected = platform },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (selected == platform) "✓  $platform" else platform) }
                        }
                    }
                }
                item { Text("当前平台：$selected") }
                item { HorizontalDivider() }
                item { Text("工作模式", style = MaterialTheme.typography.titleMedium) }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("学习管理")
                            Text("平台登录、课程读取与学习记录适配正在移植。")
                            Button(onClick = { status = "平台 API 适配尚未完成" }) { Text("检查连接") }
                        }
                    }
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("计时调度")
                            Text("独立计时调度模块已纳入源码；与各平台记录接口的联调尚未完成。")
                        }
                    }
                }
                item { Text("状态：$status", color = MaterialTheme.colorScheme.secondary) }
                item { Text("版本 0.1.0 · Android 8.0+ · arm64-v8a", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
