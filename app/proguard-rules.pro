# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Keep line numbers so that stack traces from release builds can be read after
# retracing them with the mapping.txt that the release workflow archives.
-keepattributes SourceFile,LineNumberTable

# Line numbers are enough to locate the frame; the original file name adds nothing and
# would leak the source layout, so replace it with a placeholder.
-renamesourcefileattribute SourceFile

# Keep R8 from machine-dependently narrowing this suspend function's
# Continuation parameter, which breaks F-Droid reproducible builds.
# https://izzyondroid.org/docs/reproducibleBuilds/DebugFailedRBs/
-keep class kotlinx.coroutines.flow.FlowKt__LimitKt {
    *** *emitAbort*(...);
}

# Kept per the F-Droid reproducible builds documentation.
# https://f-droid.org/docs/Reproducible_Builds/#r8-optimizer
-keep class kotlinx.coroutines.CoroutineExceptionHandler
-keep class kotlinx.coroutines.internal.MainDispatcherFactory
