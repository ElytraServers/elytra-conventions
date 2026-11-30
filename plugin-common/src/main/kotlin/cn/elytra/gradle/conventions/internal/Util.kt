package cn.elytra.gradle.conventions.internal

public object Util {
	private val regex1 = Regex("([a-z])([A-Z])")
	private val regex2 = Regex("([A-Z])([A-Z][a-z])")
	private val regex3 = Regex("[^a-zA-Z0-9]+")
	private val regex4 = Regex("\\s+")

	public fun intoCamelCase(s: String): String {
		val p =
			s
				.replace(regex1, "$1 $2") // insert blank into a lowercase-uppercase group (abAbc -> ab Abc)
				.replace(regex2, "$1 $2") // insert blank into uppercases-uppercase group (ABCDef -> ABC Def)
				.replace(regex3, " ") // replace non-alphabet non-numeric character to blanks
				.trim()
				.split(regex4) // split by blanks
				.filterTo(mutableListOf()) { it.isNotBlank() }
		if (p.isEmpty()) return ""
		return p.removeFirst().lowercase() +
			p.joinToString("") { s -> s.lowercase().replaceFirstChar { c -> c.uppercase() } }
	}
}
