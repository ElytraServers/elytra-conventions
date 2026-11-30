import org.gradle.api.provider.Property

interface MyGradlePluginExtension {
	val pluginId: Property<String>
	val implementationClass: Property<String>
}
