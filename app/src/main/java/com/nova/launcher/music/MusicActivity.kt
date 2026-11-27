package com.nova.launcher.music

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

private data class Track(val id: Long, val title: String, val artist: String, val uri: android.net.Uri)

class MusicActivity : ComponentActivity() {
    private var future: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        future = MediaController.Builder(this, SessionToken(this, android.content.ComponentName(this, PlaybackService::class.java))).buildAsync()
        future?.addListener({ try { controller = future?.get() } catch (_: Exception) { } }, ContextCompat.getMainExecutor(this))
        setContent { MusicScreen(onBack = { finish() }, player = { controller }, play = ::playTracks) }
    }
    private fun playTracks(tracks: List<Track>, index: Int) {
        val items = tracks.map { t -> MediaItem.Builder().setUri(t.uri).setMediaMetadata(
            MediaMetadata.Builder().setTitle(t.title).setArtist(t.artist).build()).build() }
        controller?.setMediaItems(items, index, 0L)
        controller?.prepare()
        controller?.play()
    }
    override fun onDestroy() {
        future?.let { MediaController.releaseFuture(it) }
        controller = null
        super.onDestroy()
    }
}

@Composable
private fun MusicScreen(onBack: () -> Unit, player: () -> MediaController?, play: (List<Track>, Int) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tracks by remember { mutableStateOf(emptyList<Track>()) }
    var allowed by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("Nothing playing") }
    fun scan() {
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val rows = mutableListOf<Track>()
        context.contentResolver.query(collection, arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST),
            "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")?.use { c ->
            val id = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val name = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            while (c.moveToNext()) {
                val key = c.getLong(id)
                rows += Track(key, c.getString(name) ?: "Unknown track", c.getString(artist) ?: "Unknown artist",
                    ContentUris.withAppendedId(collection, key))
            }
        }
        tracks = rows
    }
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        allowed = granted
        if (granted) scan()
    }
    LaunchedEffect(Unit) {
        allowed = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        if (allowed) scan()
    }
    DisposableEffect(Unit) {
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val task = object : Runnable {
            override fun run() {
                player()?.let { p -> playing = p.isPlaying; title = p.mediaMetadata.title?.toString() ?: "Nothing playing" }
                handler.postDelayed(this, 700)
            }
        }
        handler.post(task)
        onDispose { handler.removeCallbacks(task) }
    }
    val bg = Color(0xFF090A0B)
    val fg = Color(0xFFF4F4F1)
    val panel = Color(0xFF17191B)
    val accent = Color(0xFFE8F05A)
    MaterialTheme(colorScheme = darkColorScheme(background=bg, surface=panel, primary=accent, onBackground=fg, onSurface=fg)) {
        Surface(Modifier.fillMaxSize(), color=bg) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    IconButton(onClick=onBack) { Icon(Icons.Default.ArrowBack, "Back", tint=fg) }
                    Column {
                        Text("NOVA MUSIC", color=fg, fontSize=12.sp, letterSpacing=3.sp, fontWeight=FontWeight.Bold)
                        Text("YOUR OFFLINE LIBRARY", color=fg.copy(alpha=.55f), fontSize=9.sp, letterSpacing=1.5.sp)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(22.dp)).padding(16.dp),
                    verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.MusicNote, null, tint=accent, modifier=Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("NOW PLAYING", color=fg.copy(alpha=.55f), fontSize=9.sp, letterSpacing=1.5.sp)
                        Text(title, color=fg, maxLines=1, overflow=TextOverflow.Ellipsis)
                    }
                    IconButton(onClick={ player()?.let { if (it.isPlaying) it.pause() else it.play() } }) {
                        Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause", tint=accent)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("YOUR MUSIC", color=fg, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${tracks.size} TRACKS", color=fg.copy(alpha=.55f), fontSize=10.sp)
                }
                Spacer(Modifier.height(10.dp))
                if (!allowed) {
                    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.Center) {
                        Text("Allow access to your audio", color=fg)
                        Text("Nova Music only reads files on this device.", color=fg.copy(alpha=.6f), fontSize=12.sp)
                        Button(onClick={ request.launch(permission) }) { Text("Grant music access") }
                    }
                } else if (tracks.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment=Alignment.Center) {
                        Text("No music found on this device", color=fg.copy(alpha=.6f))
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        itemsIndexed(tracks, key={ _, t -> t.id }) { index, track ->
                            Row(Modifier.fillMaxWidth().clickable { play(tracks, index) }.padding(12.dp),
                                verticalAlignment=Alignment.CenterVertically) {
                                Icon(Icons.Default.MusicNote, null, tint=accent)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(track.title, color=fg, maxLines=1, overflow=TextOverflow.Ellipsis)
                                    Text(track.artist, color=fg.copy(alpha=.55f), fontSize=11.sp)
                                }
                                Icon(Icons.Default.PlayArrow, null, tint=fg.copy(alpha=.6f))
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(20.dp)).padding(8.dp),
                    horizontalArrangement=Arrangement.SpaceEvenly, verticalAlignment=Alignment.CenterVertically) {
                    IconButton(onClick={ player()?.seekToPreviousMediaItem() }) { Icon(Icons.Default.SkipPrevious, "Previous", tint=fg) }
                    IconButton(onClick={ player()?.let { if (it.isPlaying) it.pause() else it.play() } }) {
                        Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause", tint=accent)
                    }
                    IconButton(onClick={ player()?.seekToNextMediaItem() }) { Icon(Icons.Default.SkipNext, "Next", tint=fg) }
                }
            }
        }
    }
}
