package ru.bizradar.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.bizradar.app.domain.Company
import ru.bizradar.app.domain.MonitoringSnapshot
import ru.bizradar.app.domain.validateCompany
import ru.bizradar.app.domain.validateSourceUrl

private enum class Destination(val label: String, val icon: ImageVector) {
    FEED("Лента", Icons.AutoMirrored.Filled.Article),
    COMPANIES("Компании", Icons.Filled.Business),
    SOURCES("Источники", Icons.Filled.Language),
    SETTINGS("Настройки", Icons.Filled.Settings),
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BizRadarApp() {
    var destination by remember { mutableStateOf(Destination.FEED) }
    var showAddCompany by remember { mutableStateOf(false) }
    var showAddSource by remember { mutableStateOf(false) }
    val snapshot = remember { MonitoringSnapshot() }
    var notice by remember { mutableStateOf<String?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("БизнесРадар", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(destination.label, style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = { notice = "Firebase не подключён — обновление пока недоступно." }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Обновить")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destination = item },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            when (destination) {
                Destination.COMPANIES -> FloatingActionButton(onClick = { showAddCompany = true }) { Icon(Icons.Filled.Business, "Добавить компанию") }
                Destination.SOURCES -> FloatingActionButton(onClick = { showAddSource = true }) { Icon(Icons.Filled.Language, "Добавить источник") }
                else -> Unit
            }
        },
    ) { padding ->
        AnimatedContent(targetState = destination, label = "destination", modifier = Modifier.padding(padding)) { target ->
            when (target) {
                Destination.FEED -> FeedScreen(snapshot) { notice = "Подключите Firebase и проверенный AI-провайдер для запуска сбора." }
                Destination.COMPANIES -> CompaniesScreen(snapshot.companies) { notice = "Синхронизация недоступна без Firebase." }
                Destination.SOURCES -> SourcesScreen()
                Destination.SETTINGS -> SettingsScreen()
            }
        }
    }

    if (showAddCompany) {
        AddCompanyDialog(
            onDismiss = { showAddCompany = false },
            onSave = { name, inn, kpp ->
                validateCompany(name, inn, kpp)?.let { notice = it } ?: run {
                    notice = "Для сохранения подключите Firebase-проект."
                    showAddCompany = false
                }
            },
        )
    }
    if (showAddSource) {
        AddSourceDialog(onDismiss = { showAddSource = false }, onSave = { notice = it; showAddSource = false })
    }
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text("БизнесРадар") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("Понятно") } },
        )
    }
}

@Composable
private fun FeedScreen(snapshot: MonitoringSnapshot, onRun: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Мониторинг не настроен", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Подключите аккаунт и источники, чтобы начать сбор.", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onRun) { Icon(Icons.Filled.Refresh, contentDescription = "Обновить сейчас") }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRun, modifier = Modifier.fillMaxWidth()) { Text("Обновить сейчас") }
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("Последние публикации", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        EmptyState(
            icon = Icons.AutoMirrored.Filled.Article,
            title = "Лента пока пуста",
            body = "После подключения источников и первого запуска здесь появятся публикации с дайджестом и оценкой риска.",
        )
    }
}

@Composable
private fun CompaniesScreen(companies: List<Company>, onToggle: (Company) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        if (companies.isEmpty()) {
            EmptyState(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Business,
                title = "Добавьте первую компанию",
                body = "Отслеживайте публикации по названию и реквизитам юридического лица.",
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                items(companies, key = { it.id.value }) { company ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(company.name.ifBlank { "Компания без названия" }, fontWeight = FontWeight.SemiBold)
                                Text(listOfNotNull(company.inn?.let { "ИНН $it" }, company.kpp?.let { "КПП $it" }).joinToString(" · "))
                            }
                            Switch(checked = company.isMonitoringActive, onCheckedChange = { onToggle(company) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourcesScreen() {
    EmptyState(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        icon = Icons.Filled.Language,
        title = "Источники не добавлены",
        body = "Доступность публичных RSS, сайтов и Telegram-ссылок зависит от самого ресурса.",
    )
}

@Composable
private fun SettingsScreen() {
    androidx.compose.foundation.lazy.LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Интеграции", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Firebase и Google Sign-In не настроены", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text("AI-анализ и веб-поиск отключены до выбора проверенного провайдера.", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Фоновое обновление", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("WorkManager выполняет задачи приблизительно: Android может отложить запуск.", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier.size(42.dp))
            Spacer(Modifier.height(16.dp))
            Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(body, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AddCompanyDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var inn by remember { mutableStateOf("") }
    var kpp by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая компания") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Название") }, singleLine = true)
                OutlinedTextField(inn, { inn = it.filter(Char::isDigit).take(12) }, label = { Text("ИНН") }, singleLine = true)
                OutlinedTextField(kpp, { kpp = it.filter(Char::isDigit).take(9) }, label = { Text("КПП (необязательно)") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, inn, kpp) }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
private fun AddSourceDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var url by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый источник") },
        text = {
            Column {
                OutlinedTextField(url, { url = it; error = null }, label = { Text("URL или @канал") }, singleLine = true, isError = error != null)
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = { error = validateSourceUrl(url); if (error == null) onSave("Для сохранения подключите Firebase-проект.") }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
