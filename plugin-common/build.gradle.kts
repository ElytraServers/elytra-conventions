plugins {
	`java-library`
	kotlin("jvm")
	alias(libs.plugins.mavenPublish)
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

mavenPublishing {
	coordinates("cn.elytra", "gtnh-manifest-utils", project.version.toString().removePrefix("v"))

	publishToMavenCentral(automaticRelease = true)
	signAllPublications()

	pom {
		name = "Elytra Conventions Plugins"
		description = "A convention Gradle plugin for GTNewHorizons specific region."
		inceptionYear = "2026"
		url = "https://github.com/ElytraServers/elytra-conventions"
		licenses {
			license {
				name = "MIT License"
				url = "https://github.com/ElytraServers/elytra-conventions/blob/master/LICENSE"
			}
		}
		developers {
			developer {
				id = "taskeren"
				name = "Taskeren"
				email = "r0yalist@outlook.com"
			}
		}
		scm {
			connection = "scm:git:git://github.com/ElytraServers/elytra-conventions.git"
			developerConnection = "scm:git:ssh://github.com/ElytraServers/elytra-conventions.git"
			url = "https://github.com/ElytraServers/elytra-conventions"
		}
	}
}
