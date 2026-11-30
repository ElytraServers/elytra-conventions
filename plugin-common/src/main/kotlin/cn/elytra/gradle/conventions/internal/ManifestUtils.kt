package cn.elytra.gradle.conventions.internal

import cn.elytra.gradle.conventions.Manifest
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

public object ManifestUtils {
	public const val MANIFEST_URL_TEMPLATE: String =
		"https://raw.githubusercontent.com/GTNewHorizons/DreamAssemblerXXL/refs/heads/master/releases/manifests/%s.json"
	public const val GITHUB_REPO_CONTENT_API: String =
		"https://api.github.com/repos/%s/%s/contents/%s" // owner, repo, path
	public const val GTNH_OWNER: String = "GTNewHorizons"
	public const val MANIFEST_REPO: String = "DreamAssemblerXXL"
	public const val MANIFEST_DIR_PATH: String = "releases/manifests"

	public val FORCE_REFRESH_VERSIONS: List<String>
		field = mutableListOf("daily", "nightly", "experimental")

	public val gson: Gson = GsonBuilder().setPrettyPrinting().create()
	private val httpClient = HttpClient.newBuilder().build()

	public fun loadManifestFromGitHub(manifestVersion: String): Result<Manifest> =
		runCatching {
			val url = MANIFEST_URL_TEMPLATE.format(manifestVersion)
			val request = HttpRequest.newBuilder(URI(url)).build()
			val response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream())
			// without an API key, it can be possible to reach the rate limit. (403)
			if (response.statusCode() != 200) error("Unable to get the Manifest from GitHub with code ${response.statusCode()}")
			gson.fromJson(response.body().bufferedReader(Charsets.UTF_8), Manifest::class.java)
		}

	public fun extractManifestToMap(manifest: Manifest): Map<String, String> =
		sequenceOf(manifest.github_mods, manifest.external_mods)
			.flatMap { it.entries }
			.associate { (name, mod) -> name to mod.version }

	public fun listManifestsFromGitHub(): Result<Map<String, String>> =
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

	public fun loadManifestV2(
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
		return loadManifestFromGitHub(version).getOrElse {
			throw IllegalStateException("Failed to load the manifest from GitHub", it)
		}
	}
}
