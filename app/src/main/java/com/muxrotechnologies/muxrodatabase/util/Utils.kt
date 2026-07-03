package com.muxrotechnologies.muxrodatabase.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.security.SecureRandom

object NetworkUtils {
    fun isWifiConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun isEthernetConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }
}

object SecurityUtils {
    fun generatePassword(length: Int = 24): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
        val random = SecureRandom()
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    fun generateApiKey(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        val random = SecureRandom()
        return "db_" + (1..32).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }
}

object FormatUtils {
    fun formatBytes(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> "%.1f GB".format(gb)
            mb >= 1.0 -> "%.1f MB".format(mb)
            kb >= 1.0 -> "%.1f KB".format(kb)
            else -> "$bytes B"
        }
    }

    fun formatUptime(seconds: Long): String {
        val days = seconds / 86400
        val hours = (seconds % 86400) / 3600
        val minutes = (seconds % 3600) / 60
        return when {
            days > 0 -> "${days}d ${hours}h ${minutes}m"
            hours > 0 -> "${hours}h ${minutes}m"
            else -> "${minutes}m"
        }
    }

    fun formatDuration(millis: Long): String {
        val seconds = millis / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        return when {
            hours > 0 -> "${hours}h ${minutes % 60}m"
            minutes > 0 -> "${minutes}m ${seconds % 60}s"
            else -> "${seconds}s"
        }
    }
}

object EnvGenerator {
    fun generateEnvFile(
        pgHost: String = "127.0.0.1",
        pgPort: Int = 5432,
        pgDatabase: String = "mobiledb",
        pgUser: String = "mobiledb_user",
        pgPassword: String,
        mongoHost: String = "127.0.0.1",
        mongoPort: Int = 27017,
        mongoDatabase: String = "mobiledb",
        mongoUser: String = "mobiledb_user",
        mongoPassword: String,
        qdrantHost: String = "127.0.0.1",
        qdrantPort: Int = 6333,
        qdrantApiKey: String
    ): String {
        return """
# PostgreSQL Configuration
POSTGRES_HOST=$pgHost
POSTGRES_PORT=$pgPort
POSTGRES_DB=$pgDatabase
POSTGRES_USER=$pgUser
POSTGRES_PASSWORD=$pgPassword
DATABASE_URL=postgresql://$pgUser:$pgPassword@$pgHost:$pgPort/$pgDatabase

# MongoDB Configuration
MONGO_HOST=$mongoHost
MONGO_PORT=$mongoPort
MONGO_DB=$mongoDatabase
MONGO_USER=$mongoUser
MONGO_PASSWORD=$mongoPassword
MONGODB_URI=mongodb://$mongoUser:$mongoPassword@$mongoHost:$mongoPort/$mongoDatabase

# Qdrant Configuration
QDRANT_HOST=$qdrantHost
QDRANT_PORT=$qdrantPort
QDRANT_API_KEY=$qdrantApiKey
QDRANT_URL=http://$qdrantHost:$qdrantPort
        """.trimIndent()
    }
}
