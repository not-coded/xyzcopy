import dev.kikugie.stonecutter.data.deserialization.SCList
import dev.kikugie.stonecutter.data.deserialization.SCPrimitive
import me.modmuss50.mpp.ReleaseType

plugins {
    id("loom-plugin-chooser")
    alias(libs.plugins.mod.publish)
}

val modVersion = property("mod.version") as String
val modId = property("mod.id") as String
val mcCompat = property("mod.mc_compat") as String
val versionName = property("mod.version_name") as String
val obfuscated = sc.current.version.startsWith("1.")
val keyBindingApi = if (sc.current.parsed >= "26.1") "fabric-key-mapping-api-v1" else "fabric-key-binding-api-v1"

version = "$modVersion+$versionName-fabric"
group = property("mod.group") as String
base.archivesName = modId

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1"    -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5"  -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18"    -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17"    -> JavaVersion.VERSION_16
    else                           -> JavaVersion.VERSION_1_8
}

repositories {
    maven("https://maven.shedaniel.me/")
    maven("https://maven.terraformersmc.com/releases/")
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    if (obfuscated) mappings(loom.officialMojangMappings())

    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    modImplementation("me.shedaniel.cloth:cloth-config-fabric:${property("deps.cloth_config")}")
    modImplementation("com.terraformersmc:modmenu:${property("deps.mod_menu")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
}

loom {
    runConfigs.all {
        generateRunConfig = true
        runDirectory = rootProject.layout.projectDirectory.dir("run")
    }
    decompilers {
        get("vineflower").apply { options.put("mark-corresponding-synthetics", "1") }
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
tasks.withType<JavaExec>().matching { it.name.startsWith("run") }.configureEach {
    javaLauncher = runLauncher
}

val mainJar = tasks.named(if (obfuscated) "remapJar" else "jar")
val srcJar = tasks.named(if (obfuscated) "remapSourcesJar" else "sourcesJar")

tasks {
    processResources {
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        val props = mapOf("version" to modVersion, "minecraftVersion" to mcCompat, "javaVersion" to requiredJava.majorVersion, "keyBindingApi" to keyBindingApi)
        props.forEach { (k, v) -> inputs.property(k, v) }
        filesMatching("fabric.mod.json") { expand(props) }
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }
        exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "pack.mcmeta")
    }
    register<Copy>("buildAndCollect") {
        group = "build"
        from(mainJar, srcJar)
        into(rootProject.layout.buildDirectory.file("libs/$modVersion/fabric"))
    }
}

val modrinthToken = providers.environmentVariable("MODRINTH_API_KEY")
    .orElse(providers.systemProperty("MODRINTH_API_KEY"))
val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    .orElse(providers.systemProperty("CURSEFORGE_TOKEN"))

val mcReleases = (sc.properties.raw("mod", "mc_releases") as SCList)
    .map { (it as SCPrimitive).content.toString() }

publishMods {
    file = tasks.named<AbstractArchiveTask>(if (obfuscated) "remapJar" else "jar")
        .flatMap { it.archiveFile }
    type = ReleaseType.STABLE
    displayName = "Fabric | $versionName [v$modVersion]"
    version = project.version.toString()
    changelog = "## [Fabric API](https://modrinth.com/mod/fabric-api) is required for Custom Keybinds!\n\n" +
        rootProject.file("CHANGES.md").readText()
    modLoaders.add("fabric")
    modLoaders.add("quilt")

    dryRun = !project.hasProperty("publishRelease")

    modrinth {
        accessToken = modrinthToken
        projectId = "w4Xqquyv"
        minecraftVersions.addAll(mcReleases)
        requires("cloth-config")
        optional("fabric-api")
        optional("modmenu")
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
        optional("fabric-api")
        optional("modmenu")
    }
}
