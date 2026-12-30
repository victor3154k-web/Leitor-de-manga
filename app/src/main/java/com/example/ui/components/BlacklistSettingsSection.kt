package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BlacklistEntity
import com.example.ui.FormatUtils
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentWhite
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorTone
import com.example.ui.theme.SurfaceCardSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BlacklistSettingsSection(
  entries: List<BlacklistEntity>,
  onRestore: (BlacklistEntity) -> Unit,
  onClearAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth().testTag("blacklist_section")) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.settings_section_blacklist).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = AccentSilver,
      )
      if (entries.isNotEmpty()) {
        Text(
          text =
            if (entries.size == 1) stringResource(R.string.settings_blacklist_count_one)
            else stringResource(R.string.settings_blacklist_count_many, entries.size),
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.settings_blacklist_hint),
      style = MaterialTheme.typography.bodySmall,
      color = TextSecondary,
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (entries.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCardSubtle,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.VisibilityOff,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.settings_blacklist_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        entries.forEach { entry ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = SurfaceCardSubtle,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = null,
                tint = AccentSilver,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = entry.displayName,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (entry.fileSizeBytes > 0L) {
                  Text(
                    text = FormatUtils.formatFileSize(entry.fileSizeBytes),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                  )
                }
              }
              TextButton(
                onClick = { onRestore(entry) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("blacklist_restore_button"),
              ) {
                Text(
                  text = stringResource(R.string.action_blacklist_restore),
                  color = AccentWhite,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
        TextButton(
          onClick = onClearAll,
          modifier =
            Modifier.align(Alignment.End)
              .heightIn(min = 48.dp)
              .testTag("blacklist_clear_button"),
        ) {
          Text(
            text = stringResource(R.string.settings_blacklist_clear),
            color = ErrorTone,
          )
        }
      }
    }
  }
}
