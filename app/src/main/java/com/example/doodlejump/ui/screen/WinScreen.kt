package com.example.doodlejump.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.doodlejump.R

@Composable
fun WinScreen(
    onPlayAgain: () -> Unit,
    onShare: () -> Unit,
    onMenu: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.bg_win),
            contentDescription = "Win Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.size(80.dp))

            TitleIcon(modifier = Modifier.size(120.dp))

            Spacer(modifier = Modifier.size(100.dp))

            MenuButton(
                onClick = onPlayAgain,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_play_again
            )

            Spacer(modifier = Modifier.size(30.dp))

            MenuButton(
                onClick = onShare,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_share
            )

            Spacer(modifier = Modifier.size(30.dp))

            MenuButton(
                onClick = onMenu,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_menu
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
