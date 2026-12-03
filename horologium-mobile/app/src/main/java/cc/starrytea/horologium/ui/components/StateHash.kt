@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Space

@Composable
fun StateHash(
    hash: String?,
    modifier: Modifier = Modifier,
) {
    if (hash == null) return

    Column(
        horizontalAlignment = Alignment.End,
        modifier =
            modifier
                .padding(horizontal = Space.s3)
                .semantics { contentDescription = "Current hash $hash" },
    ) {
        Text(
            "Current Hash",
            style = Magnolia.type.caption,
            color = Magnolia.colors.textSubtle,
            maxLines = 1,
        )
        Text(
            hash,
            style = Magnolia.type.mono,
            color = Magnolia.colors.neutrals.text,
            maxLines = 1,
        )
    }
}
