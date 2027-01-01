package com.jkflix.app

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

data class Visuals(
    val animation: Boolean = true,
    val stars: Boolean = true,
    val intensity: Float = 0.75f,
    val speed: Float = 0.60f,
)

private val Context.store by preferencesDataStore("visuals")
private val ANIMATION = booleanPreferencesKey("animation")
private val STARS = booleanPreferencesKey("stars")
private val INTENSITY = floatPreferencesKey("intensity")
private val SPEED = floatPreferencesKey("speed")

fun Context.visuals() = store.data.map {
    Visuals(it[ANIMATION] ?: true, it[STARS] ?: true, it[INTENSITY] ?: 0.75f, it[SPEED] ?: 0.60f)
}

suspend fun Context.save(v: Visuals) {
    store.edit {
        it[ANIMATION] = v.animation
        it[STARS] = v.stars
        it[INTENSITY] = v.intensity
        it[SPEED] = v.speed
    }
}
