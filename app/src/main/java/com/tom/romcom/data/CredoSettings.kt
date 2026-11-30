package com.tom.romcom.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.credoSettings by preferencesDataStore(name = "credo_settings")

val NOTIFICATION_PERMISSION_ASKED = booleanPreferencesKey("notification_permission_asked")

suspend fun readNotificationPermissionAsked(context: Context): Boolean =
    context.credoSettings.data.map { preferences ->
        preferences[NOTIFICATION_PERMISSION_ASKED] ?: false
    }.first()

suspend fun setNotificationPermissionAsked(context: Context) {
    context.credoSettings.edit { preferences -> preferences[NOTIFICATION_PERMISSION_ASKED] = true }
}