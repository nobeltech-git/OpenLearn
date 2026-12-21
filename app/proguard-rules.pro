# OpenLearn R8 rules.
# Keep the WorkManager worker reachable by reflection (WorkManager instantiates it by name).
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class com.openlearn.app.reminder.ReminderWorker { <init>(...); }
-keep class com.openlearn.app.MainActivity { <init>(...); }
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
