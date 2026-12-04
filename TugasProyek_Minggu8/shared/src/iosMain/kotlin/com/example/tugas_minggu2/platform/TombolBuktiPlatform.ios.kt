package com.example.tugas_minggu2.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

@Composable
actual fun rememberPengelolaBerkasBukti(): PengelolaBerkasBukti {
    return remember {
        object : PengelolaBerkasBukti {
            private val _statusIzin = MutableStateFlow<StatusIzin>(StatusIzin.BelumDiminta)
            override val statusIzin: StateFlow<StatusIzin> = _statusIzin.asStateFlow()

            override suspend fun cekStatusIzin(): StatusIzin = _statusIzin.value

            override suspend fun mintaIzin(): StatusIzin {
                _statusIzin.value = StatusIzin.Diterima
                return _statusIzin.value
            }

            override suspend fun pilihBerkasBukti(): HasilAksiPlatform<BerkasBukti> {
                if (_statusIzin.value !is StatusIzin.Diterima) {
                    return HasilAksiPlatform.IzinDitolak(_statusIzin.value)
                }
                return HasilAksiPlatform.Berhasil(
                    BerkasBukti(
                        namaBerkas = "foto_bukti_ios.jpg",
                        pathAtauUri = "ios://photos/foto_bukti_ios.jpg",
                        ukuranBytes = 128_000L
                    )
                )
            }

            override fun bukaPengaturanAplikasi() {
                val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
                UIApplication.sharedApplication.openURL(url)
            }
        }
    }
}
