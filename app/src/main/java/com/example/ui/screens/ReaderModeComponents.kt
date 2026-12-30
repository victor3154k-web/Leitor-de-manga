package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.WidthFull
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ImageFitMode
import com.example.data.model.ReadingMode
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentWhite
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorTone
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceCardSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderModeBottomSheet(
  readingMode: ReadingMode,
  imageFitMode: ImageFitMode,
  isRtl: Boolean,
  onSelectReadingMode: (ReadingMode) -> Unit,
  onSelectFitMode: (ImageFitMode) -> Unit,
  onToggleRtl: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = SurfaceCard,
    contentColor = TextPrimary,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp),
    ) {
      Text(
        text = stringResource(R.string.reading_mode_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
      Spacer(modifier = Modifier.height(12.dp))

      val modes =
        listOf(
          Triple(
            ReadingMode.HORIZONTAL_SINGLE,
            R.string.reading_mode_horizontal,
            R.string.reading_mode_horizontal_desc,
          ) to Icons.Rounded.CropFree,
          Triple(
            ReadingMode.VERTICAL_CONTINUOUS,
            R.string.reading_mode_vertical,
            R.string.reading_mode_vertical_desc,
          ) to Icons.Rounded.ViewAgenda,
          Triple(
            ReadingMode.DOUBLE_PAGE,
            R.string.reading_mode_double,
            R.string.reading_mode_double_desc,
          ) to Icons.AutoMirrored.Rounded.MenuBook,
        )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        modes.forEach { (meta, icon) ->
          val (mode, titleRes, descRes) = meta
          val selected = mode == readingMode
          Surface(
            onClick = { onSelectReadingMode(mode) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) SurfaceCardElevated else SurfaceCardSubtle,
            border = BorderStroke(1.dp, if (selected) AccentWhite else BorderSubtle),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("reader_mode_${mode.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) AccentWhite else AccentSilver,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(titleRes),
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                  color = if (selected) AccentWhite else TextPrimary,
                )
                Text(
                  text = stringResource(descRes),
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                )
              }
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = AccentWhite,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }

      HorizontalDivider(
        modifier = Modifier.padding(vertical = 16.dp),
        color = BorderHairline,
      )

      Text(
        text = stringResource(R.string.fit_mode_title).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = AccentSilver,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FitOptionChip(
          label = stringResource(R.string.fit_mode_screen),
          icon = Icons.Rounded.FitScreen,
          selected = imageFitMode == ImageFitMode.FIT_SCREEN,
          onClick = { onSelectFitMode(ImageFitMode.FIT_SCREEN) },
          modifier = Modifier.weight(1f).testTag("fit_mode_screen"),
        )
        FitOptionChip(
          label = stringResource(R.string.fit_mode_width),
          icon = Icons.Rounded.WidthFull,
          selected = imageFitMode == ImageFitMode.FIT_WIDTH,
          onClick = { onSelectFitMode(ImageFitMode.FIT_WIDTH) },
          modifier = Modifier.weight(1f).testTag("fit_mode_width"),
        )
        FitOptionChip(
          label = stringResource(R.string.fit_mode_height),
          icon = Icons.Rounded.Height,
          selected = imageFitMode == ImageFitMode.FIT_HEIGHT,
          onClick = { onSelectFitMode(ImageFitMode.FIT_HEIGHT) },
          modifier = Modifier.weight(1f).testTag("fit_mode_height"),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onToggleRtl(!isRtl) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
          Text(
            text = stringResource(R.string.settings_reading_direction),
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
          )
          Text(
            text =
              if (readingMode == ReadingMode.VERTICAL_CONTINUOUS) {
                stringResource(R.string.reader_rtl_vertical_note)
              } else {
                stringResource(if (isRtl) R.string.settings_rtl else R.string.settings_ltr)
              },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
        Switch(
          checked = isRtl,
          onCheckedChange = onToggleRtl,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = TextOnAccent,
              checkedTrackColor = AccentWhite,
              uncheckedThumbColor = TextSecondary,
              uncheckedTrackColor = SurfaceCardSubtle,
              uncheckedBorderColor = BorderStrong,
            ),
        )
      }
    }
  }
}

@Composable
private fun FitOptionChip(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) AccentWhite else SurfaceCardSubtle,
    border = BorderStroke(1.dp, if (selected) AccentWhite else BorderSubtle),
    modifier = modifier.heightIn(min = 56.dp),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) TextOnAccent else AccentSilver,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) TextOnAccent else TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun JumpToPageDialog(
  currentPage: Int,
  totalPages: Int,
  onJumpToPage: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val safeTotal = totalPages.coerceAtLeast(1)
  var input by remember(currentPage) { mutableStateOf((currentPage + 1).toString()) }
  var hasError by remember { mutableStateOf(false) }
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    runCatching { focusRequester.requestFocus() }
  }

  val submit = {
    val parsed = input.trim().toIntOrNull()
    if (parsed != null && parsed in 1..safeTotal) {
      onJumpToPage(parsed - 1)
    } else {
      hasError = true
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(
        text = stringResource(R.string.jump_to_page_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = input,
          onValueChange = { value ->
            input = value.filter { it.isDigit() }
            hasError = false
          },
          label = { Text(stringResource(R.string.jump_to_page_hint, safeTotal)) },
          singleLine = true,
          isError = hasError,
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Number,
              imeAction = ImeAction.Go,
            ),
          keyboardActions = KeyboardActions(onGo = { submit() }),
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = AccentWhite,
              unfocusedBorderColor = BorderSubtle,
              focusedLabelColor = AccentWhite,
              unfocusedLabelColor = TextSecondary,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
              cursorColor = AccentWhite,
              errorBorderColor = ErrorTone,
              errorLabelColor = ErrorTone,
            ),
          modifier =
            Modifier.fillMaxWidth()
              .focusRequester(focusRequester)
              .testTag("jump_page_input"),
        )
        if (hasError) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.jump_to_page_invalid, safeTotal),
            style = MaterialTheme.typography.bodySmall,
            color = ErrorTone,
          )
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel), color = TextSecondary)
      }
    },
    confirmButton = {
      Button(
        onClick = submit,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
        modifier = Modifier.testTag("jump_page_confirm_button"),
      ) {
        Text(stringResource(R.string.jump_to_page_go), fontWeight = FontWeight.Bold)
      }
    },
  )
}
