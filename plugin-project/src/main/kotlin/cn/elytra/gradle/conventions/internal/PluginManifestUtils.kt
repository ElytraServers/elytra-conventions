package cn.elytra.gradle.conventions.internal

import cn.elytra.gradle.conventions.Manifest
import org.gradle.api.Project
import java.io.File

internal object PluginManifestUtils {
	private fun getManifestCacheFile(
		project: Project,
		manifestVersion: String,
	): File =
		project.layout.buildDirectory
			.dir("elytra_conventions")
			.get()
			.file("$manifestVersion.json")
			.asFile

	fun getManifest(
		project: Project,
		manifestVersion: String,
		allowCaching: Boolean = true,
	): Manifest {
		val allowCaching = allowCaching && manifestVersion !in ManifestUtils.FORCE_REFRESH_VERSIONS

		val cacheFile = getManifestCacheFile(project, manifestVersion)
		if (allowCaching) {
			if (cacheFile.exists()) {
				try {
					return ManifestUtils.gson.fromJson(cacheFile.bufferedReader(Charsets.UTF_8), Manifest::class.java)
				} catch (_: Exception) {
					// failed to read the cache, probably a malformed file.
					// try to delete it before continue.
					try {
						cacheFile.delete()
					} catch (_: Exception) {
					}
				}
			}
		}

		val fromGitHub = ManifestUtils.loadManifestFromGitHub(manifestVersion)
		return fromGitHub
			.getOrElse { throw IllegalStateException("Failed to load the manifest from GitHub", it) }
			.also { manifest ->
				// prepare the file
				cacheFile.parentFile.mkdir()
				if (!cacheFile.exists()) cacheFile.createNewFile()
				// write the cache
				ManifestUtils.gson.toJson(manifest, cacheFile.bufferedWriter(Charsets.UTF_8))
			}
	}
}
