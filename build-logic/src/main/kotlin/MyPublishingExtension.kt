import org.gradle.api.provider.Property

abstract class MyPublishingExtension {
	/**
	 * The published artifact ID of the component.
	 */
	abstract val artifactId: Property<String>

	abstract val pomName: Property<String>

	abstract val pomDesc: Property<String>
}
