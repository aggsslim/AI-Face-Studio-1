package com.aifacestudio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import android.net.Uri
import android.widget.Toast
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FaceStudioApp() }
    }
}

@Composable
private fun FaceStudioApp() {
    val context = LocalContext.current
    var cameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var lens by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    var selectedFace by remember { mutableStateOf<Uri?>(null) }
    var aiEnabled by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { cameraPermission = it }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> selectedFace = uri }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF9B8CFF),
        background = Color(0xFF0B0B12),
        surface = Color(0xFF171722)
    )) {
        Scaffold(containerColor = Color(0xFF0B0B12)) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color(0xFFB7AAFF))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("AI FACE STUDIO", fontWeight = FontWeight.Bold)
                        Text("Android • Local processing foundation", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .border(1.dp, Color(0xFF39364F), RoundedCornerShape(22.dp))
                        .background(Color(0xFF151520), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (cameraPermission) {
                        CameraPreview(lensFacing = lens)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CameraAlt, null, tint = Color.LightGray, modifier = Modifier.size(42.dp))
                            Text("Izin kamera diperlukan")
                            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                                Text("Izinkan kamera")
                            }
                        }
                    }
                    Surface(
                        color = Color(0xCC101018),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                    ) {
                        Text("  LIVE CAMERA  ", modifier = Modifier.padding(vertical = 7.dp), color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                    Surface(
                        color = Color(0xCC101018),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                    ) {
                        Text(
                            if (aiEnabled) "AI engine belum dipasang — preview kamera tetap aktif" else "Preview kamera asli",
                            modifier = Modifier.padding(10.dp),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Text("FACE PROFILE", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF242437)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Image, null, tint = Color(0xFFB7AAFF), modifier = Modifier.size(28.dp))
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (selectedFace == null) "Belum ada foto referensi" else "Foto referensi dipilih")
                        Text("Pilih foto wajah yang kamu miliki atau berhak gunakan.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text("Pilih") }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { lens = if (lens == CameraSelector.LENS_FACING_FRONT) CameraSelector.LENS_FACING_BACK else CameraSelector.LENS_FACING_FRONT },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.FlipCameraAndroid, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Balik kamera")
                    }
                    Button(
                        onClick = {
                            if (selectedFace == null) {
                                Toast.makeText(context, "Pilih foto referensi terlebih dahulu", Toast.LENGTH_SHORT).show()
                            } else {
                                aiEnabled = !aiEnabled
                                Toast.makeText(context, "Status AI demo berubah. Model face replacement belum terpasang.", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (aiEnabled) "Matikan AI" else "Aktifkan AI") }
                }

                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF191927))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = Color(0xFFFFC66D))
                            Spacer(Modifier.width(8.dp))
                            Text("Status kompatibilitas", fontWeight = FontWeight.SemiBold)
                        }
                        Text("Android API: ${Build.VERSION.SDK_INT} • Perangkat: ${Build.MANUFACTURER} ${Build.MODEL}", style = MaterialTheme.typography.bodySmall)
                        Text("Kamera virtual sistem: belum diverifikasi. Aplikasi biasa tidak otomatis dapat mendaftarkan kamera virtual untuk aplikasi lain.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreview(lensFacing: Int) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(lensFacing, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) { }
        }
        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose {
            try { ProcessCameraProvider.getInstance(context).get().unbindAll() } catch (_: Exception) { }
        }
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}
