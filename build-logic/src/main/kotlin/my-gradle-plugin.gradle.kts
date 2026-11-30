val extension = project.extensions.create<MyGradlePluginExtension>("myGradlePlugin")

project.afterEvaluate {
	val pluginId = extension.pluginId.orNull ?: return@afterEvaluate System.err.println("Missing pluginId")
	val pluginImplClass =
		extension.implementationClass.orNull ?: return@afterEvaluate System.err.println("Missing implementationClass")
	configure<GradlePluginDevelopmentExtension> {
		plugins {
			create("main") {
				id = pluginId
				implementationClass = pluginImplClass
				displayName = "Elytra Conventions"
				description = "A convention plugin for GTNewHorizons specific region."
				tags = listOf("Minecraft")
			}
		}

		website = "https://github.com/ElytraServers/elytra-conventions"
		vcsUrl = "https://github.com/ElytraServers/elytra-conventions"
	}
}
