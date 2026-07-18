plugins {
    id("dev.kikugie.stonecutter")
    alias(libs.plugins.architectury.loom).apply(false)
    alias(libs.plugins.architectury.loom.no.remap).apply(false)
}

stonecutter active file(".sc_active_version")

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties {
        tags(version, loader)
    }

    constants {
        match(loader, "fabric", "forge", "neoforge")
    }
}

// there is no chiseledBuild task anymore
tasks.register("chiseledBuild") {
    group = "project"
    dependsOn(stonecutter.tasks.named("buildAndCollect").map { it.values })
}

// Runs as a Dry run unless -PpublishRelease is specified
tasks.register("chiseledPublish") {
    group = "publishing"
    dependsOn(stonecutter.tasks.named("publishMods").map { it.values })
}
