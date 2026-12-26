package com.colossalgrupo.studioflow.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.R

/** Stacked brand logo: the four-leaf mark above the wordmark. */
@Composable
fun BrandLogo(modifier: Modifier = Modifier, width: Dp = 200.dp) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(width * 0.08f)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_mark),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.width(width * 0.9f)
        )
        Image(
            painter = painterResource(R.drawable.ic_logo_wordmark),
            contentDescription = "Studio Schedulle",
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground),
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.width(width)
        )
    }
}
