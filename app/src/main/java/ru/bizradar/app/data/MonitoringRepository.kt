package ru.bizradar.app.data

import kotlinx.coroutines.flow.Flow
import ru.bizradar.app.domain.Company
import ru.bizradar.app.domain.CompanyId
import ru.bizradar.app.domain.MonitoringPreferences
import ru.bizradar.app.domain.MonitoringSnapshot
import ru.bizradar.app.domain.NewsSource
import ru.bizradar.app.domain.SourceId

interface MonitoringRepository {
    val snapshot: Flow<MonitoringSnapshot>

    suspend fun saveCompany(company: Company)
    suspend fun deleteCompany(companyId: CompanyId)
    suspend fun setCompanyMonitoring(companyId: CompanyId, enabled: Boolean)
    suspend fun saveSource(source: NewsSource)
    suspend fun deleteSource(sourceId: SourceId)
    suspend fun savePreferences(preferences: MonitoringPreferences)
}

/** Deliberately unavailable until a Firebase project and authenticated user are configured. */
class UnconfiguredMonitoringRepository : MonitoringRepository {
    override val snapshot: Flow<MonitoringSnapshot> = kotlinx.coroutines.flow.flowOf(MonitoringSnapshot())

    private fun unavailable(): Nothing = error("Firebase не настроен. Подключите Firebase-проект для синхронизации данных.")
    override suspend fun saveCompany(company: Company) = unavailable()
    override suspend fun deleteCompany(companyId: CompanyId) = unavailable()
    override suspend fun setCompanyMonitoring(companyId: CompanyId, enabled: Boolean) = unavailable()
    override suspend fun saveSource(source: NewsSource) = unavailable()
    override suspend fun deleteSource(sourceId: SourceId) = unavailable()
    override suspend fun savePreferences(preferences: MonitoringPreferences) = unavailable()
}
