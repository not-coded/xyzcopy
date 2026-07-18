import com.sun.imageio.plugins.jpeg.JPEG.vendor
import dev.kikugie.stonecutter.data.deserialization.SCList
import dev.kikugie.stonecutter.data.deserialization.SCPrimitive
import jdk.jfr.internal.JVM.exclude
import me.modmuss50.mpp.ReleaseType
import org.gradle.internal.impldep.org.jsoup.nodes.Entities

plugins {
    id("loom-plugin-chooser")
    alias(libs.plugins.mod.publish)
}

val modVersion = property("mod.version") as String
val modId = property("mod.id") as String
val mcCompat = property("mod.mc_compat") as String
val versionName = property("mod.version_name") as String
val clothSep = if (sc.current.version == "1.16.5") "-" else "_"

version = "$modVersion+$versionName-forge"
group = property("mod.group") as String
Entities.EscapeMode.base.archivesName = modId

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1"    -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5"  -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18"    -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17"    -> JavaVersion.VERSION_16
    else                           -> JavaVersion.VERSION_1_8
}

repositories {
    maven("https://maven.shedaniel.me/")
    maven("https://maven.minecraftforge.net/")
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    mappings(loom.officialMojangMappings())
    "forge"("net.minecraftforge:forge:${sc.current.version}-${property("deps.forge_loader")}")
    modImplementation("me.shedaniel.cloth:cloth-config-forge:${property("deps.cloth_config")}")
}

loom {
    forge {
        mixinConfig("xyzcopy.mixins.json")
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


tasks {
    processResources {
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        val props = mapOf("version" to modVersion, "minecraftVersion" to mcCompat, "javaVersion" to requiredJava.majorVersion, "cloth_config_separator" to clothSep)
        props.forEach { (k, v) -> inputs.property(k, v) }
        filesMatching("META-INF/mods.toml") { expand(props) }
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }
        exclude("fabric.mod.json", "META-INF/neoforge.mods.toml", "pack.mcmeta")
    }
    register<Copy>("buildAndCollect") {
        group = "build"
        from(named("remapJar"), named("remapSourcesJar"))
        into(rootProject.layout.buildDirectory.file("libs/$modVersion/forge"))
    }
}

val modrinthToken = providers.environmentVariable("MODRINTH_API_KEY")
    .orElse(providers.systemProperty("MODRINTH_API_KEY"))
val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    .orElse(providers.systemProperty("CURSEFORGE_TOKEN"))

val mcReleases = (sc.properties.raw("mod", "mc_releases") as SCList)
    .map { (it as SCPrimitive).content.toString() }

publishMods {
    file = tasks.named<AbstractArchiveTask>("remapJar").flatMap { it.archiveFile }
    type = ReleaseType.STABLE
    displayName = "Forge | $versionName [v$modVersion]"
    version = project.version.toString()
    changelog = rootProject.file("CHANGES.md").readText()
    modLoaders.add("forge")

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
