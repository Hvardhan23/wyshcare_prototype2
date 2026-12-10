package com.wyshcare.mobile.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme

/**
 * Centres screen content and caps its width on tablets, foldables and landscape phones,
 * so lines and cards do not stretch edge to edge.
 */
@Composable
fun ResponsiveContent(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(
            modifier = Modifier
                .widthIn(max = WyshCareTheme.spacing.maxContentWidth)
                .fillMaxWidth(),
            content = content,
        )
    }
}
