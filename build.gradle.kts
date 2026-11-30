plugins {
	alias(libs.plugins.gitVersion)

	// Use embeddedKotlinVersion to align with the Gradle.
	kotlin("jvm") version embeddedKotlinVersion apply false
	alias(libs.plugins.mavenPublish) apply false
}

tasks.wrapper {
	distributionType = Wrapper.DistributionType.ALL
}

@Suppress("UNCHECKED_CAST")
val gitVersion = extra.get("gitVersion") as groovy.lang.Closure<String>

try {
	version = gitVersion()
} catch (e: Exception) {
	System.err.println("Unable to retrieve version from Git")
	e.printStackTrace(System.err)
	version = "99.99.99-error"
}

allprojects {
	group = "cn.elytra"
	version = rootProject.version
}
