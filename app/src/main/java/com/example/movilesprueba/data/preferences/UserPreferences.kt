package com.example.movilesprueba.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_session")
private val IS_ADMIN = booleanPreferencesKey("is_admin")

class UserPreferences(private val context: Context) {

    companion object {
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val USER_EMAIL = stringPreferencesKey("user_email")

        private val SAVED_NEWS_IDS = stringSetPreferencesKey("saved_news_ids")
        private val READ_NEWS_IDS = stringSetPreferencesKey("read_news_ids")
        private val PREFERRED_TOPICS = stringSetPreferencesKey("preferred_topics")
        private val PINNED_INDICATORS = stringSetPreferencesKey("pinned_indicators")
        private val FOLLOWED_PROJECTS = stringSetPreferencesKey("followed_projects")
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")

        private val CACHED_NOTICIAS_JSON = stringPreferencesKey("cached_noticias_json")
        private val LOCAL_CUSTOM_NOTICIAS_JSON = stringPreferencesKey("local_custom_noticias_json")
        private val DELETED_NEWS_IDS = stringSetPreferencesKey("deleted_news_ids")

        val DEFAULT_TOPICS = setOf(
            "Construcción en Madera",
            "Sustentabilidad Forestal"
        )

        val DEFAULT_PINNED_INDICATORS = setOf(
            "publicaciones",
            "patentes",
            "industria"
        )

        val DEFAULT_FOLLOWED_PROJECTS = setOf(
            "proj_mass_timber"
        )
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    val userEmail: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_EMAIL] ?: ""
    }

    val savedNewsIds: Flow<Set<Int>> = context.dataStore.data.map { preferences ->
        (preferences[SAVED_NEWS_IDS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
    }

    val readNewsIds: Flow<Set<Int>> = context.dataStore.data.map { preferences ->
        (preferences[READ_NEWS_IDS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
    }

    val preferredTopics: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[PREFERRED_TOPICS] ?: DEFAULT_TOPICS
    }

    val pinnedIndicatorIds: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[PINNED_INDICATORS] ?: DEFAULT_PINNED_INDICATORS
    }

    val followedProjectIds: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[FOLLOWED_PROJECTS] ?: DEFAULT_FOLLOWED_PROJECTS
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED] ?: true
    }

    val cachedNoticiasJson: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[CACHED_NOTICIAS_JSON] ?: ""
    }

    val localCustomNoticiasJson: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[LOCAL_CUSTOM_NOTICIAS_JSON] ?: ""
    }

    val isAdmin: Flow<Boolean> = context.dataStore.data.map { preferences ->
        (preferences[IS_LOGGED_IN] ?: false) && (preferences[IS_ADMIN] ?: false)
    }

    val deletedNewsIds: Flow<Set<Int>> = context.dataStore.data.map { preferences ->
        (preferences[DELETED_NEWS_IDS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
    }

    suspend fun saveSession(email: String, isAdmin: Boolean = false) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_EMAIL] = email
            preferences[IS_ADMIN] = isAdmin
        }
    }
    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
            preferences[USER_EMAIL] = ""
            preferences[IS_ADMIN] = false
        }
    }
    suspend fun toggleSavedNews(newsId: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[SAVED_NEWS_IDS]?.toMutableSet() ?: mutableSetOf()
            val key = newsId.toString()
            if (current.contains(key)) current.remove(key) else current.add(key)
            preferences[SAVED_NEWS_IDS] = current
        }
    }

    suspend fun markNewsAsRead(newsId: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[READ_NEWS_IDS]?.toMutableSet() ?: mutableSetOf()
            current.add(newsId.toString())
            preferences[READ_NEWS_IDS] = current
        }
    }

    suspend fun togglePreferredTopic(topic: String) {
        context.dataStore.edit { preferences ->
            val current = (preferences[PREFERRED_TOPICS] ?: DEFAULT_TOPICS).toMutableSet()
            if (current.contains(topic)) current.remove(topic) else current.add(topic)
            preferences[PREFERRED_TOPICS] = current
        }
    }

    suspend fun togglePinnedIndicator(indicatorId: String) {
        context.dataStore.edit { preferences ->
            val current = (preferences[PINNED_INDICATORS] ?: DEFAULT_PINNED_INDICATORS).toMutableSet()
            if (current.contains(indicatorId)) current.remove(indicatorId) else current.add(indicatorId)
            preferences[PINNED_INDICATORS] = current
        }
    }

    suspend fun toggleFollowedProject(projectId: String) {
        context.dataStore.edit { preferences ->
            val current = (preferences[FOLLOWED_PROJECTS] ?: DEFAULT_FOLLOWED_PROJECTS).toMutableSet()
            if (current.contains(projectId)) current.remove(projectId) else current.add(projectId)
            preferences[FOLLOWED_PROJECTS] = current
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun saveCachedNoticiasJson(json: String) {
        context.dataStore.edit { preferences ->
            preferences[CACHED_NOTICIAS_JSON] = json
        }
    }

    suspend fun saveLocalCustomNoticiasJson(json: String) {
        context.dataStore.edit { preferences ->
            preferences[LOCAL_CUSTOM_NOTICIAS_JSON] = json
        }
    }

    suspend fun addDeletedNewsId(newsId: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[DELETED_NEWS_IDS]?.toMutableSet() ?: mutableSetOf()
            current.add(newsId.toString())
            preferences[DELETED_NEWS_IDS] = current
        }
    }

    suspend fun removeDeletedNewsId(newsId: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[DELETED_NEWS_IDS]?.toMutableSet() ?: mutableSetOf()
            current.remove(newsId.toString())
            preferences[DELETED_NEWS_IDS] = current
        }
    }
}
