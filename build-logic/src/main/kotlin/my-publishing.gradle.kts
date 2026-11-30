import com.vanniktech.maven.publish.MavenPublishBaseExtension
import groovy.lang.Closure

plugins {
	id("com.palantir.git-version")
	id("com.vanniktech.maven.publish")
}

@Suppress("UNCHECKED_CAST")
val gitVersion = extra.get("gitVersion") as Closure<String>

try {
	version = gitVersion()
} catch (e: Exception) {
	System.err.println("Unable to retrieve git version")
	e.printStackTrace(System.err)
	version = "99.99.99-error"
}

val extension = project.extensions.create<MyPublishingExtension>("myPublishing")
extension.pomName.convention("Elytra Conventions: ${project.name}")
extension.pomDesc.convention("A convention Gradle plugin for GTNewHorizons specific region.")

// Run `mavenPublishing` in afterEvaluate to gather the set values instead of predefined convention values.
afterEvaluate {
	configure<MavenPublishBaseExtension> {
		val artifactId =
			if (extension.artifactId.isPresent) {
				extension.artifactId.get()
			} else {
				System.err.println("No artifactId specified for $project, using default value \"${project.name}\"!")
				project.name
			}
		coordinates("cn.elytra", artifactId, project.version.toString().removePrefix("v"))

		publishToMavenCentral(automaticRelease = true)
		signAllPublications()

		pom {
			name = extension.pomName
			description = extension.pomDesc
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
}
