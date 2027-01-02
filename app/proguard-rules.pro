-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
    @kotlinx.serialization.json.JsonNames <fields>;
}
-keep,includedescriptorclasses class com.slate.widgets.model.**$$serializer { *; }
-keepclassmembers class com.slate.widgets.model.** {
    *** Companion;
}
-keep class com.slate.widgets.model.** { *; }
-keep class com.slate.widgets.config.** { *; }
-keep class com.slate.widgets.data.** { *; }

# WebView JS Bridge (CRITICAL for interactive widget taps & console)
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# AppWidgetProviders, BroadcastReceivers & Services
-keep class * extends android.appwidget.AppWidgetProvider { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
-keep class * extends android.service.notification.NotificationListenerService { *; }
-keep class com.slate.widgets.services.** { *; }

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class com.slate.widgets.data.*Entity { *; }
-keep class com.slate.widgets.data.*Dao* { *; }

# OkHttp / MLKit / CameraX / Coroutines / Reflection
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
-keepclassmembers class android.bluetooth.BluetoothDevice {
    public int getBatteryLevel();
    public boolean isConnected();
}
