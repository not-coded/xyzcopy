import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.extra

// loom.platform must be set before the Loom plugin applies (the only reliably-early
// point); 26.x is unobfuscated so it uses loom-no-remap with mod* configs recreated.
open class LoomPluginChooser : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val loader = name.substringAfterLast('-')
        if (loader != "fabric") extra.set("loom.platform", loader)

        val obfuscated = name.substringBefore('-').startsWith("1.")
        if (obfuscated) {
            plugins.apply("dev.architectury.loom")
        } else {
            plugins.apply("dev.architectury.loom-no-remap")
            for (cfg in listOf("api", "implementation", "compileOnly", "runtimeOnly", "localRuntime")) {
                val loomified = "mod" + cfg.replaceFirstChar(Char::uppercaseChar)
                val new = configurations.create(loomified)
                configurations.named(cfg) { extendsFrom(new) }
            }
            configurations.register("mappings") {
                isCanBeResolved = false
                isCanBeConsumed = false
            }
        }
    }
}
