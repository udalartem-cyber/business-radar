package ru.bizradar.app.domain

private val innPattern = Regex("^(?:\\d{10}|\\d{12})$")
private val kppPattern = Regex("^\\d{9}$")

fun validateCompany(name: String, inn: String, kpp: String): String? {
    val normalizedInn = inn.trim()
    val normalizedKpp = kpp.trim()
    if (name.trim().isEmpty() && normalizedInn.isEmpty()) return "Укажите название или ИНН"
    if (normalizedInn.isNotEmpty() && !innPattern.matches(normalizedInn)) return "ИНН должен содержать 10 или 12 цифр"
    if (normalizedKpp.isNotEmpty() && !kppPattern.matches(normalizedKpp)) return "КПП должен содержать 9 цифр"
    return null
}

fun validateSourceUrl(value: String): String? {
    val input = value.trim()
    if (input.isEmpty()) return "Укажите адрес источника"
    val normalized = if (input.startsWith("@")) "https://t.me/${input.drop(1)}" else input
    val uri = runCatching { java.net.URI(normalized) }.getOrNull()
        ?: return "Некорректный адрес"
    if (uri.scheme !in setOf("http", "https") || uri.host.isNullOrBlank()) return "Допустимы только публичные HTTP/HTTPS-адреса"
    if (uri.userInfo != null) return "Адрес не должен содержать учётные данные"
    val host = uri.host.lowercase()
    if (host == "localhost" || host.endsWith(".localhost") || host.endsWith(".local") || host.matches(Regex("\\d{1,3}(?:\\.\\d{1,3}){3}"))) {
        return "Локальные и IP-адреса не поддерживаются"
    }
    return null
}
