package ru.bizradar.app.domain

import java.time.Instant

@JvmInline
value class CompanyId(val value: String)

@JvmInline
value class SourceId(val value: String)

data class Company(
    val id: CompanyId,
    val name: String,
    val inn: String? = null,
    val kpp: String? = null,
    val keywords: List<String> = emptyList(),
    val isMonitoringActive: Boolean = true,
)

enum class PlatformType { TELEGRAM, SOCIAL, NEWS_SITE, RSS }
enum class Sentiment { POSITIVE, NEUTRAL, NEGATIVE }
enum class RiskLevel { LOW, MEDIUM, HIGH }
enum class NewsOrigin { CUSTOM_SOURCE, WEB_SEARCH }

data class NewsItem(
    val id: String,
    val companyId: CompanyId,
    val title: String,
    val digest: String,
    val sourceName: String,
    val sourceUrl: String,
    val origin: NewsOrigin,
    val sentiment: Sentiment,
    val riskLevel: RiskLevel,
    val riskReason: String,
    val publishedAt: Instant?,
    val fetchedAt: Instant,
)

data class NewsSource(
    val id: SourceId,
    val title: String,
    val url: String,
    val platformType: PlatformType,
    val isEnabled: Boolean = true,
)

data class MonitoringPreferences(
    val enableWebSearch: Boolean = false,
    val backgroundSyncEnabled: Boolean = false,
    val syncIntervalHours: Int = 6,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    init { require(syncIntervalHours in setOf(1, 6, 12, 24)) }
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class AgentStage { IDLE, FETCHING, SEARCHING_WEB, ANALYZING, SAVING }

data class AgentProgress(
    val stage: AgentStage = AgentStage.IDLE,
    val completed: Int = 0,
    val total: Int = 0,
    val message: String? = null,
)

data class MonitoringSnapshot(
    val companies: List<Company> = emptyList(),
    val sources: List<NewsSource> = emptyList(),
    val news: List<NewsItem> = emptyList(),
    val preferences: MonitoringPreferences = MonitoringPreferences(),
    val progress: AgentProgress = AgentProgress(),
    val lastRunAt: Instant? = null,
    val error: String? = null,
)
