package cn.zhijiao.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.chaquo.python.Python
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private data class CourseItem(
    val id: String,
    val name: String,
    val teacher: String,
    val progress: String,
    val info: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AssistantApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssistantApp() {
    val activity = androidx.compose.ui.platform.LocalContext.current as MainActivity
    var platform by remember { mutableStateOf("mooc") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var skipText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("normal") }
    var status by remember { mutableStateOf("尚未连接平台") }
    var busy by remember { mutableStateOf(false) }
    var courses by remember { mutableStateOf(emptyList<CourseItem>()) }

    fun execute(task: String) {
        if (busy) return
        busy = true
        status = task
        activity.lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    val module = Python.getInstance().getModule("android_bridge")
                    // Configure app-private storage before any Python client imports its logger.
                    module.callAttr("configure", java.io.File(activity.filesDir, "logs").absolutePath)
                    when (task) {
                        "正在登录并读取课程…" -> {
                            module.callAttr("login", platform, username, password, token).toString()
                            module.callAttr("courses", platform).toString()
                        }
                        else -> module.callAttr("run_learning", platform, skipText, mode).toString()
                    }
                }
                if (task == "正在登录并读取课程…") {
                    val root = JSONObject(result)
                    val rows = root.optJSONArray("rows")
                    val loaded = mutableListOf<CourseItem>()
                    if (rows != null) {
                        for (i in 0 until rows.length()) {
                            val row = rows.getJSONObject(i)
                            loaded += CourseItem(
                                row.optString("id"), row.optString("name"),
                                row.optString("teacher"), row.optString("progress"),
                                row.optString("courseInfoName")
                            )
                        }
                    }
                    courses = loaded
                    status = "登录成功，读取到 ${loaded.size} 门课程"
                } else {
                    val root = JSONObject(result)
                    status = "执行结束：${root.optJSONObject("stats")?.toString() ?: result}"
                }
            } catch (error: Exception) {
                status = "操作失败：${error.message ?: error.javaClass.simpleName}"
            } finally {
                busy = false
            }
        }
    }

    MaterialTheme(colorScheme = lightColorScheme()) {
        Scaffold(topBar = { TopAppBar(title = { Text("智慧职教助手") }) }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text("平台", style = MaterialTheme.typography.titleMedium) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = platform == "mooc", onClick = { platform = "mooc" }, label = { Text("MOOC / AI 优课") })
                        FilterChip(selected = platform == "resource", onClick = { platform = "resource" }, label = { Text("资源库") })
                    }
                }
                item { OutlinedTextField(username, { username = it }, label = { Text("账号") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(password, { password = it }, label = { Text("密码") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item { OutlinedTextField(token, { token = it }, label = { Text("OAuth Token（可选）") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                item {
                    Button(
                        onClick = { execute("正在登录并读取课程…") },
                        enabled = !busy && (token.isNotBlank() || (username.isNotBlank() && password.isNotBlank())),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (busy) "请稍候…" else "登录并读取课程") }
                }
                item { HorizontalDivider() }
                item { Text("学习管理", style = MaterialTheme.typography.titleMedium) }
                item { OutlinedTextField(skipText, { skipText = it }, label = { Text("跳过课程关键词（用 # 分隔，可留空）") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mode == "normal", onClick = { mode = "normal" }, label = { Text("正常模式") })
                        FilterChip(selected = mode == "fast", onClick = { mode = "fast" }, label = { Text("快速模式") })
                    }
                }
                item {
                    Text(
                        if (platform == "mooc") "媒体心跳：每轮随机 10–50 秒，按单调时钟累计实际运行时间，并回读平台记录。" else "资源库：沿用原项目资源元数据和学习记录适配。",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                item {
                    Button(onClick = { execute("正在执行学习管理…") }, enabled = !busy && courses.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                        Text("开始学习管理")
                    }
                }
                item { Text("课程列表（${courses.size}）", style = MaterialTheme.typography.titleMedium) }
                items(courses) { course ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(course.name, style = MaterialTheme.typography.titleSmall)
                            if (course.info.isNotBlank()) Text(course.info, style = MaterialTheme.typography.bodySmall)
                            Text("教师：${course.teacher}    进度：${course.progress}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item { HorizontalDivider() }
                item { Text("状态：$status", color = MaterialTheme.colorScheme.secondary) }
                item { Text("0.2.2 · Android 8.0+ · arm64-v8a", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
