package cn.elytra.gradle.conventions

import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.provider.Provider

/**
 * Get the variant of the dependency with `dev` classifier.
 *
 * ```kotlin
 * dependencies {
 *   // prefer
 *   implementation(devVariant(mylibs.someLibrary))
 *   // instead of
 *   implementation(mylibs.someLibrary) { classifier = "dev" }
 * }
 * ```
 */
public fun DependencyHandler.devVariant(dependency: Provider<MinimalExternalModuleDependency>): Provider<MinimalExternalModuleDependency> =
	variantOf(dependency) {
		classifier("dev")
	}
