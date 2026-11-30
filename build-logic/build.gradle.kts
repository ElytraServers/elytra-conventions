plugins {
	`kotlin-dsl`
}

repositories {
	mavenCentral()
	gradlePluginPortal()
}

dependencies {
	fun NamedDomainObjectProvider<Configuration>.fromPlugin(dependency: Provider<PluginDependency>) {
		val plugin = dependency.get()
		val pluginId = plugin.pluginId
		val version = plugin.version
		this("$pluginId:$pluginId.gradle.plugin:$version")
	}

	val implementation = configurations.implementation
	implementation.fromPlugin(libs.plugins.gitVersion)
	implementation.fromPlugin(libs.plugins.mavenPublish)
}
