package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookEntity
import com.example.data.local.FolderEntity
import com.example.ui.FormatUtils
import com.example.ui.theme.AccentContainer
import com.example.ui.theme.AccentContainerSoft
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentWhite
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorTone
import com.example.ui.theme.StarActive
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.SurfaceCardSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val CardBottomScrimBrush =
  Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color(0xB3000000)),
  )

@Composable
fun ActionPillButton(
  text: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  emphasized: Boolean = false,
  isSpinning: Boolean = false,
) {
  val rotationState =
    if (isSpinning) {
      val transition = rememberInfiniteTransition(label = "pill_spin")
      transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "pill_angle",
      )
    } else {
      null
    }

  val containerColor = if (emphasized) AccentWhite else SurfaceCard
  val contentColor = if (emphasized) TextOnAccent else TextPrimary
  val border = if (emphasized) null else BorderStroke(1.dp, BorderSubtle)

  Surface(
    onClick = onClick,
    modifier = modifier.height(48.dp),
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = border,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (emphasized) TextOnAccent else AccentSilver,
        modifier =
          Modifier.size(18.dp).graphicsLayer {
            rotationZ = rotationState?.value ?: 0f
          },
      )
      Text(
        text = text,
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Medium,
          ),
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun ActionIconPillButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isSpinning: Boolean = false,
) {
  val rotationState =
    if (isSpinning) {
      val transition = rememberInfiniteTransition(label = "refresh_spin")
      transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "refresh_angle",
      )
    } else {
      null
    }

  Surface(
    onClick = onClick,
    modifier = modifier.size(48.dp),
    shape = RoundedCornerShape(14.dp),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (isSpinning) AccentWhite else AccentSilver,
        modifier =
          Modifier.size(21.dp).graphicsLayer {
            rotationZ = rotationState?.value ?: 0f
          },
      )
    }
  }
}

/**
 * Distinctive architectural monochrome stacked-pages emblem for empty states.
 */
@Composable
fun EditorialEmblem(
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.size(120.dp),
    contentAlignment = Alignment.Center,
  ) {
    // Back tilted page silhouette
    Surface(
      modifier = Modifier.size(width = 68.dp, height = 84.dp).offset(x = (-10).dp, y = (-2).dp).rotate(-9f),
      shape = RoundedCornerShape(14.dp),
      color = SurfaceCardSubtle,
      border = BorderStroke(1.dp, BorderSubtle),
    ) {}
    // Middle tilted page silhouette
    Surface(
      modifier = Modifier.size(width = 68.dp, height = 84.dp).offset(x = 9.dp, y = 2.dp).rotate(7f),
      shape = RoundedCornerShape(14.dp),
      color = SurfaceCard,
      border = BorderStroke(1.dp, BorderStrong),
    ) {}
    // Front primary card with crisp white glyph
    Surface(
      modifier = Modifier.size(width = 72.dp, height = 88.dp),
      shape = RoundedCornerShape(16.dp),
      color = SurfaceCardElevated,
      border = BorderStroke(1.dp, AccentSilver.copy(alpha = 0.5f)),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = AccentWhite,
          modifier = Modifier.size(34.dp),
        )
      }
    }
  }
}

@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  description: String,
  modifier: Modifier = Modifier,
  primaryButtonText: String? = null,
  onPrimaryClick: (() -> Unit)? = null,
  secondaryButtonText: String? = null,
  onSecondaryClick: (() -> Unit)? = null,
  primaryTestTag: String = "empty_primary_button",
  secondaryTestTag: String = "empty_secondary_button",
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    EditorialEmblem(icon = icon)
    Spacer(modifier = Modifier.height(22.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      color = TextPrimary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = description,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 310.dp),
    )
    if (primaryButtonText != null && onPrimaryClick != null) {
      Spacer(modifier = Modifier.height(28.dp))
      Button(
        onClick = onPrimaryClick,
        modifier = Modifier.height(52.dp).widthIn(min = 216.dp).testTag(primaryTestTag),
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = AccentWhite,
            contentColor = TextOnAccent,
          ),
        contentPadding = PaddingValues(horizontal = 28.dp),
      ) {
        Text(
          text = primaryButtonText,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
    if (secondaryButtonText != null && onSecondaryClick != null) {
      Spacer(modifier = Modifier.height(12.dp))
      Surface(
        onClick = onSecondaryClick,
        modifier = Modifier.height(48.dp).widthIn(min = 184.dp).testTag(secondaryTestTag),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderStrong),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 24.dp),
        ) {
          Text(
            text = secondaryButtonText,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
        }
      }
    }
  }
}

