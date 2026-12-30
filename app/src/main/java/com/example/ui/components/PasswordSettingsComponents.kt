package com.example.ui.components

import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ParsedImportPreview
import com.example.data.local.PasswordStoreStatus
import com.example.data.local.SavedPasswordEntry
import com.example.data.model.PasswordStorageMode
import com.example.ui.theme.AccentContainer
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentWhite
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
fun PasswordManagementSection(
  status: PasswordStoreStatus,
  savedPasswords: List<SavedPasswordEntry>,
  onSwitchToProtected: () -> Unit,
  onRequestSwitchToPublic: () -> Unit,
  onChangePublicFolder: () -> Unit,
  onUpdatePublicFileName: (String) -> Unit,
  onOpenLegacyMigration: () -> Unit,
  onResetKeystore: () -> Unit,
  onImportPasswords: () -> Unit,
  onRequestExportPasswords: () -> Unit,
  onRemovePassword: (SavedPasswordEntry) -> Unit,
  onClearPasswords: () -> Unit,
) {
  var editingFileName by remember(status.publicFileName) { mutableStateOf(status.publicFileName) }

  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = stringResource(R.string.settings_section_passwords).uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = AccentSilver,
    )
    Spacer(modifier = Modifier.height(10.dp))

    // Mode selector: Protected (default) vs Public plaintext file (opt-in)
    ModeOptionCard(
      title = stringResource(R.string.pwd_mode_protected),
      description = stringResource(R.string.pwd_mode_protected_desc),
      icon = Icons.Rounded.Lock,
      selected = status.mode == PasswordStorageMode.PROTECTED,
      badge = null,
      onClick = {
        if (status.mode != PasswordStorageMode.PROTECTED) {
          onSwitchToProtected()
        }
      },
      modifier = Modifier.testTag("pwd_mode_protected_option"),
    )
    Spacer(modifier = Modifier.height(8.dp))
    ModeOptionCard(
      title = stringResource(R.string.pwd_mode_public),
      description = stringResource(R.string.pwd_mode_public_desc),
      icon = Icons.Rounded.LockOpen,
      selected = status.mode == PasswordStorageMode.PUBLIC_FILE,
      badge = stringResource(R.string.pwd_public_badge),
      onClick = {
        if (status.mode != PasswordStorageMode.PUBLIC_FILE) {
          onRequestSwitchToPublic()
        }
      },
      modifier = Modifier.testTag("pwd_mode_public_option"),
    )

    // Public plaintext file configuration
    if (status.mode == PasswordStorageMode.PUBLIC_FILE) {
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCardSubtle,
        border = BorderStroke(1.dp, BorderStrong),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          val folderLabel =
            status.publicTreeUri?.let { runCatching { Uri.parse(it).lastPathSegment }.getOrNull() }
              ?: stringResource(R.string.pwd_public_folder_none)
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.FolderOpen,
              contentDescription = null,
              tint = AccentSilver,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = folderLabel,
              style = MaterialTheme.typography.bodySmall,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            TextButton(
              onClick = onChangePublicFolder,
              modifier = Modifier.testTag("pwd_public_change_folder_button"),
            ) {
              Text(
                text =
                  stringResource(
                    if (status.publicTreeUri == null) R.string.pwd_public_folder_choose
                    else R.string.pwd_public_folder_change
                  ),
                color = AccentWhite,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = editingFileName,
              onValueChange = { editingFileName = it },
              label = { Text(stringResource(R.string.pwd_public_filename_label)) },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = AccentWhite,
                  unfocusedBorderColor = BorderSubtle,
                  focusedLabelColor = AccentWhite,
                  unfocusedLabelColor = TextSecondary,
                  focusedTextColor = TextPrimary,
                  unfocusedTextColor = TextPrimary,
                  cursorColor = AccentWhite,
                ),
              modifier = Modifier.weight(1f).testTag("pwd_public_filename_input"),
            )
            OutlinedButton(
              onClick = { onUpdatePublicFileName(editingFileName) },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, BorderStrong),
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text(stringResource(R.string.pwd_public_filename_save), color = TextPrimary)
            }
          }
        }
      }
    }

    // Warning banner (Keystore failure / SAF loss / UTF-8 issue)
    if (!status.warningMessage.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.dp, ErrorTone.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = ErrorTone,
              modifier = Modifier.size(18.dp).padding(top = 2.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = status.warningMessage,
              style = MaterialTheme.typography.bodySmall,
              color = TextPrimary,
            )
          }
          if (status.mode == PasswordStorageMode.PROTECTED) {
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
              onClick = onResetKeystore,
              modifier = Modifier.align(Alignment.End),
            ) {
              Text(stringResource(R.string.pwd_keystore_reset_btn), color = ErrorTone)
            }
          }
        }
      }
    }

    // Legacy files/senhas.txt migration notice
    if (status.legacyFileCount > 0) {
      Spacer(modifier = Modifier.height(10.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.dp, BorderStrong),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.pwd_legacy_banner_title, status.legacyFileCount),
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = TextPrimary,
            )
            Text(
              text = stringResource(R.string.pwd_legacy_banner_desc),
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = onOpenLegacyMigration,
            shape = RoundedCornerShape(10.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = AccentWhite,
                contentColor = TextOnAccent,
              ),
            modifier = Modifier.heightIn(min = 48.dp).testTag("pwd_legacy_migrate_button"),
          ) {
            Text(stringResource(R.string.pwd_legacy_migrate_btn), fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Import & Export buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = onImportPasswords,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderStrong),
        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pwd_import_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.FileUpload,
          contentDescription = null,
          tint = AccentWhite,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.pwd_import_btn),
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      OutlinedButton(
        onClick = onRequestExportPasswords,
        enabled = savedPasswords.isNotEmpty(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pwd_export_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.FileDownload,
          contentDescription = null,
          tint = if (savedPasswords.isNotEmpty()) AccentWhite else TextMuted,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.pwd_export_btn),
          color = if (savedPasswords.isNotEmpty()) TextPrimary else TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Saved password entries list (always masked)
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
  }
}

