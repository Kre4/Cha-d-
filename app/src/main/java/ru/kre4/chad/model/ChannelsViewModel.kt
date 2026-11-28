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
import ru.kre4.chad.api.NetworkStatus

@Stable
class ChannelsViewModel : ViewModel() {

    private val api = ChadApiFactory.clientInstance

    private val _channels = MutableStateFlow(LocalStore.loadChannels())
    val channels: StateFlow<List<String>> = _channels.asStateFlow()

    init {
        loadChannels()
        viewModelScope.launch {
            NetworkStatus.online.drop(1).collect { online ->
                if (online) loadChannels()
            }
        }
    }

    fun loadChannels() {
        viewModelScope.launch {
            try {
                val list = api.getChannels()
                _channels.value = list
                LocalStore.saveChannels(list)
            } catch (_: Exception) { }
        }
    }
}
