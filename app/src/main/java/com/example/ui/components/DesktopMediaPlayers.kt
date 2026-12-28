package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.SurfaceTexture
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.DesktopMediaType
import com.example.ui.localizedUiText
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

internal object MediaFileTypes {
  val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "avi", "mov", "m4v", "3gp", "ts")
  val AUDIO_EXTENSIONS = setOf("mp3", "wav", "ogg", "m4a", "flac", "aac", "opus", "wma")
  val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp")

  fun isVideo(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in VIDEO_EXTENSIONS

  fun isAudio(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in AUDIO_EXTENSIONS

  fun isImage(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in IMAGE_EXTENSIONS

  fun classify(name: String): DesktopMediaType? = when {
    isVideo(name) -> DesktopMediaType.VIDEO
    isAudio(name) -> DesktopMediaType.AUDIO
    isImage(name) -> DesktopMediaType.IMAGE
    else -> null
  }
}

private val PLAYBACK_SPEEDS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

private enum class RepeatModeOption { OFF, ALL, ONE }

private enum class ImageBackdrop { DARK, SURFACE, CHECKER }

private data class AudioTrackMetadata(
  val title: String,
  val artist: String,
  val album: String,
  val durationMs: Long,
  val albumArt: Bitmap?,
)

private data class ImageFileInfo(
  val width: Int,
  val height: Int,
  val sizeBytes: Long,
  val lastModified: Long,
  val path: String,
  val ext: String,
)

private fun formatMediaTime(ms: Long): String {
  val totalSec = (ms / 1000L).coerceAtLeast(0L)
  val hours = totalSec / 3600L
  val minutes = (totalSec % 3600L) / 60L
  val seconds = totalSec % 60L
  return if (hours > 0L) {
    String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
  } else {
    String.format(Locale.US, "%02d:%02d", minutes, seconds)
  }
}

private fun formatBytesCompact(bytes: Long): String = when {
  bytes >= 1_073_741_824L -> String.format(Locale.US, "%.1f GB", bytes / 1_073_741_824.0)
  bytes >= 1_048_576L -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576.0)
  bytes >= 1_024L -> String.format(Locale.US, "%.1f KB", bytes / 1_024.0)
  else -> "$bytes B"
}

private fun siblingMediaFiles(file: File, type: DesktopMediaType): List<File> {
  val parent = file.parentFile ?: return listOf(file)
  val matches = runCatching {
    parent.listFiles()
      ?.filter { it.isFile && MediaFileTypes.classify(it.name) == type }
      ?.sortedBy { it.name.lowercase(Locale.ROOT) }
      .orEmpty()
  }.getOrDefault(emptyList())
  return if (matches.any { it.absolutePath == file.absolutePath }) matches else listOf(file)
}

private fun decodeSampledBitmap(file: File, maxDim: Int): Bitmap? = runCatching {
  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  BitmapFactory.decodeFile(file.absolutePath, bounds)
  if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
  var sample = 1
  while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
    sample *= 2
  }
  BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
}.getOrNull()

private fun applyPlaybackSpeed(player: MediaPlayer, speed: Float) {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
    runCatching {
      val params = player.playbackParams ?: PlaybackParams()
      params.speed = speed
      player.playbackParams = params
    }
  }
}

private fun readAudioMetadata(file: File): AudioTrackMetadata {
  val retriever = MediaMetadataRetriever()
  return try {
    retriever.setDataSource(file.absolutePath)
    val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
      ?.takeIf { it.isNotBlank() } ?: file.nameWithoutExtension
    val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
      ?.takeIf { it.isNotBlank() } ?: "Artista desconocido"
    val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
      ?.takeIf { it.isNotBlank() } ?: (file.parentFile?.name ?: "Carpeta local")
    val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
      ?.toLongOrNull() ?: 0L
    val art = runCatching {
      retriever.embeddedPicture?.let { bytes ->
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
      }
    }.getOrNull()
    AudioTrackMetadata(title, artist, album, duration, art)
  } catch (_: Throwable) {
    AudioTrackMetadata(
      title = file.nameWithoutExtension,
      artist = "Audio local",
      album = file.parentFile?.name ?: "Archivos",
      durationMs = 0L,
      albumArt = null,
    )
  } finally {
    runCatching { retriever.release() }
  }
}

