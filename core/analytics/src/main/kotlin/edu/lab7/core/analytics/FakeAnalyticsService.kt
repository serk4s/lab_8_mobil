package edu.lab7.core.analytics

class FakeAnalyticsService(
    private val logger: (String) -> Unit = {},
) : AnalyticsService {
    data class Event(
        val name: String,
        val params: Map<String, Any>,
    )

    data class ErrorEvent(
        val message: String,
        val error: Throwable?,
    )

    private val mutableEvents = mutableListOf<Event>()
    private val mutableErrors = mutableListOf<ErrorEvent>()

    val events: List<Event>
        get() = mutableEvents.toList()

    val errors: List<ErrorEvent>
        get() = mutableErrors.toList()

    override fun trackEvent(name: String, params: Map<String, Any>) {
        mutableEvents += Event(name, params)
        logger("event=$name params=$params")
    }

    override fun trackError(message: String, error: Throwable?) {
        mutableErrors += ErrorEvent(message, error)
        logger("error=$message throwable=${error?.javaClass?.simpleName}")
    }
}
