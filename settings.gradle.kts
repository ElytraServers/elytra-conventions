rootProject.name = "elytra-conventions"

pluginManagement {
	includeBuild("build-logic")
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include("plugin-common", "plugin-project", "plugin-settings")
