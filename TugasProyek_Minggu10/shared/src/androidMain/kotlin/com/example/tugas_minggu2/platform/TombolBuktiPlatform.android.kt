package com.example.tugas_minggu2.platform

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayOutputStream

private fun Context.cariActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
actual fun rememberPengelolaBerkasBukti(): PengelolaBerkasBukti {
    val context = LocalContext.current

    val stateStatus = remember {
        val sudahDiizinkan = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        MutableStateFlow<StatusIzin>(
            if (sudahDiizinkan) StatusIzin.Diterima else StatusIzin.BelumDiminta
        )
    }

    var tungguIzin: CompletableDeferred<StatusIzin>? = remember { null }
    var tungguFoto: CompletableDeferred<HasilAksiPlatform<BerkasBukti>>? = remember { null }

    val launcherKamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        val hasil = if (bitmap != null) {
            val keluar = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, keluar)
            val bytes = keluar.toByteArray()
            HasilAksiPlatform.Berhasil(
                BerkasBukti(
                    namaBerkas = "foto_bukti_${System.currentTimeMillis()}.jpg",
                    pathAtauUri = "camera://preview",
                    ukuranBytes = bytes.size.toLong()
                )
            )
        } else {
            HasilAksiPlatform.Dibatalkan
        }
        tungguFoto?.complete(hasil)
        tungguFoto = null
    }

    val launcherIzin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { boleh ->
        val statusBaru = if (boleh) {
            StatusIzin.Diterima
        } else {
            val activity = context.cariActivity()
            val bisaTanyaLagi = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.CAMERA
                )
            if (bisaTanyaLagi) StatusIzin.Ditolak else StatusIzin.DitolakPermanen
        }
        stateStatus.value = statusBaru
        tungguIzin?.complete(statusBaru)
        tungguIzin = null
    }

    return remember(context, launcherIzin, launcherKamera) {
        object : PengelolaBerkasBukti {
            override val statusIzin: StateFlow<StatusIzin> = stateStatus.asStateFlow()

            override suspend fun cekStatusIzin(): StatusIzin {
                val sudahDiizinkan = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (sudahDiizinkan) {
                    stateStatus.value = StatusIzin.Diterima
                }
                return stateStatus.value
            }

            override suspend fun mintaIzin(): StatusIzin {
                val saatIni = cekStatusIzin()
                if (saatIni is StatusIzin.Diterima) return saatIni

                val deferred = CompletableDeferred<StatusIzin>()
                tungguIzin = deferred
                launcherIzin.launch(Manifest.permission.CAMERA)
                return deferred.await()
            }

            override suspend fun pilihBerkasBukti(): HasilAksiPlatform<BerkasBukti> {
                val status = cekStatusIzin()
                if (status !is StatusIzin.Diterima) {
                    return HasilAksiPlatform.IzinDitolak(status)
                }

                val deferred = CompletableDeferred<HasilAksiPlatform<BerkasBukti>>()
                tungguFoto = deferred
                launcherKamera.launch(null)
                return deferred.await()
            }

            override fun bukaPengaturanAplikasi() {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
    }
}
