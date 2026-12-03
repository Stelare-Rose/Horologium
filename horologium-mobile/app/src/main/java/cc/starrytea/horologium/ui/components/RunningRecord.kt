@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cc.starrytea.horologium.model.Record
import cc.starrytea.horologium.model.RecordStatus
import cc.starrytea.horologium.ui.elapsedSince
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space

private const val DRAWER_TAG_LIMIT = 2

@Composable
fun RunningRow(
    record: Record?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = Space.s3)
                .clip(Radius.shapeMd)
                .background(if (record != null) Magnolia.colors.neutrals.foam else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(horizontal = Space.s4, vertical = Space.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (record != null) {
                    if (record.status == RecordStatus.Active) "Running" else "Stopped"
                } else {
                    "Nothing running"
                },
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
            )
            if (record != null) {
                Text(
                    record.name,
                    style = Magnolia.type.bodyStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TagSummary(record)
            }
        }
        if (record != null) {
            Text(
                elapsedSince(record.start),
                style = Magnolia.type.displayLg,
                color = Magnolia.colors.accent.full,
            )
        }
    }
}

@Composable
fun RunningIndicator(
    record: Record,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier =
            modifier
                .clip(Radius.shapeSm)
                .clickable(onClick = onClick)
                .padding(horizontal = Space.s3, vertical = Space.s1),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            record.tags.firstOrNull()?.let {
                TagDot(it)
                Spacer(Modifier.width(Space.s1))
            }
            Text(
                record.name,
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp),
            )
        }
        Text(
            elapsedSince(record.start),
            style = Magnolia.type.bodyStrong,
            color = Magnolia.colors.accent.full,
        )
    }
}

@Composable
private fun TagSummary(record: Record) {
    if (record.tags.isEmpty()) return

    Row(
        horizontalArrangement = Arrangement.spacedBy(Space.s1),
        modifier = Modifier.padding(top = Space.s1),
    ) {
        record.tags.take(DRAWER_TAG_LIMIT).forEach { TagChip(it) }
        val hidden = record.tags.size - DRAWER_TAG_LIMIT
        if (hidden > 0) {
            Text(
                "+$hidden",
                style = Magnolia.type.caption,
                color = Magnolia.colors.textSubtle,
            )
        }
    }
}
