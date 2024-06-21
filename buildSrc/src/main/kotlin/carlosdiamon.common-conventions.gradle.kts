plugins {
	`java-library`
}

repositories {
	mavenLocal()
	mavenCentral()
	maven("https://jitpack.io/")
	maven("https://repo.codemc.org/repository/maven-public/")
}

tasks {
	java {
		toolchain {
			languageVersion.set(JavaLanguageVersion.of(17))
		}
	}

	compileJava {
		options.compilerArgs.add("-parameters")
	}
}