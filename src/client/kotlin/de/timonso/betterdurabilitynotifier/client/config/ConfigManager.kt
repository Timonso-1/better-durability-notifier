package de.timonso.betterdurabilitynotifier.client.config

import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

object ConfigManager {
    private val configPath: Path =
        FabricLoader.getInstance().configDir.resolve("betterdurabilitynotifier.json")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    var current: ModConfig = ModConfig()
        private set

    fun load() {
        if (configPath.exists()) {
            runCatching {
                current = gson.fromJson(configPath.readText(), ModConfig::class.java) ?: ModConfig()
                current.repair()
            }.onFailure {
                it.printStackTrace()
                current = ModConfig()
                runCatching {
                    Files.copy(
                        configPath,
                        configPath.resolveSibling("betterdurabilitynotifier.json.broken"),
                        StandardCopyOption.REPLACE_EXISTING,
                    )
                }.onFailure { error -> error.printStackTrace() }
            }
        }
        save()
    }

    fun save() {
        runCatching {
            Files.createDirectories(configPath.parent)
            configPath.writeText(gson.toJson(current))
        }.onFailure { it.printStackTrace() }
    }
}
