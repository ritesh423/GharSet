package com.localfix.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.localfix.app.R

@Composable
fun GharSetWordmark(
    modifier: Modifier = Modifier,
    width: Dp = 130.dp,
) {
    Image(
        painter = painterResource(R.drawable.gharset_wordmark),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier.width(width).height(width * (256f / 1080f)),
        contentScale = ContentScale.Fit,
    )
}
