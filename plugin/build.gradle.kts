import net.minecrell.pluginyml.bukkit.BukkitPluginDescription
import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
	id("carlosdiamon.paper-conventions")
	alias(libs.plugins.shadow)
	alias(libs.plugins.paperdev)
	alias(libs.plugins.pluginyml)
}

paper {
	name = "EspectralUHC"
	author = "Carlosdiamon"
	description = "Private uhc plugin for Espectral."
	version = project.version.toString()
	website = "https://github.com/carlosdiamon"
	main = "${rootProject.group}.Core"
	load = BukkitPluginDescription.PluginLoadOrder.POSTWORLD
	apiVersion = "1.20"
	foliaSupported = false
	serverDependencies {
		register("Chunky") {
			required = false
		}
		register("FastAsyncWorldEdit") {
			required = true
			joinClasspath = true
			load = PaperPluginDescription.RelativeLoadOrder.BEFORE
		}
		register("MiniPlaceholders") {
			required = true
			joinClasspath = true
			load = PaperPluginDescription.RelativeLoadOrder.BEFORE
		}
		register("PlaceholderAPI") {
			required = false
			joinClasspath = true
			load = PaperPluginDescription.RelativeLoadOrder.OMIT
		}
		register("SkinsRestorer") {
			required = false
			joinClasspath = true
			load = PaperPluginDescription.RelativeLoadOrder.OMIT
		}
	}
}

tasks {
	shadowJar {
		archiveBaseName.set(rootProject.name)
		archiveVersion.set("${project.version}")
		archiveClassifier.set("")

		val path = "io.github.carlosdiamon.libs"
		relocate("me.fixeddev.commandflow", "$path.commandflow")
		relocate("dev.triumphteam.gui", "$path.gui")
		relocate("team.unnamed.inject", "$path.inject")
		relocate("com.google.gson", "$path.gson")
	}

	assemble {
		dependsOn(reobfJar)
	}

}

dependencies {
	paperweight.paperDevBundle("1.20.4-R0.1-SNAPSHOT")
	implementation(projects.espectralUHCApi)
	compileOnlyApi(libs.paper)
	compileOnly(libs.placeholderapi) // expansion
	compileOnly(libs.skinrestorer)

	implementation(libs.gson)

	implementation(libs.storage.codec)
	implementation(libs.storage.gson)

	runtimeOnly(libs.scoreboard.impl)
	runtimeOnly(libs.scoreboard.packet)

	api(libs.commandflow)

	// TODO: Mejorar implementación
	implementation(platform("com.intellectualsites.bom:bom-newest:1.40"))
	compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Core")
	compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Bukkit") { isTransitive = false }

	implementation(libs.inject)
	implementation(libs.gui)
	implementation(libs.cache)

}