package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AlarmRed
import com.example.ui.theme.ClockMonoFontFamily
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.GoldenVip
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PerfectMint

@Composable
fun TeacherResignationTracker(
    currentNight: Int,
    completedCount: Int = (currentNight - 1).coerceIn(0, 10),
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safeNight = currentNight.coerceIn(1, 10)
    val frac = (completedCount.coerceIn(0, 10) / 10f).coerceIn(0f, 1f)
    val pct = (frac * 100f).toInt()
    val accent = when {
        frac >= 0.8f -> AlarmRed
        frac >= 0.4f -> GoldenVip
        else -> PerfectMint
    }

    Surface(
        shape = if (isCompact) RoundedCornerShape(50) else RoundedCornerShape(16.dp),
        color = MidnightSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.72f)),
        modifier = modifier
    ) {
        if (isCompact) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "QUIT: $safeNight/10",
                    style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 11.sp, color = accent)
                )
                LinearProgressIndicator(
                    progress = { frac.coerceAtLeast(0.05f) },
                    color = accent,
                    trackColor = MidnightDeep,
                    modifier = Modifier
                        .width(48.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.resignation_tracker_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Text(
                        text = stringResource(R.string.resignation_tracker_format, safeNight, pct),
                        style = TextStyle(fontFamily = ClockMonoFontFamily, fontSize = 11.sp, color = CreamWhite)
                    )
                }
                LinearProgressIndicator(
                    progress = { frac.coerceAtLeast(0.04f) },
                    color = accent,
                    trackColor = MidnightDeep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }
    }
}

@Composable
fun HighStakesWarningPill(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = AlarmRed.copy(alpha = 0.22f),
        border = BorderStroke(1.2.dp, AlarmRed.copy(alpha = 0.80f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = AlarmRed,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = stringResource(R.string.high_stakes_warning),
                style = MaterialTheme.typography.labelSmall,
                color = CreamWhite.copy(alpha = 0.94f)
            )
        }
    }
}
