package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookEntity
import com.example.data.local.SavedPasswordEntry
import com.example.data.model.AppSettings
import com.example.data.model.SortOption
import com.example.ui.FormatUtils
import com.example.ui.PasswordPromptState
import com.example.ui.theme.AccentContainer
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

@Composable
fun PasswordUnlockDialog(
  state: PasswordPromptState,
  onUnlock: (String) -> Unit,
  onCancel: () -> Unit,
) {
  var password by remember(state.bookUri) { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) {
    runCatching { focusRequester.requestFocus() }
  }

  AlertDialog(
    onDismissRequest = { if (!state.isVerifying) onCancel() },
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    icon = {
      Box(
        modifier =
          Modifier.size(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AccentContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = AccentWhite,
          modifier = Modifier.size(24.dp),
        )
      }
    },
    title = {
      Text(
        text = stringResource(R.string.password_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = stringResource(R.string.password_desc, state.displayName),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text(stringResource(R.string.password_label)) },
          singleLine = true,
          enabled = !state.isVerifying,
          isError = state.errorMessage != null,
          visualTransformation =
            if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done,
            ),
          keyboardActions =
            KeyboardActions(onDone = { if (!state.isVerifying) onUnlock(password) }),
          trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
              Icon(
                imageVector =
                  if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = stringResource(R.string.password_show),
                tint = TextSecondary,
              )
            }
          },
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
              .testTag("password_input"),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.padding(top = 6.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable(enabled = !state.isVerifying) { showPassword = !showPassword }
              .padding(end = 8.dp),
        ) {
          Checkbox(
            checked = showPassword,
            onCheckedChange = { showPassword = it },
            enabled = !state.isVerifying,
            colors =
              CheckboxDefaults.colors(
                checkedColor = AccentWhite,
                uncheckedColor = TextSecondary,
                checkmarkColor = TextOnAccent,
              ),
          )
          Text(
            text = stringResource(R.string.password_show),
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
          )
        }
        if (state.isVerifying) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = AccentWhite,
            )
            Text(
              text = stringResource(R.string.password_checking),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        } else if (state.errorMessage != null) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = state.errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = ErrorTone,
          )
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = onCancel,
        enabled = !state.isVerifying,
        modifier = Modifier.testTag("password_cancel_button"),
      ) {
        Text(text = stringResource(R.string.action_cancel), color = TextSecondary)
      }
    },
    confirmButton = {
      Button(
        onClick = { onUnlock(password) },
        enabled = !state.isVerifying,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
        modifier = Modifier.testTag("password_unlock_button"),
      ) {
        Text(
          text = stringResource(R.string.action_unlock),
          fontWeight = FontWeight.Bold,
        )
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortBottomSheet(
  selectedOption: SortOption,
  onSelect: (SortOption) -> Unit,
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
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Text(
        text = stringResource(R.string.sort_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
      )
      Spacer(modifier = Modifier.height(4.dp))
      val options =
        listOf(
          SortOption.RECENT to R.string.sort_recent,
          SortOption.NAME_ASC to R.string.sort_name_asc,
          SortOption.NAME_DESC to R.string.sort_name_desc,
          SortOption.ADDED to R.string.sort_added,
          SortOption.PAGES to R.string.sort_pages,
          SortOption.PROGRESS to R.string.sort_progress,
        )
      options.forEach { (option, labelRes) ->
        val isSelected = option == selectedOption
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 52.dp)
              .clickable { onSelect(option) }
              .padding(horizontal = 24.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            color = if (isSelected) AccentWhite else TextSecondary,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
          )
          if (isSelected) {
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBottomSheet(
  historyBooks: List<BookEntity>,
  onOpenBook: (BookEntity) -> Unit,
  onClearHistory: () -> Unit,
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
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.History,
          contentDescription = null,
          tint = AccentWhite,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.history_title),
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          modifier = Modifier.weight(1f),
        )
        if (historyBooks.isNotEmpty()) {
          TextButton(onClick = onClearHistory) {
            Text(stringResource(R.string.action_clear), color = AccentSilver)
          }
        }
      }

      if (historyBooks.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.history_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
        ) {
          items(historyBooks, key = { it.uri }) { book ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable { onOpenBook(book) }
                  .padding(horizontal = 20.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CoverThumbnail(
                coverPath = book.coverPath,
                isEncrypted = book.isEncrypted,
                contentDescription = book.displayName,
                modifier = Modifier.width(42.dp).height(58.dp).clip(RoundedCornerShape(8.dp)),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = book.displayName,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = buildBookSubtitle(book) + " • " + FormatUtils.formatDate(book.lastOpenedAt),
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
  settings: AppSettings,
  cacheSizeBytes: Long,
  savedPasswords: List<SavedPasswordEntry>,
  passwordFilePath: String,
  onToggleRtl: (Boolean) -> Unit,
  onToggleTapEdges: (Boolean) -> Unit,
  onToggleKeepScreenOn: (Boolean) -> Unit,
  onTogglePureBlackBg: (Boolean) -> Unit,
  onRescanAll: () -> Unit,
  onRemovePassword: (SavedPasswordEntry) -> Unit,
  onClearPasswords: () -> Unit,
  onClearCaches: () -> Unit,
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
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.settings_section_reader).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = AccentSilver,
      )
      Spacer(modifier = Modifier.height(6.dp))

      SettingsSwitchRow(
        title = stringResource(R.string.settings_reading_direction),
        subtitle =
          stringResource(
            if (settings.isRtl) R.string.settings_rtl else R.string.settings_ltr
          ),
        checked = settings.isRtl,
        onCheckedChange = onToggleRtl,
      )
      SettingsSwitchRow(
        title = stringResource(R.string.settings_tap_edges),
        subtitle = null,
        checked = settings.tapEdgesToTurn,
        onCheckedChange = onToggleTapEdges,
      )
      SettingsSwitchRow(
        title = stringResource(R.string.settings_keep_screen_on),
        subtitle = null,
        checked = settings.keepScreenOn,
        onCheckedChange = onToggleKeepScreenOn,
      )
      SettingsSwitchRow(
        title = stringResource(R.string.settings_reader_bg),
        subtitle =
          stringResource(
            if (settings.usePureBlackReaderBg) R.string.settings_bg_black
            else R.string.settings_bg_dark_gray
          ),
        checked = settings.usePureBlackReaderBg,
        onCheckedChange = onTogglePureBlackBg,
      )

      HorizontalDivider(
        modifier = Modifier.padding(vertical = 14.dp),
        color = BorderHairline,
      )

      // Saved passwords section (files/senhas.txt in app's private data folder)
      Text(
        text = stringResource(R.string.settings_section_passwords).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = AccentSilver,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.settings_passwords_file_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = passwordFilePath,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
        color = TextMuted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(10.dp))

      if (savedPasswords.isEmpty()) {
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
              imageVector = Icons.Rounded.Key,
              contentDescription = null,
              tint = TextMuted,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.settings_passwords_count_zero),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          savedPasswords.take(6).forEach { entry ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = SurfaceCardSubtle,
              border = BorderStroke(1.dp, BorderSubtle),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Key,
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
                  Text(
                    text = "•".repeat(entry.password.length.coerceIn(4, 12)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                  )
                }
                IconButton(onClick = { onRemovePassword(entry) }) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.action_remove),
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
          TextButton(
            onClick = onClearPasswords,
            modifier = Modifier.align(Alignment.End).testTag("clear_passwords_button"),
          ) {
            Text(stringResource(R.string.settings_passwords_clear), color = ErrorTone)
          }
        }
      }

      HorizontalDivider(
        modifier = Modifier.padding(vertical = 14.dp),
        color = BorderHairline,
      )

      Text(
        text = stringResource(R.string.settings_section_storage).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = AccentSilver,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        onClick = onRescanAll,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.dp, BorderStrong),
        modifier = Modifier.fillMaxWidth().testTag("rescan_all_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.TravelExplore,
            contentDescription = null,
            tint = AccentWhite,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_rescan_all),
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
            Text(
              text = stringResource(R.string.settings_rescan_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Surface(
        onClick = onClearCaches,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardSubtle,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth().testTag("clear_cache_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteSweep,
            contentDescription = null,
            tint = AccentSilver,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_clear_cache),
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
            Text(
              text =
                stringResource(
                  R.string.settings_cache_size,
                  FormatUtils.formatFileSize(cacheSizeBytes),
                ),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = stringResource(R.string.settings_about_text),
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted,
      )
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  title: String,
  subtitle: String?,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable { onCheckedChange(!checked) }
        .padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = TextPrimary,
      )
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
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

@Composable
fun BookInfoDialog(
  book: BookEntity,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(
        text = stringResource(R.string.info_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = book.displayName,
          style = MaterialTheme.typography.titleMedium,
          color = AccentWhite,
        )
        InfoRow(
          label = stringResource(R.string.info_pages),
          value = if (book.pageCount > 0) book.pageCount.toString() else "—",
        )
        InfoRow(
          label = stringResource(R.string.info_progress),
          value =
            if (book.pageCount > 0 && book.lastOpenedAt > 0L) {
              "${book.lastPageIndex + 1} / ${book.pageCount}"
            } else {
              stringResource(R.string.book_unopened)
            },
        )
        InfoRow(
          label = stringResource(R.string.info_size),
          value = FormatUtils.formatFileSize(book.fileSizeBytes),
        )
        InfoRow(
          label = stringResource(R.string.info_encrypted),
          value = stringResource(if (book.isEncrypted) R.string.info_yes else R.string.info_no),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
      ) {
        Text(stringResource(R.string.action_close), fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun InfoRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
  }
}

@Composable
fun ErrorAlertDialog(
  message: String,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    icon = {
      Icon(
        imageVector = Icons.Rounded.ErrorOutline,
        contentDescription = null,
        tint = ErrorTone,
        modifier = Modifier.size(30.dp),
      )
    },
    text = {
      Text(
        text = message,
        style = MaterialTheme.typography.bodyLarge,
        color = TextPrimary,
      )
    },
    confirmButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderStrong),
      ) {
        Text(stringResource(R.string.action_close), color = TextPrimary)
      }
    },
  )
}

@Composable
fun FolderPermissionDialog(
  onAllow: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    icon = {
      Box(
        modifier =
          Modifier.size(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AccentContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.TravelExplore,
          contentDescription = null,
          tint = AccentWhite,
          modifier = Modifier.size(24.dp),
        )
      }
    },
    title = {
      Text(
        text = stringResource(R.string.permission_folder_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.permission_folder_desc),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("permission_later_button"),
      ) {
        Text(stringResource(R.string.permission_folder_later), color = TextSecondary)
      }
    },
    confirmButton = {
      Button(
        onClick = onAllow,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
        modifier = Modifier.testTag("permission_allow_button"),
      ) {
        Text(stringResource(R.string.permission_folder_allow), fontWeight = FontWeight.Bold)
      }
    },
  )
}
