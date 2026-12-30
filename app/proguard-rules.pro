-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class id.catat.hutang.data.backup.** { *; }
-keepclassmembers class id.catat.hutang.data.backup.** {
    *** Companion;
}
-keepclassmembers class id.catat.hutang.data.backup.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
