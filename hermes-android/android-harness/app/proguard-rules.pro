-keepattributes *Annotation*
-keep class com.hermes.android.core.model.** { *; }
-keepclassmembers class com.hermes.android.core.model.** { *; }

# code_exec (Rhino) and the git toolset (JGit) load classes reflectively.
-keep class org.mozilla.javascript.** { *; }
-dontwarn org.mozilla.javascript.**
-keep class org.eclipse.jgit.** { *; }
-dontwarn org.eclipse.jgit.**
-dontwarn javax.naming.**
-dontwarn java.beans.**
-dontwarn org.slf4j.**
