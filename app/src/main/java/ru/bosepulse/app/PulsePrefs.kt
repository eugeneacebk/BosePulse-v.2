package ru.bosepulse.app

import android.content.Context
import android.net.Uri
import java.io.File
import kotlin.math.abs

data class BosePulseConfig(
    val activeSlot: Int = 0,
    val slotPaths: List<String> = listOf("", "", ""),
    val slotNames: List<String> = listOf("Слот 1: пусто", "Слот 2: пусто", "Слот 3: пусто"),
    val activeProfile: String = "Улица",
    val autoCallSync: Boolean = true,
    val silentVibrateSync: Boolean = true,
    val bose21Enabled: Boolean = true,
    val bassBoost: Int = 750,
    val fadeInEnabled: Boolean = true,
    val startOffsetSec: Int = 0,
    val ringtoneDelayCompMs: Int = 180,
    val bassStrength: Float = 0.90f,
    val highStrength: Float = 0.65f,
    val sensitivity: Float = 0.65f,
    val pulseMs: Int = 85,
    val hapticStyle: String = "Волна X-Axis", // "Волна X-Axis", "Чёткий удар", "Двойной отклик"
    val bassOnly: Boolean = false,
    val flashEnabled: Boolean = true,
    val flashPattern: String = "Пульс", // "Пульс", "Двойной строб", "Маяк (после 15с)"
    val flashDurationMs: Int = 65,
    val smartPocketGuard: Boolean = true,
    val respectDndAndHeadset: Boolean = true,
    val nightScheduleEnabled: Boolean = false,
    val boostOnChargeOrCar: Boolean = true,
    val selectedPreset: String = "Bose 2.1 Signature",
    val eqBands: IntArray = intArrayOf(5, 2, 0, 2, 4)
) {
    val currentAudioPath: String
        get() = slotPaths.getOrElse(activeSlot) { "" }

    val currentTrackName: String
        get() = slotNames.getOrElse(activeSlot) { "Рингтон не выбран" }
}

object PulsePrefs {
    private const val PREFS_NAME = "bose_pulse_30_storage"

    fun load(context: Context): BosePulseConfig {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val paths = (0..2).map { idx ->
            val p = sp.getString("slot_path_$idx", "") ?: ""
            if (p.isNotEmpty() && File(p).exists()) p else ""
        }
        val names = (0..2).map { idx ->
            if (paths[idx].isNotEmpty()) {
                sp.getString("slot_name_$idx", "Трек ${idx + 1}") ?: "Трек ${idx + 1}"
            } else {
                "Слот ${idx + 1}: пусто"
            }
        }

        return BosePulseConfig(
            activeSlot = sp.getInt("active_slot", 0).coerceIn(0, 2),
            slotPaths = paths,
            slotNames = names,
            activeProfile = sp.getString("active_profile", "Улица") ?: "Улица",
            autoCallSync = sp.getBoolean("auto_call_sync", true),
            silentVibrateSync = sp.getBoolean("silent_vibrate_sync", true),
            bose21Enabled = sp.getBoolean("bose_21_enabled", true),
            bassBoost = sp.getInt("bass_boost", 750),
            fadeInEnabled = sp.getBoolean("fade_in_enabled", true),
            startOffsetSec = sp.getInt("start_offset_sec", 0),
            ringtoneDelayCompMs = sp.getInt("ringtone_delay_comp_ms", 180).coerceIn(0, 800),
            bassStrength = sp.getFloat("bass_strength", 0.90f),
            highStrength = sp.getFloat("high_strength", 0.65f),
            sensitivity = sp.getFloat("sensitivity", 0.65f),
            pulseMs = sp.getInt("pulse_ms", 85),
            hapticStyle = sp.getString("haptic_style", "Волна X-Axis") ?: "Волна X-Axis",
            bassOnly = sp.getBoolean("bass_only", false),
            flashEnabled = sp.getBoolean("flash_enabled", true),
            flashPattern = sp.getString("flash_pattern", "Пульс") ?: "Пульс",
            flashDurationMs = sp.getInt("flash_duration_ms", 65).coerceIn(25, 160),
            smartPocketGuard = sp.getBoolean("smart_pocket_guard", true),
            respectDndAndHeadset = sp.getBoolean("respect_dnd_and_headset", true),
            nightScheduleEnabled = sp.getBoolean("night_schedule_enabled", false),
            boostOnChargeOrCar = sp.getBoolean("boost_on_charge_or_car", true),
            selectedPreset = sp.getString("selected_preset", "Bose 2.1 Signature") ?: "Bose 2.1 Signature",
            eqBands = intArrayOf(
                sp.getInt("eq_0", 5),
                sp.getInt("eq_1", 2),
                sp.getInt("eq_2", 0),
                sp.getInt("eq_3", 2),
                sp.getInt("eq_4", 4)
            )
        )
    }

