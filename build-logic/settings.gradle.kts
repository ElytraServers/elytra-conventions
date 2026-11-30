dependencyResolutionManagement {
	versionCatalogs {
		// Use the outer version catalogs
		create("libs") {
			from(files("../gradle/libs.versions.toml"))
		}
	}
}
