plugins {
	`java-library`
}

repositories {
	mavenCentral()
	mavenLocal()
	maven("https://jitpack.io/")
	maven("https://repo.codemc.org/repository/maven-public/")
}

tasks {
	java {
		toolchain {
			languageVersion.set(JavaLanguageVersion.of(21))
		}
	}

	compileJava {
		options.compilerArgs.add("-parameters")
	}
}