    fun save(context: Context, cfg: BosePulseConfig) {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ed = sp.edit()
            .putInt("active_slot", cfg.activeSlot.coerceIn(0, 2))
            .putString("active_profile", cfg.activeProfile)
            .putBoolean("auto_call_sync", cfg.autoCallSync)
            .putBoolean("silent_vibrate_sync", cfg.silentVibrateSync)
            .putBoolean("bose_21_enabled", cfg.bose21Enabled)
            .putInt("bass_boost", cfg.bassBoost)
            .putBoolean("fade_in_enabled", cfg.fadeInEnabled)
            .putInt("start_offset_sec", cfg.startOffsetSec)
            .putInt("ringtone_delay_comp_ms", cfg.ringtoneDelayCompMs.coerceIn(0, 800))
            .putFloat("bass_strength", cfg.bassStrength)
            .putFloat("high_strength", cfg.highStrength)
            .putFloat("sensitivity", cfg.sensitivity)
            .putInt("pulse_ms", cfg.pulseMs)
            .putString("haptic_style", cfg.hapticStyle)
            .putBoolean("bass_only", cfg.bassOnly)
            .putBoolean("flash_enabled", cfg.flashEnabled)
            .putString("flash_pattern", cfg.flashPattern)
            .putInt("flash_duration_ms", cfg.flashDurationMs.coerceIn(25, 160))
            .putBoolean("smart_pocket_guard", cfg.smartPocketGuard)
            .putBoolean("respect_dnd_and_headset", cfg.respectDndAndHeadset)
            .putBoolean("night_schedule_enabled", cfg.nightScheduleEnabled)
            .putBoolean("boost_on_charge_or_car", cfg.boostOnChargeOrCar)
            .putString("selected_preset", cfg.selectedPreset)
            .putInt("eq_0", cfg.eqBands.getOrElse(0) { 0 })
            .putInt("eq_1", cfg.eqBands.getOrElse(1) { 0 })
            .putInt("eq_2", cfg.eqBands.getOrElse(2) { 0 })
            .putInt("eq_3", cfg.eqBands.getOrElse(3) { 0 })
            .putInt("eq_4", cfg.eqBands.getOrElse(4) { 0 })

        for (i in 0..2) {
            ed.putString("slot_path_$i", cfg.slotPaths.getOrElse(i) { "" })
            ed.putString("slot_name_$i", cfg.slotNames.getOrElse(i) { "Слот ${i + 1}: пусто" })
        }

        if (cfg.activeProfile == "Пользовательский") {
            ed.putFloat("custom_bass_strength", cfg.bassStrength)
                .putFloat("custom_high_strength", cfg.highStrength)
                .putFloat("custom_sensitivity", cfg.sensitivity)
                .putInt("custom_pulse_ms", cfg.pulseMs)
                .putString("custom_haptic_style", cfg.hapticStyle)
                .putBoolean("custom_flash_enabled", cfg.flashEnabled)
                .putString("custom_flash_pattern", cfg.flashPattern)
                .putInt("custom_flash_duration_ms", cfg.flashDurationMs)
                .putBoolean("custom_bass_only", cfg.bassOnly)
                .putInt("custom_bass_boost", cfg.bassBoost)
        }
        ed.commit()
    }

