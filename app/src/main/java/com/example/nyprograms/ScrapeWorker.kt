package com.example.nyprograms

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.jsoup.Jsoup
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class ScrapeWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val doc = Jsoup.connect("https://innerengineering.sadhguru.org/newyork").get()
            val titles =
                doc.select("h2, .program-title").eachText() // Adjusting selector based on live site

            val prefs = applicationContext.getSharedPreferences("ScraperPrefs", Context.MODE_PRIVATE)
            val oldTitles = prefs.getStringSet("program_titles", emptySet()) ?: emptySet()

            // Find if any title in the scraped list is NOT in our saved list
            val newItems = titles.filter { it !in oldTitles }

            if (newItems.isNotEmpty()) {
                sendNotification(
                    "New Program Added!",
                    "New sessions found: ${newItems.joinToString(", ")}"
                )
                prefs.edit().putStringSet("program_titles", titles.toSet()).apply()
            }
            Result.success()
        } catch (e: Exception) {
            // Handle exceptions like network errors
            Result.retry()
        }
    }

    private fun sendNotification(title: String, content: String) {
        val builder = NotificationCompat.Builder(applicationContext, "PROGRAM_UPDATES")
            .setSmallIcon(R.drawable.badge)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        NotificationManagerCompat.from(applicationContext).notify(1, builder.build())
    }
}
