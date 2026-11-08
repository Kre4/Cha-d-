package ru.kre4.chad.view

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.kre4.chad.R
import ru.kre4.chad.api.Session
import ru.kre4.chad.model.ChannelsViewModel
import ru.kre4.chad.model.ChatViewModel
import ru.kre4.chad.model.MainViewModel
import ru.kre4.chad.ui.theme.Typography

@Composable
fun ChadApp(
    modifier: Modifier = Modifier,
    mainVm: MainViewModel = viewModel(),
    channelsVm: ChannelsViewModel = viewModel(),
) {
    val token by Session.token.collectAsStateWithLifecycle()
    val uiState by mainVm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        if (token.isEmpty()) {
            mainVm.closeChannel()
        }
    }

    if (token.isEmpty()) {
        LoginView(modifier = modifier)
        return
    }

    val imageOpen = uiState.fullscreenImageLink != null
    val chatOpen = uiState.selectedChannel != null

    BackHandler(enabled = imageOpen || chatOpen) {
        when {
            imageOpen -> mainVm.closeImage()
            chatOpen -> mainVm.closeChannel()
        }
    }

    ChadContent(
        selectedChannel = uiState.selectedChannel,
        channelsVm = channelsVm,
        onChannelClick = mainVm::openChannel,
        onBackToChannels = mainVm::closeChannel,
        onImageClick = mainVm::openImage,
        onLogout = mainVm::logout,
        modifier = modifier,
    )

    uiState.fullscreenImageLink?.let { link ->
        FullscreenImage(
            link = link,
            onDismiss = mainVm::closeImage,
            onLogout = mainVm::logout,
        )
    }
}

@Composable
private fun ChadContent(
    selectedChannel: String?,
    channelsVm: ChannelsViewModel,
    onChannelClick: (String) -> Unit,
    onBackToChannels: () -> Unit,
    onImageClick: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        LandscapeContent(
            selectedChannel = selectedChannel,
            channelsVm = channelsVm,
            onChannelClick = onChannelClick,
            onImageClick = onImageClick,
            onLogout = onLogout,
            modifier = modifier,
        )
    } else {
        PortraitContent(
            selectedChannel = selectedChannel,
            channelsVm = channelsVm,
            onChannelClick = onChannelClick,
            onBackToChannels = onBackToChannels,
            onImageClick = onImageClick,
            onLogout = onLogout,
            modifier = modifier,
        )
    }
}

@Composable
private fun PortraitContent(
    selectedChannel: String?,
    channelsVm: ChannelsViewModel,
    onChannelClick: (String) -> Unit,
    onBackToChannels: () -> Unit,
    onImageClick: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (selectedChannel == null) {
        ChannelsView(
            vm = channelsVm,
            onChannelClick = onChannelClick,
            onLogout = onLogout,
            modifier = modifier,
        )
    } else {
        OpenedChat(
            channelName = selectedChannel,
            onBackToChannels = onBackToChannels,
            onImageClick = onImageClick,
            onLogout = onLogout,
            showBackButton = true,
            modifier = modifier,
        )
    }
}

@Composable
private fun LandscapeContent(
    selectedChannel: String?,
    channelsVm: ChannelsViewModel,
    onChannelClick: (String) -> Unit,
    onImageClick: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxSize()) {
        ChannelsView(
            vm = channelsVm,
            selectedChannel = selectedChannel,
            onChannelClick = onChannelClick,
            onLogout = onLogout,
            modifier = Modifier
                .weight(0.4f)
                .fillMaxHeight(),
        )
        VerticalDivider()
        Box(
            modifier = Modifier
                .weight(0.6f)
                .fillMaxHeight(),
        ) {
            if (selectedChannel == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1f))
                        TextButton(onClick = onLogout) {
                            Text(stringResource(R.string.logout))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.select_chat),
                            style = Typography.titleLarge,
                        )
                    }
                }
            } else {
                OpenedChat(
                    channelName = selectedChannel,
                    onBackToChannels = {},
                    onImageClick = onImageClick,
                    onLogout = onLogout,
                    showBackButton = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun OpenedChat(
    channelName: String,
    onBackToChannels: () -> Unit,
    onImageClick: (String) -> Unit,
    onLogout: () -> Unit,
    showBackButton: Boolean,
    modifier: Modifier = Modifier,
) {
    val chatVm: ChatViewModel = viewModel(
        key = channelName,
    ) {
        ChatViewModel(channelName)
    }
    ChatView(
        channelName = channelName,
        vm = chatVm,
        onBackToChannels = onBackToChannels,
        onImageClick = onImageClick,
        onLogout = onLogout,
        showBackButton = showBackButton,
        modifier = modifier,
    )
}
