package app.minlauncher.helper.usageStats

/**
 * A data class to hold simplified usage statistics.
 *
 * @property day The day since epoch that this object concerns.
 * @property timeUsed The time that the application has been in the foreground in milliseconds on this day.
 * @property applicationId The package name of the application that this object concerns.
 */
data class SimpleUsageStat(
    val day: Long,
    val timeUsed: Long,
    val applicationId: String,
)