@Composable
fun CoverThumbnail(
  coverPath: String?,
  isEncrypted: Boolean,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val cachedInitial = remember(coverPath) {
    if (coverPath.isNullOrBlank()) null else CoverBitmapCache.get(coverPath)
  }
  val imageBitmap by
    produceState<ImageBitmap?>(initialValue = cachedInitial, coverPath) {
      if (coverPath.isNullOrBlank()) {
        value = null
      } else {
        val hit = CoverBitmapCache.get(coverPath)
        if (hit != null) {
          value = hit
        } else {
          value = withContext(Dispatchers.IO) { CoverBitmapCache.decodeAndPut(coverPath) }
        }
      }
    }

  Box(
    modifier = modifier.background(AccentContainerSoft),
    contentAlignment = Alignment.Center,
  ) {
    when {
      imageBitmap != null -> {
        Image(
          bitmap = imageBitmap!!,
          contentDescription = contentDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      isEncrypted -> {
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(AccentContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = stringResource(R.string.book_encrypted_label),
            tint = AccentWhite,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      else -> {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.MenuBook,
          contentDescription = contentDescription,
          tint = TextMuted,
          modifier = Modifier.size(32.dp),
        )
      }
    }
  }
}

@Composable
fun BookGridCard(
  book: BookEntity,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onShowInfo: () -> Unit,
  onBlacklist: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }
  val progressFraction =
    if (book.pageCount > 1 && book.lastOpenedAt > 0L) {
      ((book.lastPageIndex + 1).toFloat() / book.pageCount.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }

  Surface(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().testTag("book_card_grid"),
    shape = RoundedCornerShape(16.dp),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
  ) {
    Column {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
      ) {
        CoverThumbnail(
          coverPath = book.coverPath,
          isEncrypted = book.isEncrypted,
          contentDescription = book.displayName,
          modifier = Modifier.fillMaxSize(),
        )

        // Subtle bottom scrim for crisp badge/progress contrast
        Box(
          modifier =
            Modifier.align(Alignment.BottomCenter)
              .fillMaxWidth()
              .height(44.dp)
              .background(CardBottomScrimBrush),
        )

        if (book.isEncrypted) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xCC121216),
            border = BorderStroke(1.dp, BorderStrong),
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = AccentWhite,
                modifier = Modifier.size(11.dp),
              )
              if (book.coverPath.isNullOrBlank()) {
                Text(
                  text = stringResource(R.string.book_encrypted_label),
                  style = MaterialTheme.typography.labelSmall,
                  color = TextPrimary,
                )
              }
            }
          }
        }

        if (book.pageCount > 0) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xB80E0E12),
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 8.dp, bottom = 10.dp),
          ) {
            Text(
              text = stringResource(R.string.book_page_single, book.pageCount),
              style = MaterialTheme.typography.labelSmall,
              color = TextPrimary,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }

        // Favorite star button with full 48.dp touch target
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.align(Alignment.TopEnd).testTag("favorite_toggle_button"),
        ) {
          Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0x9E0E0E12)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (book.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
              contentDescription =
                stringResource(
                  if (book.isFavorite) R.string.action_favorite_remove
                  else R.string.action_favorite_add
                ),
              tint = if (book.isFavorite) StarActive else AccentSilver,
              modifier = Modifier.size(17.dp),
            )
          }
        }

        if (progressFraction > 0f) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(Color(0x66000000)),
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(progressFraction)
                  .height(3.dp)
                  .background(AccentWhite),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = book.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = buildBookSubtitle(book),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Box {
          IconButton(onClick = { menuExpanded = true }) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = stringResource(R.string.action_more_options),
              tint = TextSecondary,
              modifier = Modifier.size(19.dp),
            )
          }
          BookOverflowMenu(
            expanded = menuExpanded,
            isFavorite = book.isFavorite,
            onDismiss = { menuExpanded = false },
            onOpen = {
              menuExpanded = false
              onClick()
            },
            onToggleFavorite = {
              menuExpanded = false
              onToggleFavorite()
            },
            onShowInfo = {
              menuExpanded = false
              onShowInfo()
            },
            onBlacklist = {
              menuExpanded = false
              onBlacklist()
            },
            onRemove = {
              menuExpanded = false
              onRemove()
            },
          )
        }
      }
    }
  }
}

