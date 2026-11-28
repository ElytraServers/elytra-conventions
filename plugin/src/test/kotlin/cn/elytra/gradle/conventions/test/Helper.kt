package cn.elytra.gradle.conventions.test

import cn.elytra.gradle.conventions.internal.ManifestUtils
import java.nio.charset.Charset
import java.nio.file.Path
import kotlin.io.path.writeText

object Helper

private fun getManifests(): List<String> = ManifestUtils.listManifests().keys.map { it.removeSuffix(".json") }

/**
 * Get the latest prerelease version and the latest 2 release version.
 */
internal fun getTestManifestVersions(): List<String> {
	val releases = mutableListOf<Version>()
	val prereleases = mutableListOf<Version>()

	getManifests().forEach { versionString ->
		val v = Version(versionString)
		if (v.type != null) {
			prereleases += v
		} else {
			releases += v
		}
	}
	releases.sortDescending()
	prereleases.sortDescending()

	return (prereleases.take(1) + releases.take(2)).map { it.rawVersion!! }
}

@JvmOverloads
internal inline fun writeTextFromClasspath(
	p: Path,
	cp: String,
	textTransform: (String) -> String = { it },
	charset: Charset = Charsets.UTF_8,
) = (Helper::class.java.classLoader.getResourceAsStream(cp) ?: error("Classpath $cp not found")).use { inputStream ->
	inputStream.bufferedReader(charset).use { reader ->
		val s = textTransform(reader.readText())
		p.writeText(s)
	}
}
