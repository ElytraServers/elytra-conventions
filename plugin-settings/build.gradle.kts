plugins {
	`kotlin-dsl`
	alias(libs.plugins.mavenPublish)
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

gradlePlugin {
	plugins {
		create("settings") {
			id = "cn.elytra.gradle.conventions.settings"
			implementationClass = "cn.elytra.gradle.conventions.ElytraConventionsSettingsPlugin"
			displayName = "Elytra Conventions"
			description = "Nothing, just a conventions."
			tags = listOf("Minecraft")
		}
	}

	website = "https://github.com/ElytraServers/elytra-conventions"
	vcsUrl = "https://github.com/ElytraServers/elytra-conventions"
}

mavenPublishing {
	coordinates("cn.elytra", "elytra-conventions", project.version.toString().removePrefix("v"))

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