@Composable
fun DesktopMediaWindowBody(
  filePath: String,
  mediaType: DesktopMediaType,
  onOpenExternal: (File) -> Unit,
  onActiveFileChanged: (File) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val initialFile = remember(filePath) { File(filePath) }
  val playlist = remember(filePath, mediaType) { siblingMediaFiles(initialFile, mediaType) }

  if (!initialFile.exists()) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface)
        .padding(24.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
          imageVector = Icons.Filled.BrokenImage,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(40.dp),
        )
        Text(
          text = localizedUiText("Archivo no encontrado"),
          style = MaterialTheme.typography.titleSmall,
        )
        Text(
          text = initialFile.name,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
    return
  }

  when (mediaType) {
    DesktopMediaType.VIDEO -> DesktopVideoPlayer(
      initialFile = initialFile,
      playlist = playlist,
      onOpenExternal = onOpenExternal,
      onActiveFileChanged = onActiveFileChanged,
      modifier = modifier,
    )
    DesktopMediaType.AUDIO -> DesktopAudioPlayer(
      initialFile = initialFile,
      playlist = playlist,
      onOpenExternal = onOpenExternal,
      onActiveFileChanged = onActiveFileChanged,
      modifier = modifier,
    )
    DesktopMediaType.IMAGE -> DesktopImageViewer(
      initialFile = initialFile,
      playlist = playlist,
      onOpenExternal = onOpenExternal,
      onActiveFileChanged = onActiveFileChanged,
      modifier = modifier,
    )
  }
}

