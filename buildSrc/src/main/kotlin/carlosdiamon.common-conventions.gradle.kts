plugins {
	`java-library`
}

repositories {
	mavenLocal()
	mavenCentral()
	maven("https://jitpack.io/")
	maven("https://repo.codemc.org/repository/maven-public/")
	maven("https://repo.revengenetwork.es/repository/libs/")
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