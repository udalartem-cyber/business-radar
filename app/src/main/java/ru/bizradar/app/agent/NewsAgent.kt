package ru.bizradar.app.agent

import kotlinx.coroutines.flow.Flow
import ru.bizradar.app.domain.Company
import ru.bizradar.app.domain.NewsItem
import ru.bizradar.app.domain.NewsSource
import ru.bizradar.app.domain.MonitoringPreferences

sealed interface AgentEvent {
    data class Progress(val stage: ru.bizradar.app.domain.AgentStage, val completed: Int, val total: Int) : AgentEvent
    data class NewsFound(val item: NewsItem) : AgentEvent
    data class Failed(val reason: String) : AgentEvent
    data object Completed : AgentEvent
}

interface SourceFetcher {
    suspend fun fetch(source: NewsSource, company: Company): List<RawPublication>
}

interface WebSearchProvider {
    suspend fun search(company: Company, limit: Int): List<RawPublication>
}

interface PublicationAnalyzer {
    suspend fun analyze(company: Company, publication: RawPublication): NewsItem
}

data class RawPublication(
    val title: String,
    val url: String,
    val sourceName: String,
    val text: String,
    val publishedAt: java.time.Instant?,
    val canonicalId: String? = null,
)

interface NewsAgent {
    fun run(companies: List<Company>, sources: List<NewsSource>, preferences: MonitoringPreferences): Flow<AgentEvent>
}

/** No network or AI behavior is faked. Configure approved providers before enabling collection. */
class UnconfiguredNewsAgent : NewsAgent {
    override fun run(companies: List<Company>, sources: List<NewsSource>, preferences: MonitoringPreferences): Flow<AgentEvent> =
        kotlinx.coroutines.flow.flow {
            emit(AgentEvent.Failed("Сбор новостей недоступен: подключите проверенный источник и AI-провайдер."))
        }
}