@Composable
private fun DesktopVideoPlayer(
  initialFile: File,
  playlist: List<File>,
  onOpenExternal: (File) -> Unit,
  onActiveFileChanged: (File) -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentIndex by remember(initialFile.absolutePath, playlist) {
    mutableIntStateOf(playlist.indexOfFirst { it.absolutePath == initialFile.absolutePath }.coerceAtLeast(0))
  }
  val currentFile = playlist.getOrElse(currentIndex) { initialFile }
  var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
  var textureSurface by remember { mutableStateOf<Surface?>(null) }
  var isPrepared by remember { mutableStateOf(false) }
  var isPlaying by remember { mutableStateOf(false) }
  var positionMs by remember { mutableStateOf(0L) }
  var durationMs by remember { mutableStateOf(0L) }
  var videoWidth by remember { mutableIntStateOf(16) }
  var videoHeight by remember { mutableIntStateOf(9) }
  var isMuted by remember { mutableStateOf(false) }
  var isLooping by remember { mutableStateOf(false) }
  var fillCrop by remember { mutableStateOf(false) }
  var speed by remember { mutableFloatStateOf(1.0f) }
  var showSpeedMenu by remember { mutableStateOf(false) }
  var showControls by remember { mutableStateOf(true) }
  var showPlaylist by remember { mutableStateOf(false) }
  var errorMsg by remember { mutableStateOf<String?>(null) }
  var retryTick by remember { mutableIntStateOf(0) }
  var isSeeking by remember { mutableStateOf(false) }
  var seekDraftMs by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(currentFile.absolutePath) {
    onActiveFileChanged(currentFile)
  }

  // Create & prepare MediaPlayer cleanly whenever file or retry changes
  DisposableEffect(currentFile.absolutePath, retryTick) {
    isPrepared = false
    isPlaying = false
    positionMs = 0L
    durationMs = 0L
    errorMsg = null

    val player = MediaPlayer()
    mediaPlayer = player
    runCatching {
      player.setDataSource(currentFile.absolutePath)
      player.isLooping = isLooping
      player.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
      textureSurface?.let { player.setSurface(it) }
      player.setOnVideoSizeChangedListener { _, w, h ->
        if (w > 0 && h > 0) {
          videoWidth = w
          videoHeight = h
        }
      }
      player.setOnPreparedListener { mp ->
        isPrepared = true
        durationMs = mp.duration.coerceAtLeast(0).toLong()
        if (speed != 1.0f) applyPlaybackSpeed(mp, speed)
        mp.start()
        isPlaying = true
      }
      player.setOnCompletionListener {
        if (!isLooping) {
          if (currentIndex < playlist.lastIndex) {
            currentIndex++
          } else {
            isPlaying = false
            positionMs = durationMs
            showControls = true
          }
        }
      }
      player.setOnErrorListener { _, what, extra ->
        errorMsg = "No se pudo reproducir este vídeo ($what/$extra)."
        isPlaying = false
        showControls = true
        true
      }
      player.prepareAsync()
    }.onFailure {
      errorMsg = "Formato de vídeo no compatible o archivo dañado."
    }

    onDispose {
      runCatching {
        if (player.isPlaying) player.stop()
      }
      runCatching { player.release() }
      if (mediaPlayer === player) mediaPlayer = null
    }
  }

  LaunchedEffect(mediaPlayer, isMuted) {
    mediaPlayer?.setVolume(if (isMuted) 0f else 1f, if (isMuted) 0f else 1f)
  }
  LaunchedEffect(mediaPlayer, isLooping) {
    mediaPlayer?.isLooping = isLooping
  }
  LaunchedEffect(mediaPlayer, isPrepared, speed) {
    val mp = mediaPlayer
    if (mp != null && isPrepared) applyPlaybackSpeed(mp, speed)
  }

  // Poll position smoothly while playing
  LaunchedEffect(mediaPlayer, isPlaying, isSeeking) {
    while (isPlaying && !isSeeking) {
      mediaPlayer?.let { mp ->
        runCatching {
          positionMs = mp.currentPosition.coerceAtLeast(0).toLong()
        }
      }
      delay(250L)
    }
  }

  // Auto-hide controls after inactivity while playing
  LaunchedEffect(showControls, isPlaying, showPlaylist, showSpeedMenu) {
    if (showControls && isPlaying && !showPlaylist && !showSpeedMenu) {
      delay(3500L)
      showControls = false
    }
  }

  fun togglePlayPause() {
    val mp = mediaPlayer ?: return
    if (!isPrepared) return
    runCatching {
      if (mp.isPlaying) {
        mp.pause()
        isPlaying = false
        showControls = true
      } else {
        mp.start()
        isPlaying = true
      }
    }
  }

  fun seekDelta(deltaMs: Long) {
    val mp = mediaPlayer ?: return
    if (!isPrepared) return
    val target = (positionMs + deltaMs).coerceIn(0L, durationMs.coerceAtLeast(0L))
    runCatching {
      mp.seekTo(target.toInt())
      positionMs = target
    }
    showControls = true
  }

  Row(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0A0A0D)),
  ) {
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .pointerInput(Unit) {
          detectTapGestures(
            onTap = { showControls = !showControls },
            onDoubleTap = { togglePlayPause() },
          )
        },
      contentAlignment = Alignment.Center,
    ) {
      // TextureView fits cleanly inside overlapping Compose Dex windows
      val aspect = (videoWidth.toFloat() / videoHeight.toFloat().coerceAtLeast(1f)).coerceIn(0.4f, 3.0f)
      AndroidView(
        factory = { ctx ->
          TextureView(ctx).apply {
            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
              override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                val s = Surface(st)
                textureSurface = s
                runCatching { mediaPlayer?.setSurface(s) }
              }

              override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) = Unit

              override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                runCatching { mediaPlayer?.setSurface(null) }
                textureSurface?.release()
                textureSurface = null
                return true
              }

              override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
            }
          }
        },
        modifier = if (fillCrop) {
          Modifier.fillMaxSize()
        } else {
          Modifier
            .fillMaxWidth()
            .aspectRatio(aspect, matchHeightConstraintsFirst = true)
        },
      )

      if (errorMsg != null) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
          modifier = Modifier.padding(24.dp),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.BrokenImage, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Text(localizedUiText(errorMsg.orEmpty()), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              TextButton(onClick = { retryTick++ }) { Text(localizedUiText("Reintentar")) }
              TextButton(onClick = { onOpenExternal(currentFile) }) {
                Text(localizedUiText("Abrir con otra app"))
              }
            }
          }
        }
      }

      androidx.compose.animation.AnimatedVisibility(
        visible = showControls,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.fillMaxSize(),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          // Top gradient bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.TopCenter)
              .background(
                Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)),
              )
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Movie,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = currentFile.name,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${currentIndex + 1}/${playlist.size} · ${formatBytesCompact(currentFile.length())}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
              )
            }
            if (playlist.size > 1) {
              IconButton(onClick = { showPlaylist = !showPlaylist }) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                  contentDescription = localizedUiText("Lista de vídeos"),
                  tint = if (showPlaylist) MaterialTheme.colorScheme.primary else Color.White,
                )
              }
            }
            IconButton(onClick = { onOpenExternal(currentFile) }) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = localizedUiText("Abrir con otra app"),
                tint = Color.White,
              )
            }
          }

          // Center transport buttons
          Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = Color.Black.copy(alpha = 0.45f),
            ) {
              IconButton(onClick = { seekDelta(-10_000L) }) {
                Icon(Icons.Filled.Replay10, contentDescription = "-10s", tint = Color.White)
              }
            }
            FilledIconButton(
              onClick = { togglePlayPause() },
              colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier.size(58.dp),
            ) {
              Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) localizedUiText("Pausar") else localizedUiText("Reproducir"),
                modifier = Modifier.size(32.dp),
              )
            }
            Surface(
              shape = CircleShape,
              color = Color.Black.copy(alpha = 0.45f),
            ) {
              IconButton(onClick = { seekDelta(10_000L) }) {
                Icon(Icons.Filled.Forward10, contentDescription = "+10s", tint = Color.White)
              }
            }
          }

          // Bottom controls bar
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.BottomCenter)
              .background(
                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))),
              )
              .padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            val sliderValue = if (isSeeking) seekDraftMs else positionMs.toFloat()
            Slider(
              value = sliderValue.coerceIn(0f, durationMs.coerceAtLeast(1L).toFloat()),
              onValueChange = {
                isSeeking = true
                seekDraftMs = it
              },
              onValueChangeFinished = {
                val target = seekDraftMs.toInt()
                runCatching { mediaPlayer?.seekTo(target) }
                positionMs = target.toLong()
                isSeeking = false
              },
              valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
              colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f),
              ),
              modifier = Modifier.height(28.dp),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "${formatMediaTime(if (isSeeking) seekDraftMs.toLong() else positionMs)} / ${formatMediaTime(durationMs)}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = Color.White,
              )
              Spacer(Modifier.weight(1f))
              if (playlist.size > 1) {
                IconButton(
                  enabled = currentIndex > 0,
                  onClick = { currentIndex = (currentIndex - 1).coerceAtLeast(0) },
                ) {
                  Icon(
                    Icons.Filled.SkipPrevious,
                    contentDescription = localizedUiText("Anterior"),
                    tint = if (currentIndex > 0) Color.White else Color.White.copy(alpha = 0.35f),
                  )
                }
                IconButton(
                  enabled = currentIndex < playlist.lastIndex,
                  onClick = { currentIndex = (currentIndex + 1).coerceAtMost(playlist.lastIndex) },
                ) {
                  Icon(
                    Icons.Filled.SkipNext,
                    contentDescription = localizedUiText("Siguiente"),
                    tint = if (currentIndex < playlist.lastIndex) Color.White else Color.White.copy(alpha = 0.35f),
                  )
                }
              }
              Box {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color.White.copy(alpha = 0.14f),
                  modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showSpeedMenu = true },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(Icons.Filled.Speed, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text(
                      text = "${speed}×",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White,
                    )
                  }
                }
                DropdownMenu(expanded = showSpeedMenu, onDismissRequest = { showSpeedMenu = false }) {
                  PLAYBACK_SPEEDS.forEach { s ->
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = "${s}×",
                          fontWeight = if (s == speed) FontWeight.Bold else FontWeight.Normal,
                          color = if (s == speed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                      },
                      onClick = {
                        speed = s
                        showSpeedMenu = false
                      },
                    )
                  }
                }
              }
              IconButton(onClick = { isLooping = !isLooping }) {
                Icon(
                  imageVector = if (isLooping) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                  contentDescription = localizedUiText("Repetir"),
                  tint = if (isLooping) MaterialTheme.colorScheme.primary else Color.White,
                )
              }
              IconButton(onClick = { fillCrop = !fillCrop }) {
                Icon(
                  imageVector = Icons.Filled.AspectRatio,
                  contentDescription = localizedUiText("Ajuste de pantalla"),
                  tint = if (fillCrop) MaterialTheme.colorScheme.primary else Color.White,
                )
              }
              IconButton(onClick = { isMuted = !isMuted }) {
                Icon(
                  imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                  contentDescription = if (isMuted) localizedUiText("Activar sonido") else localizedUiText("Silenciar"),
                  tint = if (isMuted) MaterialTheme.colorScheme.error else Color.White,
                )
              }
            }
          }
        }
      }
    }

    // Optional Video Playlist Side Panel
    AnimatedVisibility(visible = showPlaylist && playlist.size > 1) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
          .width(220.dp)
          .fillMaxHeight(),
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = localizedUiText("Lista (${playlist.size})"),
              style = MaterialTheme.typography.titleSmall,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { showPlaylist = false }) {
              Icon(Icons.Filled.Close, contentDescription = localizedUiText("Cerrar"))
            }
          }
          HorizontalDivider()
          LazyColumn(modifier = Modifier.weight(1f)) {
            itemsIndexed(playlist) { idx, file ->
              val active = idx == currentIndex
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(
                    if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent,
                  )
                  .clickable { currentIndex = idx }
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = if (active) Icons.Filled.PlayArrow else Icons.Filled.Movie,
                  contentDescription = null,
                  tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = file.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = formatBytesCompact(file.length()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DesktopAudioPlayer(
  initialFile: File,
  playlist: List<File>,
  onOpenExternal: (File) -> Unit,
  onActiveFileChanged: (File) -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentIndex by remember(initialFile.absolutePath, playlist) {
    mutableIntStateOf(playlist.indexOfFirst { it.absolutePath == initialFile.absolutePath }.coerceAtLeast(0))
  }
  val currentFile = playlist.getOrElse(currentIndex) { initialFile }
  var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
  var isPrepared by remember { mutableStateOf(false) }
  var isPlaying by remember { mutableStateOf(false) }
  var positionMs by remember { mutableStateOf(0L) }
  var durationMs by remember { mutableStateOf(0L) }
  var volume by remember { mutableFloatStateOf(1.0f) }
  var speed by remember { mutableFloatStateOf(1.0f) }
  var shuffle by remember { mutableStateOf(false) }
  var repeatMode by remember { mutableStateOf(RepeatModeOption.ALL) }
  var showQueue by remember { mutableStateOf(false) }
  var isSeeking by remember { mutableStateOf(false) }
  var seekDraftMs by remember { mutableFloatStateOf(0f) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val metadata by produceState(
    initialValue = AudioTrackMetadata(
      title = currentFile.nameWithoutExtension,
      artist = "Cargando...",
      album = currentFile.parentFile?.name ?: "Música",
      durationMs = 0L,
      albumArt = null,
    ),
    key1 = currentFile.absolutePath,
  ) {
    value = withContext(Dispatchers.IO) { readAudioMetadata(currentFile) }
  }

  LaunchedEffect(currentFile.absolutePath) {
    onActiveFileChanged(currentFile)
  }

  fun pickNextIndex(): Int {
    if (playlist.size <= 1) return currentIndex
    return if (shuffle) {
      val candidates = playlist.indices.filter { it != currentIndex }
      candidates.random()
    } else {
      (currentIndex + 1) % playlist.size
    }
  }

  DisposableEffect(currentFile.absolutePath) {
    isPrepared = false
    isPlaying = false
    positionMs = 0L
    durationMs = 0L
    errorMsg = null

    val player = MediaPlayer()
    mediaPlayer = player
    runCatching {
      player.setDataSource(currentFile.absolutePath)
      player.setVolume(volume, volume)
      player.setOnPreparedListener { mp ->
        isPrepared = true
        durationMs = mp.duration.coerceAtLeast(0).toLong()
        if (speed != 1.0f) applyPlaybackSpeed(mp, speed)
        mp.start()
        isPlaying = true
      }
      player.setOnCompletionListener {
        when (repeatMode) {
          RepeatModeOption.ONE -> {
            runCatching {
              player.seekTo(0)
              player.start()
              isPlaying = true
            }
          }
          RepeatModeOption.ALL -> {
            if (playlist.size > 1) {
              currentIndex = pickNextIndex()
            } else {
              runCatching {
                player.seekTo(0)
                player.start()
                isPlaying = true
              }
            }
          }
          RepeatModeOption.OFF -> {
            if (currentIndex < playlist.lastIndex) {
              currentIndex++
            } else {
              isPlaying = false
              positionMs = durationMs
            }
          }
        }
      }
      player.setOnErrorListener { _, what, extra ->
        errorMsg = "No se pudo reproducir el audio ($what/$extra)."
        isPlaying = false
        true
      }
      player.prepareAsync()
    }.onFailure {
      errorMsg = "Formato de audio no compatible."
    }

    onDispose {
      runCatching { if (player.isPlaying) player.stop() }
      runCatching { player.release() }
      if (mediaPlayer === player) mediaPlayer = null
    }
  }

  LaunchedEffect(mediaPlayer, volume) {
    mediaPlayer?.setVolume(volume, volume)
  }
  LaunchedEffect(mediaPlayer, isPrepared, speed) {
    val mp = mediaPlayer
    if (mp != null && isPrepared) applyPlaybackSpeed(mp, speed)
  }
  LaunchedEffect(mediaPlayer, isPlaying, isSeeking) {
    while (isPlaying && !isSeeking) {
      mediaPlayer?.let { mp ->
        runCatching { positionMs = mp.currentPosition.coerceAtLeast(0).toLong() }
      }
      delay(220L)
    }
  }

  val bgBrush = Brush.verticalGradient(
    colors = listOf(
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
      MaterialTheme.colorScheme.surface,
      MaterialTheme.colorScheme.surfaceContainerLow,
    ),
  )

  val infinite = rememberInfiniteTransition(label = "eq")
  val eqPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (Math.PI * 2).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "eq_phase",
  )

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(bgBrush),
  ) {
    val wide = maxWidth >= 600.dp

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top mini header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Filled.MusicNote,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = localizedUiText(metadata.album),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (playlist.size > 1) {
          IconButton(onClick = { showQueue = !showQueue }) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.QueueMusic,
              contentDescription = localizedUiText("Cola"),
              tint = if (showQueue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = { onOpenExternal(currentFile) }) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = localizedUiText("Abrir con otra app"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (showQueue && playlist.size > 1) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        ) {
          LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(playlist) { idx, track ->
              val active = idx == currentIndex
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(
                    if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else Color.Transparent,
                  )
                  .clickable { currentIndex = idx }
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = if (active) Icons.Filled.PlayArrow else Icons.Filled.MusicNote,
                  contentDescription = null,
                  tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = track.nameWithoutExtension,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = formatBytesCompact(track.length()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      } else {
        Spacer(Modifier.weight(0.4f))

        // Album Art Card
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          tonalElevation = 8.dp,
          shadowElevation = if (isPlaying) 14.dp else 4.dp,
          border = BorderStroke(
            width = if (isPlaying) 2.dp else 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = if (isPlaying) 0.55f else 0.2f),
          ),
          modifier = Modifier.size(if (wide) 210.dp else 172.dp),
        ) {
          val art = metadata.albumArt
          if (art != null && !art.isRecycled) {
            Image(
              bitmap = art.asImageBitmap(),
              contentDescription = metadata.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.linearGradient(
                    listOf(
                      MaterialTheme.colorScheme.primaryContainer,
                      MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                  ),
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp),
              )
            }
          }
        }

        // Animated Equalizer Bars
        val barColor = MaterialTheme.colorScheme.primary
        val mutedBarColor = MaterialTheme.colorScheme.outlineVariant
        Canvas(
          modifier = Modifier
            .widthIn(max = 220.dp)
            .fillMaxWidth(0.6f)
            .height(22.dp),
        ) {
          val bars = 18
          val step = size.width / bars
          val bw = step * 0.55f
          for (i in 0 until bars) {
            val wave = if (isPlaying) {
              ((sin(eqPhase + i * 0.62f) + 1f) * 0.5f) * 0.85f + 0.15f
            } else {
              0.16f
            }
            val bh = size.height * wave
            drawRoundRect(
              color = if (isPlaying) barColor.copy(alpha = 0.82f) else mutedBarColor,
              topLeft = Offset(i * step + (step - bw) * 0.5f, (size.height - bh) * 0.5f),
              size = Size(bw, bh),
              cornerRadius = CornerRadius(bw, bw),
            )
          }
        }

        // Track Title & Artist
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = metadata.title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
          Text(
            text = localizedUiText(metadata.artist),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (errorMsg != null) {
            Text(
              text = localizedUiText(errorMsg.orEmpty()),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
        }

        Spacer(Modifier.weight(0.4f))
      }

      // Scrub slider & time
      val totalDuration = durationMs.takeIf { it > 0L } ?: metadata.durationMs.coerceAtLeast(1L)
      Column(modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)) {
        Slider(
          value = (if (isSeeking) seekDraftMs else positionMs.toFloat()).coerceIn(0f, totalDuration.toFloat()),
          onValueChange = {
            isSeeking = true
            seekDraftMs = it
          },
          onValueChangeFinished = {
            val target = seekDraftMs.toInt()
            runCatching { mediaPlayer?.seekTo(target) }
            positionMs = target.toLong()
            isSeeking = false
          },
          valueRange = 0f..totalDuration.toFloat(),
          modifier = Modifier.height(28.dp),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(
            text = formatMediaTime(if (isSeeking) seekDraftMs.toLong() else positionMs),
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = formatMediaTime(totalDuration),
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Main transport row
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        IconButton(onClick = { shuffle = !shuffle }) {
          Icon(
            imageVector = Icons.Filled.Shuffle,
            contentDescription = localizedUiText("Aleatorio"),
            tint = if (shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          enabled = playlist.size > 1,
          onClick = {
            currentIndex = if (currentIndex > 0) currentIndex - 1 else playlist.lastIndex
          },
        ) {
          Icon(Icons.Filled.SkipPrevious, contentDescription = localizedUiText("Anterior"))
        }
        FilledIconButton(
          onClick = {
            val mp = mediaPlayer ?: return@FilledIconButton
            if (!isPrepared) return@FilledIconButton
            runCatching {
              if (mp.isPlaying) {
                mp.pause()
                isPlaying = false
              } else {
                mp.start()
                isPlaying = true
              }
            }
          },
          colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
          modifier = Modifier.size(62.dp),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (isPlaying) localizedUiText("Pausar") else localizedUiText("Reproducir"),
            modifier = Modifier.size(34.dp),
          )
        }
        IconButton(
          enabled = playlist.size > 1,
          onClick = { currentIndex = pickNextIndex() },
        ) {
          Icon(Icons.Filled.SkipNext, contentDescription = localizedUiText("Siguiente"))
        }
        IconButton(
          onClick = {
            repeatMode = when (repeatMode) {
              RepeatModeOption.OFF -> RepeatModeOption.ALL
              RepeatModeOption.ALL -> RepeatModeOption.ONE
              RepeatModeOption.ONE -> RepeatModeOption.OFF
            }
          },
        ) {
          Icon(
            imageVector = if (repeatMode == RepeatModeOption.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
            contentDescription = localizedUiText("Repetir"),
            tint = if (repeatMode != RepeatModeOption.OFF) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          )
        }
      }

      // Volume + speed footer row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 500.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(onClick = { volume = if (volume > 0f) 0f else 1f }) {
          Icon(
            imageVector = if (volume == 0f) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = localizedUiText("Volumen"),
            modifier = Modifier.size(18.dp),
          )
        }
        Slider(
          value = volume,
          onValueChange = { volume = it },
          valueRange = 0f..1f,
          modifier = Modifier.weight(1f).height(24.dp),
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable {
              val nextIdx = (PLAYBACK_SPEEDS.indexOf(speed) + 1) % PLAYBACK_SPEEDS.size
              speed = PLAYBACK_SPEEDS[nextIdx]
            },
        ) {
          Text(
            text = "${speed}×",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun DesktopImageViewer(
  initialFile: File,
  playlist: List<File>,
  onOpenExternal: (File) -> Unit,
  onActiveFileChanged: (File) -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentIndex by remember(initialFile.absolutePath, playlist) {
    mutableIntStateOf(playlist.indexOfFirst { it.absolutePath == initialFile.absolutePath }.coerceAtLeast(0))
  }
  val currentFile = playlist.getOrElse(currentIndex) { initialFile }
  var scale by remember(currentFile.absolutePath) { mutableFloatStateOf(1f) }
  var offsetX by remember(currentFile.absolutePath) { mutableFloatStateOf(0f) }
  var offsetY by remember(currentFile.absolutePath) { mutableFloatStateOf(0f) }
  var rotation by remember(currentFile.absolutePath) { mutableFloatStateOf(0f) }
  var backdrop by remember { mutableStateOf(ImageBackdrop.DARK) }
  var showInfoDialog by remember { mutableStateOf(false) }

  LaunchedEffect(currentFile.absolutePath) {
    onActiveFileChanged(currentFile)
  }

  val bitmap by produceState<Bitmap?>(initialValue = null, key1 = currentFile.absolutePath) {
    value = withContext(Dispatchers.IO) { decodeSampledBitmap(currentFile, maxDim = 1600) }
  }
  val fileInfo by produceState<ImageFileInfo?>(initialValue = null, key1 = currentFile.absolutePath) {
    value = withContext(Dispatchers.IO) {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(currentFile.absolutePath, bounds)
      ImageFileInfo(
        width = bounds.outWidth.coerceAtLeast(0),
        height = bounds.outHeight.coerceAtLeast(0),
        sizeBytes = currentFile.length(),
        lastModified = currentFile.lastModified(),
        path = currentFile.absolutePath,
        ext = currentFile.extension.uppercase(Locale.ROOT),
      )
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface),
  ) {
    // Top Material You Viewer Toolbar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
        Text(
          text = currentFile.name,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = buildString {
            append("${currentIndex + 1}/${playlist.size}")
            fileInfo?.let { if (it.width > 0) append(" · ${it.width}×${it.height}") }
            append(" · ${formatBytesCompact(currentFile.length())}")
          },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      IconButton(onClick = { scale = (scale - 0.5f).coerceAtLeast(1f); if (scale <= 1f) { offsetX = 0f; offsetY = 0f } }) {
        Icon(Icons.Filled.ZoomOut, contentDescription = localizedUiText("Alejar"))
      }
      Text(
        text = "${(scale * 100).toInt()}%",
        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .clickable { scale = 1f; offsetX = 0f; offsetY = 0f }
          .padding(horizontal = 6.dp, vertical = 4.dp),
      )
      IconButton(onClick = { scale = (scale + 0.5f).coerceAtMost(5f) }) {
        Icon(Icons.Filled.ZoomIn, contentDescription = localizedUiText("Acercar"))
      }
      IconButton(onClick = { rotation = (rotation + 90f) % 360f }) {
        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = localizedUiText("Rotar"))
      }
      IconButton(
        onClick = {
          backdrop = when (backdrop) {
            ImageBackdrop.DARK -> ImageBackdrop.SURFACE
            ImageBackdrop.SURFACE -> ImageBackdrop.CHECKER
            ImageBackdrop.CHECKER -> ImageBackdrop.DARK
          }
        },
      ) {
        Icon(Icons.Filled.Contrast, contentDescription = localizedUiText("Fondo"))
      }
      IconButton(onClick = { showInfoDialog = true }) {
        Icon(Icons.Filled.Info, contentDescription = localizedUiText("Detalles"))
      }
      IconButton(onClick = { onOpenExternal(currentFile) }) {
        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = localizedUiText("Abrir con otra app"))
      }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

    // Zoomable / Pannable Canvas
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .background(
          when (backdrop) {
            ImageBackdrop.DARK -> Color(0xFF0E0E12)
            ImageBackdrop.SURFACE -> MaterialTheme.colorScheme.surfaceContainerHighest
            ImageBackdrop.CHECKER -> Color(0xFF2B2B30)
          },
        )
        .pointerInput(currentFile.absolutePath) {
          detectTapGestures(
            onDoubleTap = {
              if (scale > 1.1f) {
                scale = 1f; offsetX = 0f; offsetY = 0f
              } else {
                scale = 2.5f
              }
            },
          )
        }
        .pointerInput(currentFile.absolutePath) {
          detectTransformGestures { _, pan, zoom, _ ->
            val nextScale = (scale * zoom).coerceIn(1f, 5f)
            scale = nextScale
            if (nextScale > 1f) {
              offsetX += pan.x
              offsetY += pan.y
            } else {
              offsetX = 0f; offsetY = 0f
            }
          }
        },
      contentAlignment = Alignment.Center,
    ) {
      if (backdrop == ImageBackdrop.CHECKER) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cell = 24f
          val light = Color(0xFF424248)
          val cols = (size.width / cell).toInt() + 1
          val rows = (size.height / cell).toInt() + 1
          for (r in 0 until rows) {
            for (c in 0 until cols) {
              if ((r + c) % 2 == 0) {
                drawRect(light, Offset(c * cell, r * cell), Size(cell, cell))
              }
            }
          }
        }
      }

      val bmp = bitmap
      if (bmp != null && !bmp.isRecycled) {
        Image(
          bitmap = bmp.asImageBitmap(),
          contentDescription = currentFile.name,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = offsetX
              translationY = offsetY
              rotationZ = rotation
            },
        )
      } else {
        Text(
          text = localizedUiText("Cargando imagen…"),
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.7f),
        )
      }

      if (playlist.size > 1) {
        Surface(
          shape = CircleShape,
          color = Color.Black.copy(alpha = 0.45f),
          modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp),
        ) {
          IconButton(
            enabled = currentIndex > 0,
            onClick = { currentIndex = (currentIndex - 1).coerceAtLeast(0) },
          ) {
            Icon(Icons.Filled.SkipPrevious, contentDescription = localizedUiText("Anterior"), tint = Color.White)
          }
        }
        Surface(
          shape = CircleShape,
          color = Color.Black.copy(alpha = 0.45f),
          modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
        ) {
          IconButton(
            enabled = currentIndex < playlist.lastIndex,
            onClick = { currentIndex = (currentIndex + 1).coerceAtMost(playlist.lastIndex) },
          ) {
            Icon(Icons.Filled.SkipNext, contentDescription = localizedUiText("Siguiente"), tint = Color.White)
          }
        }
      }
    }

    // Bottom Filmstrip Thumbnail Bar
    if (playlist.size > 1) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceContainerLow)
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        playlist.take(30).forEachIndexed { idx, file ->
          val selected = idx == currentIndex
          val thumb by produceState<Bitmap?>(initialValue = null, key1 = file.absolutePath) {
            value = withContext(Dispatchers.IO) { decodeSampledBitmap(file, maxDim = 96) }
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(
              width = if (selected) 2.dp else 1.dp,
              color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
            ),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { currentIndex = idx },
          ) {
            val tb = thumb
            if (tb != null && !tb.isRecycled) {
              Image(
                bitmap = tb.asImageBitmap(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }
    }
  }

  if (showInfoDialog) {
    val info = fileInfo
    AlertDialog(
      onDismissRequest = { showInfoDialog = false },
      title = { Text(currentFile.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(localizedUiText("Formato: ${info?.ext.orEmpty()}"), style = MaterialTheme.typography.bodySmall)
          if (info != null && info.width > 0) {
            Text(localizedUiText("Resolución: ${info.width} × ${info.height} px"), style = MaterialTheme.typography.bodySmall)
          }
          Text(localizedUiText("Tamaño: ${formatBytesCompact(currentFile.length())}"), style = MaterialTheme.typography.bodySmall)
          if (info != null && info.lastModified > 0L) {
            val formatted = SimpleDateFormat("d MMM yyyy · HH:mm", Locale.getDefault()).format(Date(info.lastModified))
            Text(localizedUiText("Modificado: $formatted"), style = MaterialTheme.typography.bodySmall)
          }
          Text(
            text = currentFile.absolutePath,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showInfoDialog = false }) { Text(localizedUiText("Cerrar")) }
      },
    )
  }
}
