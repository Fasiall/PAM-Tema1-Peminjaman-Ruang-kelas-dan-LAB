package com.example.tugas_minggu2

import com.example.tugas_minggu2.ai.AsistenPeminjaman
import com.example.tugas_minggu2.ai.AsistenPeminjamanGagal
import com.example.tugas_minggu2.data.RepositoriPeminjaman
import com.example.tugas_minggu2.di.modulUi
import com.example.tugas_minggu2.ui.viewmodel.FormPeminjamanViewModel
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse

val modulUji = module {
    single<RepositoriPeminjaman> { FakeRepositoriPeminjaman() }
    single<AsistenPeminjaman> { AsistenPeminjamanGagal() }
}

class ModulAplikasiTest : KoinTest {
    @BeforeTest
    fun mulai() {
        startKoin { modules(modulUi, modulUji) }
    }

    @AfterTest
    fun selesai() = stopKoin()

    @Test
    fun formViewModelDirakitKoin() {
        val vm = get<FormPeminjamanViewModel>()
        assertFalse(vm.uiState.value.bisaSimpan)
    }
}
