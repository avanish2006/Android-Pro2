package com.example.cse225

import android.R
import android.app.*
import android.content.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.*

class MainActivity17 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TaskScreen(this) }
    }
}

@Composable
fun TaskScreen(context: Context) {
    var task by remember { mutableStateOf("") }
    var hour by remember { mutableStateOf(12) }
    var minute by remember { mutableStateOf(0) }

    Column(modifier = Modifier.padding(20.dp)) {

        Text("Task Reminder", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = task,
            onValueChange = { task = it },
            label = { Text("Enter Task") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        TimePickerDialog(
            context,
            { _, h, m -> hour = h; minute = m },
            hour,
            minute,
            true
        ).apply {
            Button(onClick = { show() }) {
                Text("Select Time")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            setAlarm(context, task, hour, minute)
        }) {
            Text("Add Task")
        }
    }
}

// Alarm Function
fun setAlarm(context: Context, task: String, hour: Int, minute: Int) {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
    }

    val intent = Intent(context, AlarmReceiver::class.java)
    intent.putExtra("task", task)

    val pendingIntent = PendingIntent.getBroadcast(
        context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    alarmManager.setExact(
        AlarmManager.RTC_WAKEUP,
        calendar.timeInMillis,
        pendingIntent
    )
}

// BroadcastReceiver
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val task = intent.getStringExtra("task")

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "task_channel"

        val channel = NotificationChannel(
            channelId,
            "Task Reminder",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

        val notification = Notification.Builder(context, channelId)
            .setContentTitle("Reminder")
            .setContentText(task)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .build()

        notificationManager.notify(1, notification)
    }
}