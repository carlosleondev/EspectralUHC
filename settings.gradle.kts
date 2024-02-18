rootProject.name = "EspectralUHC"

val subprojectNames = listOf("api", "plugin")
subprojectNames.forEach { includePrefixed(it) }

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

fun includePrefixed(name: String) {
	val kebabName = name.replace(":", "-")
	val path = name.replace(":", "/")
	val baseName = "${rootProject.name}-$kebabName"

	include(baseName)
	project(":$baseName").projectDir = file(path)
}
include("storage")
