package com.kreskon.topify.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// The Library tab's icon, Lucide's library-big (https://lucide.dev/icons/library-big, ISC License,
// © Lucide Icons and Contributors), as on desktop. Drawn the way Lucide draws it, 2-unit strokes
// with round caps and joins on a 24 grid, which is about the weight of the Material Symbols at
// wght 400 in the rest of TopifyIcons. The path data is Lucide's, its rect written out as a path.

val TopifyIcons.LibraryBig: ImageVector by lazy {
    ImageVector
        .Builder("LibraryBig", 24.dp, 24.dp, 24f, 24f)
        .apply {
            LIBRARY_BIG.forEach { pathData ->
                addPath(
                    addPathNodes(pathData),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}

private val LIBRARY_BIG =
    listOf(
        // <rect width="8" height="18" x="3" y="3" rx="1" />
        "M4 3H10A1 1 0 0 1 11 4V20A1 1 0 0 1 10 21H4A1 1 0 0 1 3 20V4A1 1 0 0 1 4 3Z",
        "M7 3V21",
        "M20.4 18.9C20.6 19.4 20.3 20 19.8 20.2L17.9 20.9C17.4 21.1 16.8 20.8 16.6 20.3L11.1 5.1" +
            "C10.9 4.6 11.2 4 11.7 3.8L13.6 3.1C14.1 2.9 14.7 3.2 14.9 3.7Z",
    )
