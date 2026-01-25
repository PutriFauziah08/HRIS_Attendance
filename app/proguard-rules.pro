# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# --- BouncyCastle core ---
-keep class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**

# --- BouncyCastle JSSE ---
-keep class org.bouncycastle.jsse.** { *; }
-dontwarn org.bouncycastle.jsse.**

# --- SSL / TLS ---
-keep class javax.net.ssl.** { *; }
-keep class javax.security.** { *; }

-keep class org.conscrypt.** { *; }
-dontwarn org.conscrypt.**

# --- OpenJSSE ---
-keep class org.openjsse.** { *; }
-dontwarn org.openjsse.**
