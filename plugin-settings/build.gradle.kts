plugins {
	`kotlin-dsl`
	id("my-gradle-plugin")
	id("my-publishing")
}

repositories {
	mavenCentral()
}

dependencies {
	implementation(gradleApi())
	implementation(projects.pluginCommon)
}

kotlin {
	jvmToolchain(17)
	explicitApi()
}

myGradlePlugin {
	pluginId = "cn.elytra.gradle.conventions.settings"
	implementationClass = "cn.elytra.gradle.conventions.ElytraConventionsSettingsPlugin"
}

myPublishing {
	artifactId = "elytra-conventions-settings"
	pomName = "Elytra Conventions: Settings"
}
