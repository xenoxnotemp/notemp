package io.nekohasekai.sfa.compose.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

/**
 * Blocks upward overscroll at bottom edges inside bottom-sheet scroll containers
 * while keeping downward pull-to-collapse working from the top.
 */
@Composable
fun rememberBounceBlockingNestedScrollConnection(key: Any): NestedScrollConnection = remember(key) {
    object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset = if (available.y < 0) available else Offset.Zero

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
            if (available.y < 0) available else Velocity.Zero
    }
}
