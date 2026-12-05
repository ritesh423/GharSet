package com.localfix.app.ui.auth

import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.localfix.app.R

@Composable
internal fun SignInIllustration(modifier: Modifier = Modifier) {
    AuthIllustration(
        imageRes = R.drawable.sign_in_portrait_cat,
        width = 240.dp,
        height = 176.dp,
        modifier = modifier,
    )
}

@Composable
internal fun SignUpIllustration(modifier: Modifier = Modifier) {
    AuthIllustration(
        imageRes = R.drawable.sign_up_portrait_cat,
        width = 228.dp,
        height = 152.dp,
        modifier = modifier,
    )
}

@Composable
private fun AuthIllustration(
    @DrawableRes imageRes: Int,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val motionEnabled = remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) > 0f
    }
    val transition = rememberInfiniteTransition(label = "auth portrait")
    val rise by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (motionEnabled) -4f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "gentle portrait movement",
    )

    Image(
        painter = painterResource(imageRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(width = width, height = height)
            .graphicsLayer { translationY = rise.dp.toPx() },
    )
}
