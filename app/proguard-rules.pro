-keepattributes *Annotation*
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keep class com.slate.widgets.model.** { *; }
-keep class com.slate.widgets.config.** { *; }
-dontwarn okhttp3.**
