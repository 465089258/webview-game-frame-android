package com.ggbo.fh9w.csan.ui.component

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp


@Composable
fun AdvancedLoadingOverlay(
    isLoading: Boolean,
    progress: Float? = null,
    title: String? = null,
    backgroundImage: Int? = null,
    animationDuration: Int = 1000,
) {
    val transition = updateTransition(isLoading, label = "loadingTransition")
    val alpha by transition.animateFloat(
        transitionSpec = { tween(durationMillis = animationDuration) },
        label = "alpha"
    ) { if (it) 1f else 0f }

    if (isLoading || alpha > 0f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha)
                .clickable(indication = null, interactionSource = remember {
                    MutableInteractionSource()
                }) { }
        ) {
            if (backgroundImage != null) {
                // 背景层
                Image(
                    painter = painterResource(id = backgroundImage),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(1f)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.6f)
                )
            }
            DefaultLoadingContent(
                title = title,
                progress = progress,
            )
        }
    }
}

@Composable
private fun DefaultLoadingContent(
    title: String?,
    progress: Float?,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.align(Alignment.Center)
        )
        if (title != null && progress != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                )
            }
        } else if (progress != null) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            )
        }

    }
}