    fun applyProfileByName(context: Context, profileName: String): BosePulseConfig {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = load(context)
        val updated = when (profileName) {
            "Улица" -> current.copy(
                activeProfile = "Улица",
                bassStrength = 0.98f,
                highStrength = 0.78f,
                sensitivity = 0.72f,
                pulseMs = 95,
                hapticStyle = "Волна X-Axis",
                flashEnabled = true,
                flashPattern = "Двойной строб",
                flashDurationMs = 70,
                bassOnly = false,
                bassBoost = 850
            )
            "Дом" -> current.copy(
                activeProfile = "Дом",
                bassStrength = 0.68f,
                highStrength = 0.45f,
                sensitivity = 0.60f,
                pulseMs = 70,
                hapticStyle = "Волна X-Axis",
                flashEnabled = false,
                bassOnly = false,
                bassBoost = 650
            )
            "Тихий офис" -> current.copy(
                activeProfile = "Тихий офис",
                bassStrength = 0.42f,
                highStrength = 0.25f,
                sensitivity = 0.50f,
                pulseMs = 45,
                hapticStyle = "Чёткий удар",
                flashEnabled = false,
                bassOnly = true,
                bassBoost = 400
            )
            else -> current.copy(
                activeProfile = "Пользовательский",
                bassStrength = sp.getFloat("custom_bass_strength", current.bassStrength),
                highStrength = sp.getFloat("custom_high_strength", current.highStrength),
                sensitivity = sp.getFloat("custom_sensitivity", current.sensitivity),
                pulseMs = sp.getInt("custom_pulse_ms", current.pulseMs),
                hapticStyle = sp.getString("custom_haptic_style", current.hapticStyle) ?: "Волна X-Axis",
                flashEnabled = sp.getBoolean("custom_flash_enabled", current.flashEnabled),
                flashPattern = sp.getString("custom_flash_pattern", current.flashPattern) ?: "Пульс",
                flashDurationMs = sp.getInt("custom_flash_duration_ms", current.flashDurationMs),
                bassOnly = sp.getBoolean("custom_bass_only", current.bassOnly),
                bassBoost = sp.getInt("custom_bass_boost", current.bassBoost)
            )
        }
        save(context, updated)
        return updated
    }

    fun importAudioToSlot(context: Context, sourceUri: Uri, slotIndex: Int): String? {
        return try {
            val safeSlot = slotIndex.coerceIn(0, 2)
            val destFile = File(context.filesDir, "bosepulse_slot_$safeSlot.mp3")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            getBeatCacheFile(context, safeSlot).delete()
            if (destFile.exists() && destFile.length() > 0) destFile.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }

    fun getBeatCacheFile(context: Context, slotIndex: Int): File {
        return File(context.filesDir, "beat_cache_slot_${slotIndex.coerceIn(0, 2)}.txt")
    }

    fun hasValidCache(context: Context, slotIndex: Int, sensitivity: Float, bassOnly: Boolean): Boolean {
        return loadBeatCache(context, slotIndex, sensitivity, bassOnly) != null
    }

    fun saveBeatCache(context: Context, slotIndex: Int, sensitivity: Float, bassOnly: Boolean, result: AnalysisResult) {
        try {
            val file = getBeatCacheFile(context, slotIndex)
            val header = "${result.durationMs}|$sensitivity|$bassOnly\n"
            val body = result.beats.joinToString("\n") { "${it.timeMs},${it.energy},${if (it.isSubBass) 1 else 0}" }
            file.writeText(header + body)
        } catch (_: Exception) {
        }
    }

    fun loadBeatCache(context: Context, slotIndex: Int, sensitivity: Float, bassOnly: Boolean): AnalysisResult? {
        return try {
            val file = getBeatCacheFile(context, slotIndex)
            if (!file.exists()) return null
            val lines = file.readLines()
            if (lines.isEmpty()) return null
            val meta = lines[0].split("|")
            if (meta.size < 3) return null
            val dur = meta[0].toLongOrNull() ?: return null
            val cachedSens = meta[1].toFloatOrNull() ?: return null
            val cachedBassOnly = meta[2].toBooleanStrictOrNull() ?: return null
            if (abs(cachedSens - sensitivity) > 0.01f || cachedBassOnly != bassOnly) return null

            val beats = lines.drop(1).mapNotNull { line ->
                val p = line.split(",")
                if (p.size == 3) {
                    val t = p[0].toLongOrNull()
                    val e = p[1].toFloatOrNull()
                    val s = p[2] == "1"
                    if (t != null && e != null) BeatPoint(t, e, s) else null
                } else null
            }
            if (dur > 0L) AnalysisResult(beats, dur) else null
        } catch (_: Exception) {
            null
        }
    }
}
