import dev.kikugie.stonecutter.data.deserialization.SCList
import dev.kikugie.stonecutter.data.deserialization.SCPrimitive
import me.modmuss50.mpp.ReleaseType

plugins {
    alias(libs.plugins.neoforge.moddev)
    id("neoforge-mutex")
    alias(libs.plugins.mod.publish)
}

val modVersion = property("mod.version") as String
val modId = property("mod.id") as String
val mcCompat = property("mod.mc_compat") as String
val versionName = property("mod.version_name") as String

version = "$modVersion+$versionName-neoforge"
group = property("mod.group") as String
base.archivesName = modId

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1"    -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5"  -> JavaVersion.VERSION_21
    else                           -> JavaVersion.VERSION_17
}

repositories {
    maven("https://maven.shedaniel.me/")
}

dependencies {
    implementation("me.shedaniel.cloth:cloth-config-neoforge:${property("deps.cloth_config")}")
}

neoForge {
    version = property("deps.neo_loader") as String

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("client") { gameDirectory = rootProject.file("run"); client() }
    }
}

java {
    withSourcesJar()
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = requiredJava.majorVersion.toInt()
}

val runLauncher = extensions.getByType<JavaToolchainService>().launcherFor {
    languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    vendor = JvmVendorSpec.ADOPTIUM
}
// older versions dont like being ran with java 25
tasks.withType<JavaExec>().matching { it.name.startsWith("run") }.configureEach {
    javaLauncher = runLauncher
}

val java25 = extensions.getByType<JavaToolchainService>().launcherFor {
    languageVersion = JavaLanguageVersion.of(25)
    vendor = JvmVendorSpec.ADOPTIUM
}
tasks.withType<net.neoforged.nfrtgradle.CreateMinecraftArtifacts>().configureEach {
    toolsJavaExecutable = java25.map { it.executablePath.asFile.absolutePath }
}


tasks {
    processResources {
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        val props = mapOf(
            "version" to modVersion,
            "minecraftVersion" to mcCompat,
            "javaVersion" to requiredJava.majorVersion,
            "cloth_config_separator" to "_"
        )
        props.forEach { (k, v) -> inputs.property(k, v) }
        filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }
        exclude("fabric.mod.json", "META-INF/mods.toml")
    }

    named("createMinecraftArtifacts") { dependsOn("stonecutterGenerate") }

    register<Copy>("buildAndCollect") {
        group = "build"
        from(named<Jar>("jar").flatMap { it.archiveFile }, named<Jar>("sourcesJar").flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/$modVersion/neoforge"))
    }
}

val modrinthToken = providers.environmentVariable("MODRINTH_API_KEY")
    .orElse(providers.systemProperty("MODRINTH_API_KEY"))
val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    .orElse(providers.systemProperty("CURSEFORGE_TOKEN"))

val mcReleases = (sc.properties.raw("mod", "mc_releases") as SCList)
    .map { (it as SCPrimitive).content.toString() }

publishMods {
    file = tasks.named<AbstractArchiveTask>("jar").flatMap { it.archiveFile }
    type = ReleaseType.STABLE
    displayName = "NeoForge | $versionName [v$modVersion]"
    version = project.version.toString()
    changelog = rootProject.file("CHANGES.md").readText()
    modLoaders.add("neoforge")

    dryRun = !project.hasProperty("publishRelease")

    modrinth {
        accessToken = modrinthToken
        projectId = "w4Xqquyv"
        minecraftVersions.addAll(mcReleases)
        requires("cloth-config")
    }

    curseforge {
        accessToken = curseforgeToken
        projectId = "1421731"
        minecraftVersions.addAll(mcReleases)
        javaVersions.add(requiredJava)
        client = true
        server = false
        changelogType = "markdown"
        requires("cloth-config")
    }
}
