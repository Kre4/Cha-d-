package ru.kre4.chad.api

import android.content.Context
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File

object LocalStore {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private lateinit var root: File

    fun init(context: Context) {
        root = File(context.applicationContext.filesDir, "cache").also { it.mkdirs() }
        File(root, "messages").mkdirs()
    }

    fun loadChannels(): List<String> {
        val file = File(root, "channels.json")
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(String.serializer()), file.readText())
        }.getOrDefault(emptyList())
    }

    fun saveChannels(channels: List<String>) {
        File(root, "channels.json").writeText(
            json.encodeToString(ListSerializer(String.serializer()), channels),
        )
    }

    fun loadMessages(channel: String): List<Message> {
        val file = messageFile(channel)
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(Message.serializer()), file.readText())
        }.getOrDefault(emptyList())
    }

    fun saveMessages(channel: String, messages: List<Message>) {
        messageFile(channel).writeText(
            json.encodeToString(ListSerializer(Message.serializer()), messages),
        )
    }

    fun loadPendingMessages(): List<Message> {
        val file = File(root, "pending.json")
        if (!file.exists()) return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(Message.serializer()), file.readText())
        }.getOrDefault(emptyList())
    }

    fun savePendingMessages(messages: List<Message>) {
        File(root, "pending.json").writeText(
            json.encodeToString(ListSerializer(Message.serializer()), messages),
        )
    }

    private fun messageFile(channel: String): File {
        val safe = channel.replace(Regex("[^a-zA-Z0-9@._-]"), "_")
        return File(File(root, "messages"), "$safe.json")
    }
}
