plugins {
	id("carlosdiamon.paper-conventions")
}

dependencies {
	compileOnlyApi(libs.annotation)
	api(libs.configurate)

	api(libs.scoreboard.api)
	runtimeOnly(libs.scoreboard.impl)

	implementation(libs.gson)

	implementation(libs.storage.api)

	implementation(platform("com.intellectualsites.bom:bom-newest:1.40"))
	compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Core")
	compileOnly("com.fastasyncworldedit:FastAsyncWorldEdit-Bukkit") { isTransitive = false }

	compileOnly(libs.miniplaceholders)
	compileOnly(libs.slf4j)
	compileOnly(libs.paper)
}