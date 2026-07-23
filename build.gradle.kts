plugins {
    // AGP 8.2 for D8 Kotlin metadata compatibility; ChatUI scaffold otherwise
    id("com.android.application").version("8.2.2").apply(false)
    id("com.android.library").version("8.2.2").apply(false)
    kotlin("android").version("2.0.21").apply(false)
    kotlin("multiplatform").version("2.0.21").apply(false)
    id("com.google.devtools.ksp").version("2.0.21-1.0.27").apply(false)

}

buildscript {
    Version.applyGradleProperties(
        kotlinVersion = findProperty("kotlinVersion") as? String,
        kuiklyCoreVersion = findProperty("kuiklyCoreVersion") as? String,
        kotlinOhosVersion = findProperty("kotlinOhosVersion") as? String,
    )
    dependencies {
        classpath(BuildPlugin.kuikly)
    }
}