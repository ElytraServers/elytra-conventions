package cn.elytra.gradle.conventions.test

import java.util.Comparator.comparingInt

internal data class Version(
	val major: Int,
	val minor: Int,
	val patch: Int,
	val type: String? = null,
	val typeVersion: Int? = null,
	val shouldFlushCache: Boolean = false,
	val rawVersion: String? = null,
) : Comparable<Version> {
	companion object {
		// A version is released under this path:
		// - a beta version           like v1.1.4-beta-514
		// - a release candidate (rc) like v1.1.4-rc-514
		// - a release                like v1.1.4
		private fun typeToOrdinal(s: String?): Int =
			when (s) {
				"beta" -> 1
				"RC" -> 2
				null -> 999
				else -> error("Unexpected type: $s")
			}

		val comparator: java.util.Comparator<Version> =
			comparingInt<Version> { it.major }
				.thenComparingInt { it.minor }
				.thenComparingInt { it.patch }
				.thenComparingInt { typeToOrdinal(it.type) }
				.thenComparingInt {
					it.typeVersion ?: 0 // unexpected a version with type but not type version
				}
	}

	override fun compareTo(other: Version): Int = comparator.compare(this, other)
}

private val FixedVersion =
	buildMap {
		put("daily", Version(0, 0, 0, null, null, true, rawVersion = "daily"))
		put("previous_daily", Version(0, 0, 0, null, null, true, rawVersion = "previous_daily"))
		put("experimental", Version(0, 0, 0, null, null, true, rawVersion = "experimental"))
		put("previous_experimental", Version(0, 0, 0, null, null, true, rawVersion = "previous_experimental"))
	}
private val Pattern = Regex("""^(?<major>\d+).(?<minor>\d+).(?<patch>\d+)(?:-(?<type>beta|RC)-(?<typeVersion>\d+))?$""")

internal fun Version(s: String): Version {
	// specially handled versions
	val fixed = FixedVersion[s]
	if (fixed != null) return fixed

	// try to match
	val result = Pattern.matchEntire(s) ?: error("Invalid input version: $s")
	val group = result.groups

	val major = group["major"]!!.value.toInt()
	val minor = group["minor"]!!.value.toInt()
	val patch = group["patch"]!!.value.toInt()

	val type = group["type"]?.value
	val typeVersion = group["typeVersion"]?.value?.toInt()

	return Version(major, minor, patch, type, typeVersion, rawVersion = s)
}
