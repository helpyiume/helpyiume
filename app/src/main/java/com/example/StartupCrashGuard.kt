package com.example

import android.content.Context

/**
 * Captures the last uncaught startup/runtime exception summary locally so standalone
 * APK users without ADB can read and report the exact crash cause on next launch.
 */
object StartupCrashGuard {
    private const val PREFS_NAME = "helptume_crash_diag"
    private const val KEY_LAST_CRASH = "last_crash_summary"

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        installed = true
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val appFrame = throwable.stackTrace.firstOrNull {
                    it.className.startsWith("com.example")
                } ?: throwable.stackTrace.firstOrNull()
                val where = appFrame?.let { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
                    ?: "unknown"
                val message = throwable.message?.take(220).orEmpty()
                val summary = buildString {
                    append(throwable.javaClass.simpleName)
                    if (message.isNotBlank()) append(": ").append(message)
                    append("\n@ ").append(where)
                }
                appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_LAST_CRASH, summary)
                    .commit()
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun consumeLastCrash(context: Context): String? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LAST_CRASH, null)?.takeIf { it.isNotBlank() }
        if (saved != null) {
            prefs.edit().remove(KEY_LAST_CRASH).apply()
        }
        return saved
    }
}
