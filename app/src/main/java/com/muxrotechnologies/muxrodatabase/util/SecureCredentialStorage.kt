package com.muxrotechnologies.muxrodatabase.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureCredentialStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedPrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_credentials",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val gson = Gson()

    fun saveCredentials(type: String, credentials: SecureCredentials) {
        val json = gson.toJson(credentials)
        encryptedPrefs.edit().putString("cred_$type", json).apply()
    }

    fun getCredentials(type: String): SecureCredentials? {
        val json = encryptedPrefs.getString("cred_$type", null) ?: return null
        return gson.fromJson(json, SecureCredentials::class.java)
    }

    fun deleteCredentials(type: String) {
        encryptedPrefs.edit().remove("cred_$type").apply()
    }

    fun savePassword(key: String, password: String) {
        encryptedPrefs.edit().putString("pwd_$key", password).apply()
    }

    fun getPassword(key: String): String? {
        return encryptedPrefs.getString("pwd_$key", null)
    }

    fun deletePassword(key: String) {
        encryptedPrefs.edit().remove("pwd_$key").apply()
    }

    fun saveApiKey(service: String, apiKey: String) {
        encryptedPrefs.edit().putString("api_$service", apiKey).apply()
    }

    fun getApiKey(service: String): String? {
        return encryptedPrefs.getString("api_$service", null)
    }

    fun deleteApiKey(service: String) {
        encryptedPrefs.edit().remove("api_$service").apply()
    }

    fun saveAllCredentials(credentials: Map<String, SecureCredentials>) {
        val editor = encryptedPrefs.edit()
        credentials.forEach { (type, creds) ->
            editor.putString("cred_$type", gson.toJson(creds))
        }
        editor.apply()
    }

    fun getAllCredentials(): Map<String, SecureCredentials> {
        val result = mutableMapOf<String, SecureCredentials>()
        encryptedPrefs.all.forEach { (key, value) ->
            if (key.startsWith("cred_") && value is String) {
                val type = key.removePrefix("cred_")
                result[type] = gson.fromJson(value, SecureCredentials::class.java)
            }
        }
        return result
    }

    fun clearAll() {
        encryptedPrefs.edit().clear().apply()
    }
}

data class SecureCredentials(
    val host: String,
    val port: Int,
    val database: String,
    val username: String,
    val password: String,
    val apiKey: String? = null
) {
    val postgresConnectionString: String
        get() = "postgresql://$username:$password@$host:$port/$database"

    val mongoConnectionString: String
        get() = "mongodb://$username:$password@$host:$port/$database"

    val qdrantUrl: String
        get() = "http://$host:$port"
}
