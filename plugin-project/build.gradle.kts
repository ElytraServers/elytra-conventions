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
	pluginId = "cn.elytra.gradle.conventions"
	implementationClass = "cn.elytra.gradle.conventions.ElytraConventionsPlugin"
}

myPublishing {
	artifactId = "elytra-conventions-project"
	pomName = "Elytra Conventions: Project"
}
