-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class io.jarvis.android.service.** { *; }
-keep class io.jarvis.android.widget.** { *; }
-dontwarn okio.**
-dontwarn javax.annotation.**
-keep class androidx.core.content.FileProvider { *; }
-keep class rikka.shizuku.** { *; }
-keep interface rikka.shizuku.** { *; }
-keep class * extends android.os.Binder { *; }
-keep class * implements android.os.IInterface { *; }
-keep class io.jarvis.android.accessibility.IShizukuRebinder** { *; }
-keep class io.jarvis.android.accessibility.ShizukuRebinderUserService {
    <init>();
    <init>(android.content.Context);
    *;
}
-keep class ai.onnxruntime.** { *; }
-dontwarn ai.onnxruntime.**
