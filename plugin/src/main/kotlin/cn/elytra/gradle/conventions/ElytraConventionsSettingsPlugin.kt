package cn.elytra.gradle.conventions

import cn.elytra.gradle.conventions.extension.ElytraSettingsExtension
import cn.elytra.gradle.conventions.internal.ManifestUtils
import cn.elytra.gradle.conventions.internal.Util
import cn.elytra.gradle.conventions.internal.loadManifest
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.api.initialization.dsl.VersionCatalogBuilder
import org.gradle.api.logging.Logging
import org.jetbrains.annotations.ApiStatus

@ApiStatus.AvailableSince("1.2.0")
public class ElytraConventionsSettingsPlugin : Plugin<Settings> {
	override fun apply(settings: Settings) {
		val logger = Logging.getLogger(ElytraConventionsSettingsPlugin::class.java)
		// load extension to grab the version
		val elytra = settings.extensions.create("elytra", ElytraSettingsExtension::class.java)

		// verbose: the catalog name -> the catalog contained alias names and versions
		val exported = mutableMapOf<String, Map<String, String>>()
		settings.gradle.settingsEvaluated {
			// run the logic later, so that the values can be loaded correctly.
			settings.dependencyResolutionManagement {
				versionCatalogs {
					elytra.versionCatalogs.forEach { versionCatalog ->
						val name = versionCatalog.name
						val version = versionCatalog.version.get()
						val useCache = versionCatalog.useCache.convention(true).get()
						logger.debug("Initializing version catalog {} ({})", name, version)

						try {
							val manifest = settings.loadManifest(version, useCache)
							val exportedVersion = mutableMapOf<String, String>()
							create(name) { buildVersionCatalog(manifest, exportedVersion) }
							// verbose
							exported[name] = exportedVersion
						} catch (e: Exception) {
							logger.error("Failed to initialize version catalog {} ({})", name, version, e)
						}
					}
				}
			}
		}

		// verbose
		@Suppress("UnstableApiUsage")
		val buildDir = settings.layout.rootDirectory.dir("build/elytra")
		exported.forEach { (name, data) ->
			// prepare the file
			val output = buildDir.file("catalog-$name.json")
			val outputFile = output.asFile
			outputFile.parentFile.mkdirs()
			if (!outputFile.exists()) outputFile.createNewFile()
			// write the file with contained alias and versions
			val exportedText = data.entries.joinToString("\n") { (aliasName, version) -> "$aliasName\t$version" }
			outputFile.writeText(exportedText)
		}
	}

	private fun VersionCatalogBuilder.buildVersionCatalog(
		manifest: Manifest,
		exportedVersions: MutableMap<String, String>,
	) {
		ManifestUtils
			.extractManifestToMap(manifest)
			.forEach { (name, version) ->
				val aliasName = Util.intoCamelCase(name)
				version(aliasName, version)
				if (name in manifest.github_mods) {
					library(aliasName, GTNH_GROUP, name).versionRef(aliasName)
					// verbose: the alias name (camel-cased name and the version)
					exportedVersions[aliasName] = version
				}
			}
	}

	private companion object {
		private const val GTNH_GROUP = "com.github.GTNewHorizons"
	}
}