@Composable
fun BookListCard(
  book: BookEntity,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onShowInfo: () -> Unit,
  onBlacklist: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }
  val progressFraction =
    if (book.pageCount > 1 && book.lastOpenedAt > 0L) {
      ((book.lastPageIndex + 1).toFloat() / book.pageCount.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }

  Surface(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().testTag("book_card_list"),
    shape = RoundedCornerShape(16.dp),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CoverThumbnail(
        coverPath = book.coverPath,
        isEncrypted = book.isEncrypted,
        contentDescription = book.displayName,
        modifier = Modifier.width(56.dp).height(78.dp).clip(RoundedCornerShape(10.dp)),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = book.displayName,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (book.isEncrypted) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = AccentSilver,
              modifier = Modifier.size(13.dp),
            )
          }
          Text(
            text = buildBookSubtitle(book),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (progressFraction > 0f) {
          Spacer(modifier = Modifier.height(8.dp))
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(AccentContainer),
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(progressFraction)
                  .height(3.dp)
                  .clip(CircleShape)
                  .background(AccentWhite),
            )
          }
        }
      }
      IconButton(onClick = onToggleFavorite) {
        Icon(
          imageVector = if (book.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
          contentDescription =
            stringResource(
              if (book.isFavorite) R.string.action_favorite_remove
              else R.string.action_favorite_add
            ),
          tint = if (book.isFavorite) StarActive else TextMuted,
          modifier = Modifier.size(21.dp),
        )
      }
      Box {
        IconButton(onClick = { menuExpanded = true }) {
          Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = stringResource(R.string.action_more_options),
            tint = TextSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
        BookOverflowMenu(
          expanded = menuExpanded,
          isFavorite = book.isFavorite,
          onDismiss = { menuExpanded = false },
          onOpen = {
            menuExpanded = false
            onClick()
          },
          onToggleFavorite = {
            menuExpanded = false
            onToggleFavorite()
          },
          onShowInfo = {
            menuExpanded = false
            onShowInfo()
          },
          onBlacklist = {
            menuExpanded = false
            onBlacklist()
          },
          onRemove = {
            menuExpanded = false
            onRemove()
          },
        )
      }
    }
  }
}

@Composable
private fun BookOverflowMenu(
  expanded: Boolean,
  isFavorite: Boolean,
  onDismiss: () -> Unit,
  onOpen: () -> Unit,
  onToggleFavorite: () -> Unit,
  onShowInfo: () -> Unit,
  onBlacklist: () -> Unit,
  onRemove: () -> Unit,
) {
  DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismiss,
    containerColor = SurfaceCardElevated,
  ) {
    DropdownMenuItem(
      text = { Text(stringResource(R.string.action_open), color = TextPrimary) },
      leadingIcon = {
        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = AccentWhite)
      },
      onClick = onOpen,
    )
    DropdownMenuItem(
      text = {
        Text(
          stringResource(
            if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
          ),
          color = TextPrimary,
        )
      },
      leadingIcon = {
        Icon(
          if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
          contentDescription = null,
          tint = AccentSilver,
        )
      },
      onClick = onToggleFavorite,
    )
    DropdownMenuItem(
      text = { Text(stringResource(R.string.action_info), color = TextPrimary) },
      leadingIcon = {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = TextSecondary)
      },
      onClick = onShowInfo,
    )
    DropdownMenuItem(
      text = { Text(stringResource(R.string.action_blacklist), color = TextPrimary) },
      leadingIcon = {
        Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = AccentSilver)
      },
      onClick = onBlacklist,
    )
    DropdownMenuItem(
      text = { Text(stringResource(R.string.action_remove), color = ErrorTone) },
      leadingIcon = {
        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ErrorTone)
      },
      onClick = onRemove,
    )
  }
}

