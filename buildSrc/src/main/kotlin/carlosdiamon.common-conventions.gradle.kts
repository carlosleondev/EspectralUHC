plugins {
	`java-library`
}

repositories {
	mavenCentral()
	maven("https://jitpack.io/")
	maven("https://repo.codemc.org/repository/maven-public/")
}

tasks {
	java {
		toolchain.languageVersion = JavaLanguageVersion.of(21)
	}

	compileJava {
		options.compilerArgs.add("-parameters")
		options.release = 21
	}
}