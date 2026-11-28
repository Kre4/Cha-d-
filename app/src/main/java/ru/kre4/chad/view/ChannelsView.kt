package ru.kre4.chad.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kre4.chad.R
import ru.kre4.chad.model.ChannelsViewModel

@Composable
fun ChannelsView(
    vm: ChannelsViewModel,
    onChannelClick: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    selectedChannel: String? = null,
) {
    val channels by vm.channels.collectAsStateWithLifecycle()
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onLogout) {
                Text(stringResource(R.string.logout))
            }
        }
        HorizontalDivider()
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(channels) { item ->
                Channel(
                    name = item,
                    selected = item == selectedChannel,
                    onClick = { onChannelClick(item) },
                )
                HorizontalDivider()
            }
        }
    }
}