@Composable
fun FolderCard(
  folder: FolderEntity,
  onClick: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().testTag("folder_card"),
    shape = RoundedCornerShape(16.dp),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AccentContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Folder,
          contentDescription = null,
          tint = AccentWhite,
          modifier = Modifier.size(24.dp),
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = folder.displayName,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text =
            when (folder.bookCount) {
              0 -> stringResource(R.string.books_count_zero)
              1 -> stringResource(R.string.books_count_one)
              else -> stringResource(R.string.books_count_many, folder.bookCount)
            },
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
      IconButton(onClick = onRemove) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = stringResource(R.string.action_remove),
          tint = TextSecondary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun buildBookSubtitle(book: BookEntity): String {
  return when {
    book.pageCount > 0 && book.lastOpenedAt > 0L ->
      stringResource(R.string.book_page_progress, book.lastPageIndex + 1, book.pageCount)
    book.pageCount > 0 ->
      stringResource(R.string.book_page_single, book.pageCount)
    book.isEncrypted ->
      stringResource(R.string.book_locked_subtitle)
    book.fileSizeBytes > 0L ->
      FormatUtils.formatFileSize(book.fileSizeBytes)
    else ->
      stringResource(R.string.book_unopened)
  }
}

@Composable
fun ContinueReadingCard(
  book: BookEntity,
  onContinue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progressFraction =
    if (book.pageCount > 1) {
      ((book.lastPageIndex + 1).toFloat() / book.pageCount.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }

  Surface(
    onClick = onContinue,
    shape = RoundedCornerShape(18.dp),
    color = SurfaceCardElevated,
    border = BorderStroke(1.dp, BorderStrong),
    modifier = modifier.fillMaxWidth().testTag("continue_reading_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CoverThumbnail(
        coverPath = book.coverPath,
        isEncrypted = book.isEncrypted,
        contentDescription = book.displayName,
        modifier = Modifier.width(52.dp).height(72.dp).clip(RoundedCornerShape(10.dp)),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.continue_reading_label).uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = AccentSilver,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = book.displayName,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.book_page_progress, book.lastPageIndex + 1, book.pageCount),
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        if (progressFraction > 0f) {
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(AccentContainer),
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(progressFraction)
                  .height(3.dp)
                  .clip(CircleShape)
                  .background(AccentWhite),
            )
          }
        }
      }
      Spacer(modifier = Modifier.width(10.dp))
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = AccentWhite,
      ) {
        Text(
          text = stringResource(R.string.continue_reading_cta),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = TextOnAccent,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
fun LimitedAccessBanner(
  onGrantAccess: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = SurfaceCardSubtle,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier.fillMaxWidth().testTag("limited_access_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.limited_access_title),
          style = MaterialTheme.typography.labelLarge,
          color = TextPrimary,
        )
        Text(
          text = stringResource(R.string.limited_access_desc),
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Surface(
        onClick = onGrantAccess,
        shape = RoundedCornerShape(10.dp),
        color = SurfaceCardElevated,
        border = BorderStroke(1.dp, BorderStrong),
        modifier = Modifier.height(48.dp).testTag("limited_access_grant_button"),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
          Text(
            text = stringResource(R.string.limited_access_action),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = AccentWhite,
          )
        }
      }
    }
  }
}

