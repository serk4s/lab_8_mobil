package edu.lab7.taskplanner.analytics

import edu.lab7.core.analytics.AnalyticsService
import io.appmetrica.analytics.AppMetrica

class AppMetricaAnalyticsService : AnalyticsService {
    override fun trackEvent(name: String, params: Map<String, Any>) {
        AppMetrica.reportEvent(name, params)
    }

    override fun trackError(message: String, error: Throwable?) {
        AppMetrica.reportError(message, error)
    }
}
