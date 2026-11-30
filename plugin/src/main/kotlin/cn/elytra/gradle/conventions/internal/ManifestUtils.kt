package cn.elytra.gradle.conventions.internal

import cn.elytra.gradle.conventions.Manifest
import cn.elytra.gradle.conventions.internal.ManifestUtils.FORCE_REFRESH_VERSIONS
import cn.elytra.gradle.conventions.internal.Util.getOrThrow
import cn.elytra.gradle.conventions.internal.Util.suppressException
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import java.io.File
import java.io.FileNotFoundException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

internal object ManifestUtils {
	private const val MANIFEST_URL_TEMPLATE =
		"https://raw.githubusercontent.com/GTNewHorizons/DreamAssemblerXXL/refs/heads/master/releases/manifests/%s.json"
	private const val GITHUB_REPO_CONTENT_API =
		"https://api.github.com/repos/%s/%s/contents/%s" // owner, repo, path
	private const val GTNH_OWNER = "GTNewHorizons"
	private const val MANIFEST_REPO = "DreamAssemblerXXL"
	private const val MANIFEST_DIR_PATH = "releases/manifests"

	private val FORCE_REFRESH_VERSIONS = mutableListOf("daily", "nightly", "experimental")

	private val httpClient = HttpClient.newBuilder().build()
	private val gson = GsonBuilder().setPrettyPrinting().create()

	private fun loadManifestFromGithub(manifestVersion: String): Result<Manifest> =
		runCatching {
			val url = MANIFEST_URL_TEMPLATE.format(manifestVersion)
			val request = HttpRequest.newBuilder(URI(url)).build()
			val response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream())
			gson.fromJson(response.body().bufferedReader(), Manifest::class.java)
		}

	private fun getManifestCacheFile(
		project: Project,
		manifestVersion: String,
	): File =
		project.layout.buildDirectory
			.dir("elytra_conventions")
			.get()
			.file("$manifestVersion.json")
			.asFile

	private fun loadManifestFromCache(
		project: Project,
		manifestVersion: String,
	): Result<Manifest> =
		runCatching {
			val file = getManifestCacheFile(project, manifestVersion)
			if (!file.exists()) {
				throw FileNotFoundException("Manifest file wasn't found")
			}

			gson.fromJson(file.bufferedReader(Charsets.UTF_8), Manifest::class.java)
		}

	private fun tryRemoveManifestCache(
		project: Project,
		manifestVersion: String,
	) = suppressException {
		getManifestCacheFile(project, manifestVersion).delete()
	}

	private fun trySaveManifestCache(
		project: Project,
		manifestVersion: String,
		manifest: Manifest,
	) = suppressException {
		val file = getManifestCacheFile(project, manifestVersion)
		file.parentFile.mkdirs()
		file.createNewFile()
		file.writeText(gson.toJson(manifest))
	}

	/**
	 * Load the [Manifest].
	 *
	 * If [allowFromCaching] is true, and the caching exists, the cached JSON is parsed.
	 * Otherwise, it is loaded from Github.
	 */
	internal fun getManifestInternal(
		project: Project,
		manifestVersion: String,
		allowFromCaching: Boolean,
	): Manifest {
		if (allowFromCaching) {
			val fromCache = loadManifestFromCache(project, manifestVersion)
			if (fromCache.isSuccess) {
				return fromCache.getOrThrow()
			} else {
				tryRemoveManifestCache(project, manifestVersion)
			}
		}

		val manifest =
			loadManifestFromGithub(manifestVersion)
				.getOrThrow { IllegalStateException("Failed to load the manifest from Github", it) }
		trySaveManifestCache(project, manifestVersion, manifest)
		return manifest
	}

	/**
	 * Load the [Manifest] with smart caching strategy.
	 *
	 * If [allowFromCaching] is true, and the caching exists, the cached JSON is parsed,
	 * except the ones in [FORCE_REFRESH_VERSIONS].
	 * Otherwise, it is loaded from Github.
	 */
	internal fun getManifest(
		project: Project,
		manifestVersion: String,
		allowFromCaching: Boolean = true,
	): Manifest {
		val allowFromCaching = allowFromCaching && manifestVersion !in FORCE_REFRESH_VERSIONS
		return getManifestInternal(project, manifestVersion, allowFromCaching)
	}

	/**
	 * Extract the mod version info to a map keyed by the mod name.
	 */
	internal fun extractManifestToMap(manifest: Manifest): Map<String, String> =
		sequenceOf(manifest.github_mods, manifest.external_mods)
			.flatMap { it.entries }
			.associate { (name, mod) -> name to mod.version }

	// Manifest File Name -> Manifest File URL
	private fun listManifestsFromGithub(): Result<Map<String, String>> =
		runCatching {
			val url = GITHUB_REPO_CONTENT_API.format(GTNH_OWNER, MANIFEST_REPO, MANIFEST_DIR_PATH)
			val request = HttpRequest.newBuilder(URI(url)).build()
			val response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream())
			// without an API key, it can be possible to reach the rate limit. (403)
			if (response.statusCode() != 200) error("Unable to get the Manifest from GitHub with code ${response.statusCode()}")
			val arr = gson.fromJson(response.body().bufferedReader(Charsets.UTF_8), JsonArray::class.java)
			arr
				.map { it as JsonObject }
				.associate { it["name"].asString to it["html_url"].asString }
				.filter { (filename, _) -> filename.endsWith(".json") }
		}

	internal fun listManifests(): Map<String, String> =
		listManifestsFromGithub()
			.getOrThrow { IllegalStateException("Failed to load the manifest from Github", it) }

	internal fun loadManifestV2(
		version: String,
		manifestDirectory: File,
		useCache: Boolean = true,
	): Manifest {
		val canUseCache = useCache && version !in FORCE_REFRESH_VERSIONS
		// from caches
		if (canUseCache) {
			val path = manifestDirectory.resolve("$version.json")
			try {
				return gson.fromJson(path.bufferedReader(Charsets.UTF_8), Manifest::class.java)
			} catch (readException: Exception) {
				// it's ok, we can accept this failure.
				try {
					if (path.exists()) path.delete()
				} catch (deleteException: Exception) {
					// well, in this case, we throw it up.
					deleteException.addSuppressed(readException)
					throw deleteException
				}
			}
		}
		// from online
		return loadManifestFromGithub(version).getOrThrow {
			IllegalStateException("Failed to load the manifest from Github", it)
		}
	}
}

internal fun Project.loadManifest(
	version: String,
	useCache: Boolean = true,
) = ManifestUtils.loadManifestV2(
	version = version,
	manifestDirectory =
		layout.buildDirectory
			.dir("elytra_conventions")
			.get()
			.asFile,
	useCache = useCache,
)

internal fun Settings.loadManifest(
	version: String,
	useCache: Boolean = true,
) = ManifestUtils.loadManifestV2(
	version = version,
	manifestDirectory = gradle.gradleUserHomeDir.resolve("elytra-conventions"),
	useCache = useCache,
)
