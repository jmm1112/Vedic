# Keep rules for Vedic release builds (AGP 9 R8 full mode)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# LiteRT-LM native JNI bridge classes
-keep class com.google.ai.edge.litertlm.** { *; }

# Keep Nav3 / Kotlinx Serialization route descriptors
-keepclassmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Optional compile-time / annotation packages safely ignored by R8
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
