package ru.kre4.chad.model

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import ru.kre4.chad.api.ChadApiFactory
import ru.kre4.chad.api.LocalStore
import ru.kre4.chad.api.Message
import ru.kre4.chad.api.MessageContent
import ru.kre4.chad.api.NetworkStatus
import ru.kre4.chad.api.OutgoingMessage
import ru.kre4.chad.api.Session
import ru.kre4.chad.api.TextContent
import java.util.concurrent.atomic.AtomicLong

@Stable
class ChatViewModel(
    private val channelName: String,
) : ViewModel() {

    private val api = ChadApiFactory.clientInstance

    private val _messages = MutableStateFlow(mergeWithPendingMessages(LocalStore.loadMessages(channelName)))
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private var loadOlderFailed = false

    init {
        loadInitial()
        viewModelScope.launch {
            NetworkStatus.online.drop(1).collect { online ->
                if (online) {
                    loadInitial()
                    if (loadOlderFailed) loadOlder()
                    flushPendingMessages()
                }
            }
        }
        viewModelScope.launch {
            if (NetworkStatus.online.value) {
                flushPendingMessages()
            }
        }
    }

    fun loadInitial() {
        viewModelScope.launch {
            try {
                val page = api.getMessages(
                    name = channelName,
                    limit = PAGE_SIZE,
                    reverse = true,
                )
                mergeServer(page)
            } catch (_: Exception) { }
        }
    }

    fun loadOlder() {
        val oldestId = _messages.value.firstOrNull { it.id > 0 }?.id ?: return
        viewModelScope.launch {
            try {
                val page = api.getMessages(
                    name = channelName,
                    limit = PAGE_SIZE,
                    lastKnownId = oldestId,
                    reverse = true,
                )
                loadOlderFailed = false
                if (page.isNotEmpty()) {
                    mergeServer(page)
                }
            } catch (_: Exception) {
                loadOlderFailed = true
            }
        }
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val local = Message(
            id = nextLocalId(),
            from = Session.name,
            to = channelName,
            data = MessageContent(text = TextContent(trimmed)),
            time = System.currentTimeMillis(),
        )
        val pending = LocalStore.loadPendingMessages() + local
        LocalStore.savePendingMessages(pending)
        _messages.value = mergeWithPendingMessages(_messages.value.filter { it.id > 0 })
        if (NetworkStatus.online.value) {
            viewModelScope.launch { flushPendingMessages() }
        }
    }

    private suspend fun flushPendingMessages() {
        val pending = LocalStore.loadPendingMessages()
            .filter { it.to == channelName }
            .sortedBy { it.id }
        if (pending.isEmpty()) return

        val remaining = LocalStore.loadPendingMessages().toMutableList()
        for (msg in pending) {
            try {
                val body = OutgoingMessage(
                    from = msg.from,
                    to = msg.to,
                    data = msg.data,
                    time = msg.time,
                )
                val idText = ChadApiFactory.parsePlainText(api.sendMessage(body).string())
                val serverId = idText.toLongOrNull() ?: continue
                remaining.removeAll { it.id == msg.id }
                LocalStore.savePendingMessages(remaining)
                val sent = msg.copy(id = serverId)
                mergeServer(listOf(sent))
            } catch (_: Exception) {
                break
            }
        }
        _messages.value = mergeWithPendingMessages(_messages.value.filter { it.id > 0 })
    }

    private fun mergeServer(page: List<Message>) {
        val server = (_messages.value.filter { it.id > 0 } + page)
            .distinctBy { it.id }
            .sortedBy { it.id }
        LocalStore.saveMessages(channelName, server)
        _messages.value = mergeWithPendingMessages(server)
    }

    private fun serverOnly(list: List<Message>): List<Message> =
        list.filter { it.id > 0 }

    private fun mergeWithPendingMessages(server: List<Message>): List<Message> {
        val pending = LocalStore.loadPendingMessages()
            .filter { it.to == channelName }
            .sortedBy { it.time }
        return server.sortedBy { it.id } + pending
    }

    companion object {
        const val PAGE_SIZE = 20

        private val localIdSeq = AtomicLong(-1)

        private fun nextLocalId(): Long {
            val minExisting = LocalStore.loadPendingMessages().minOfOrNull { it.id } ?: 0L
            localIdSeq.updateAndGet { current ->
                minOf(current, minExisting - 1)
            }
            return localIdSeq.getAndDecrement()
        }
    }
}
