object Version {

    const val DEFAULT_KUIKLY_CORE = "2.15.0"
    const val DEFAULT_KOTLIN = "2.0.21"
    const val DEFAULT_KOTLIN_OHOS = "2.0.21-ohos"

    /**
     * Override via Gradle `-PkotlinVersion=` / `-PkuiklyCoreVersion=` (publish-maven.sh).
     */
    var kotlinVersion: String = DEFAULT_KOTLIN
    var kuiklyCoreVersion: String = DEFAULT_KUIKLY_CORE
    var kotlinOhosVersion: String = DEFAULT_KOTLIN_OHOS

    /** `${kuiklyCoreVersion}-${kotlinVersion}` e.g. `2.15.0-2.0.21` */
    fun getKuiklyVersion(): String = "$kuiklyCoreVersion-$kotlinVersion"

    /** `${kuiklyCoreVersion}-${kotlinOhosVersion}` e.g. `2.15.0-2.0.21-ohos` */
    fun getKuiklyOhosVersion(): String = "$kuiklyCoreVersion-$kotlinOhosVersion"

    fun applyGradleProperties(
        kotlinVersion: String? = null,
        kuiklyCoreVersion: String? = null,
        kotlinOhosVersion: String? = null,
    ) {
        if (!kotlinVersion.isNullOrBlank()) {
            this.kotlinVersion = kotlinVersion
        }
        if (!kuiklyCoreVersion.isNullOrBlank()) {
            this.kuiklyCoreVersion = kuiklyCoreVersion
        }
        if (!kotlinOhosVersion.isNullOrBlank()) {
            this.kotlinOhosVersion = kotlinOhosVersion
        }
    }
}

object BuildPlugin {
    val kuikly by lazy {
        "com.tencent.kuikly-open:core-gradle-plugin:${Version.getKuiklyVersion()}"
    }
}