@Composable
private fun ModeOptionCard(
  title: String,
  description: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  badge: String?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) SurfaceCardElevated else SurfaceCardSubtle,
    border = BorderStroke(1.dp, if (selected) AccentWhite else BorderSubtle),
    modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AccentWhite else AccentContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) TextOnAccent else AccentSilver,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
          )
          if (badge != null) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = AccentContainer,
            ) {
              Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = ErrorTone,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Text(
          text = description,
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

@Composable
fun PublicPlaintextConfirmDialog(
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  var acknowledged by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    icon = {
      Icon(
        imageVector = Icons.Rounded.WarningAmber,
        contentDescription = null,
        tint = ErrorTone,
        modifier = Modifier.size(30.dp),
      )
    },
    title = {
      Text(
        text = stringResource(R.string.pwd_public_confirm_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = stringResource(R.string.pwd_public_confirm_body),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable { acknowledged = !acknowledged }
              .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = acknowledged,
            onCheckedChange = { acknowledged = it },
            colors =
              CheckboxDefaults.colors(
                checkedColor = AccentWhite,
                uncheckedColor = TextSecondary,
                checkmarkColor = TextOnAccent,
              ),
          )
          Text(
            text = stringResource(R.string.pwd_public_confirm_checkbox),
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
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
        onClick = onConfirm,
        enabled = acknowledged,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
        modifier = Modifier.testTag("pwd_public_confirm_accept"),
      ) {
        Text(stringResource(R.string.pwd_public_confirm_accept), fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
fun LegacyMigrationDialog(
  legacyCount: Int,
  onMigrate: (deleteLegacyAfter: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  var deleteAfter by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(
        text = stringResource(R.string.pwd_legacy_dialog_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = stringResource(R.string.pwd_legacy_dialog_desc, legacyCount),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable { deleteAfter = !deleteAfter }
              .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = deleteAfter,
            onCheckedChange = { deleteAfter = it },
            colors =
              CheckboxDefaults.colors(
                checkedColor = AccentWhite,
                uncheckedColor = TextSecondary,
                checkmarkColor = TextOnAccent,
              ),
          )
          Text(
            text = stringResource(R.string.pwd_legacy_delete_checkbox),
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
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
        onClick = { onMigrate(deleteAfter) },
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
      ) {
        Text(stringResource(R.string.pwd_legacy_migrate_btn), fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
fun ImportPasswordsPreviewDialog(
  preview: ParsedImportPreview,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  var revealPasswords by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(
        text = stringResource(R.string.pwd_import_preview_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CountChip(
            text = stringResource(R.string.pwd_import_summary_new, preview.newEntries.size),
            highlight = preview.newEntries.isNotEmpty(),
          )
          CountChip(
            text = stringResource(R.string.pwd_import_summary_dup, preview.duplicateCount),
            highlight = false,
          )
          CountChip(
            text = stringResource(R.string.pwd_import_summary_invalid, preview.invalidCount),
            highlight = false,
          )
        }

        if (preview.newEntries.isEmpty()) {
          Text(
            text = stringResource(R.string.pwd_import_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        } else {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { revealPasswords = !revealPasswords }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = revealPasswords,
              onCheckedChange = { revealPasswords = it },
              colors =
                CheckboxDefaults.colors(
                  checkedColor = AccentWhite,
                  uncheckedColor = TextSecondary,
                  checkmarkColor = TextOnAccent,
                ),
            )
            Text(
              text = stringResource(R.string.pwd_import_reveal),
              style = MaterialTheme.typography.bodySmall,
              color = TextPrimary,
            )
          }

          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(preview.newEntries.take(50)) { entry ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceCardSubtle,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                  Text(
                    text = entry.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text =
                      if (revealPasswords) entry.password
                      else "•".repeat(entry.password.length.coerceIn(4, 12)),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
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
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel), color = TextSecondary)
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        enabled = preview.newEntries.isNotEmpty(),
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
        modifier = Modifier.testTag("pwd_import_confirm_button"),
      ) {
        Text(
          text = stringResource(R.string.pwd_import_confirm, preview.newEntries.size),
          fontWeight = FontWeight.Bold,
        )
      }
    },
  )
}

@Composable
private fun CountChip(text: String, highlight: Boolean) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = if (highlight) AccentWhite else SurfaceCardSubtle,
    border = BorderStroke(1.dp, if (highlight) AccentWhite else BorderSubtle),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = if (highlight) TextOnAccent else TextSecondary,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun ExportPasswordsConfirmDialog(
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceCard,
    shape = RoundedCornerShape(22.dp),
    icon = {
      Icon(
        imageVector = Icons.Rounded.WarningAmber,
        contentDescription = null,
        tint = ErrorTone,
        modifier = Modifier.size(28.dp),
      )
    },
    title = {
      Text(
        text = stringResource(R.string.pwd_export_confirm_title),
        style = MaterialTheme.typography.titleLarge,
        color = TextPrimary,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.pwd_export_confirm_desc),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel), color = TextSecondary)
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
      ) {
        Text(stringResource(R.string.action_confirm), fontWeight = FontWeight.Bold)
      }
    },
  )
}
