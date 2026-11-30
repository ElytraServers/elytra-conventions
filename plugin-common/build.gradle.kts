plugins {
	`java-library`
	kotlin("jvm")
	id("my-publishing")
}

repositories {
	mavenCentral()
}

dependencies {
	api(libs.gson)
}

kotlin {
	jvmToolchain(17)
	explicitApi()
}

tasks.javadoc.configure {
	// no "warning: no comment"
	@Suppress("SpellCheckingInspection")
	(options as StandardJavadocDocletOptions).addStringOption("Xdoclint:-missing", "-quiet")
}

myPublishing {
	artifactId = "gtnh-manifest-utils"
	pomName = "Elytra Conventions: Common"
}
