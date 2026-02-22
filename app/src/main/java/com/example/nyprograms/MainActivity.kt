package com.example.nyprograms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import java.time.Duration
import java.util.*

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this)
        setContentView(webView)

        // This renders the specific HTML output you requested
        webView.loadUrl("https://innerengineering.sadhguru.org/newyork")

        createNotificationChannel()
        setupDailyTask()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Program Updates"
            val descriptionText = "Notifications for new programs"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("PROGRAM_UPDATES", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun setupDailyTask() {
        // Calculate delay for 9:00 AM Central Time
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("America/Chicago"))
        val now = Calendar.getInstance(TimeZone.getTimeZone("America/Chicago"))

        calendar.set(Calendar.HOUR_OF_DAY, 9)
        calendar.set(Calendar.MINUTE, 0)

        if (now.after(calendar)) calendar.add(Calendar.DAY_OF_MONTH, 1)

        val delay = calendar.timeInMillis - now.timeInMillis

        val scrapeRequest = PeriodicWorkRequestBuilder<ScrapeWorker>(Duration.ofHours(24))
            .setInitialDelay(Duration.ofMillis(delay))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "DailyIshaScrape",
            ExistingPeriodicWorkPolicy.KEEP,
            scrapeRequest
        )
    }
}