package com.example.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class CampusStore(context: Context) {
    private val file = File(context.filesDir, "cambuzz_state.json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    fun load(): CampusState {
        if (!file.exists()) {
            val seed = SeedData.initialCampusState()
            save(seed)
            return seed
        }
        return try {
            val raw = file.readText()
            json.decodeFromString<CampusState>(raw)
        } catch (_: Exception) {
            val seed = SeedData.initialCampusState()
            save(seed)
            seed
        }
    }

    fun save(state: CampusState) {
        try {
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(json.encodeToString(state))
            if (!temp.renameTo(file)) {
                file.writeText(json.encodeToString(state))
                temp.delete()
            }
        } catch (_: Exception) {
            // Keep running cleanly in memory if disk write fails.
        }
    }

    fun reset(): CampusState {
        val seed = SeedData.initialCampusState()
        save(seed)
        return seed
    }
}
