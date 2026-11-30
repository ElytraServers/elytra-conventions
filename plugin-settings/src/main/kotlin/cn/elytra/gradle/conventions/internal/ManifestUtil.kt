package cn.elytra.gradle.conventions.internal

import org.gradle.api.initialization.Settings

internal fun Settings.loadManifest(
	version: String,
	useCache: Boolean = true,
) = ManifestUtils.loadManifestV2(
	version = version,
	manifestDirectory = gradle.gradleUserHomeDir.resolve("elytra-conventions"),
	useCache = useCache,
)
