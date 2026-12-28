plugins {
	id("net.fabricmc.fabric-loom-remap")
	`maven-publish`
}

repositories {
	maven ("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
    mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	modImplementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
	// Geckolib
	modImplementation("software.bernie.geckolib:geckolib-fabric-${providers.gradleProperty("minecraft_version").get()}:${providers.gradleProperty("geckolib_version").get()}")
}

tasks.processResources {
	val replaceProperties = mapOf(
		"mod_id" to providers.gradleProperty("mod_id").get(),
		"mod_version" to providers.gradleProperty("mod_version").get(),
		"mod_name" to providers.gradleProperty("mod_name").get(),
		"mod_description" to providers.gradleProperty("mod_description").get(),
		"mod_authors" to providers.gradleProperty("mod_authors").get(),
		"mod_license" to providers.gradleProperty("mod_license").get(),
		"loader_version" to providers.gradleProperty("loader_version").get(),
		"minecraft_version" to providers.gradleProperty("minecraft_version").get(),
		"geckolib_version" to providers.gradleProperty("geckolib_version").get()
	)

	inputs.properties(replaceProperties)

	filesMatching("fabric.mod.json") {
		expand(replaceProperties)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 17
}

java {
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

loom {
	runs {
		named("client") {
			vmArgs("-Dgeckolib.disable_examples=true")
		}
	}
}

tasks.withType<net.fabricmc.loom.task.RunGameTask>().configureEach {
	javaLauncher.set(javaToolchains.launcherFor {
		languageVersion.set(JavaLanguageVersion.of(17))
	})
}

// configure the maven publication
/*publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}*/
