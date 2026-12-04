package com.example.tugas_minggu2.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberPengelolaBerkasBukti(): PengelolaBerkasBukti =
    remember { FakePengelolaBerkasBukti() }
