package com.veyro.editor

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// VEYRO برانڈ کے رنگ
private val VeyroBackground = Color(0xFF0B0B12)
private val VeyroViolet = Color(0xFF7C3AED)
private val VeyroSoftWhite = Color(0xFFF8FAFC)
private val VeyroMutedText = Color(0xFF94A3B8)

// امپورٹ کی گئی ویڈیو کی معلومات
data class VideoInfo(val name: String, val durationMs: Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomeScreen()
        }
    }
}

// ویڈیو کا نام اور دورانیہ پڑھتا ہے
fun readVideoInfo(context: Context, uri: Uri): VideoInfo {
    var name = "Unknown video"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index >= 0 && cursor.moveToFirst()) {
            name = cursor.getString(index) ?: name
        }
    }

    var duration = 0L
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, uri)
        duration = retriever
            .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 0L
    } finally {
        retriever.release()
    }

    return VideoInfo(name, duration)
}

// ملی سیکنڈ کو mm:ss میں بدلتا ہے
fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    var selectedVideo by remember { mutableStateOf<VideoInfo?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedVideo = readVideoInfo(context, uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyroBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ہیڈر
        Text(
            text = "VEYRO",
            color = VeyroViolet,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Video Editor",
            color = VeyroMutedText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // نیا پروجیکٹ / ویڈیو امپورٹ بٹن
        Button(
            onClick = {
                videoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VeyroViolet)
        ) {
            Text(
                text = "New Project",
                color = VeyroSoftWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // منتخب شدہ ویڈیو کی معلومات
        val video = selectedVideo
        if (video == null) {
            Text(
                text = "No video selected yet",
                color = VeyroMutedText,
                fontSize = 14.sp
            )
        } else {
            Text(
                text = "Selected: ${video.name}",
                color = VeyroSoftWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Duration: ${formatDuration(video.durationMs)}",
                color = VeyroMutedText,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // حالیہ پروجیکٹس
        Text(
            text = "Recent Projects",
            color = VeyroSoftWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "No projects yet",
            color = VeyroMutedText,
            fontSize = 14.sp
        )
    }
}
