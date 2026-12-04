package com.example.tugas_minggu2.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.tugas_minggu2.database.AppDatabase
import java.io.File

actual class DriverFactory {
    private var fileDb: File = defaultDatabaseFile()

    actual fun createDriver(): SqlDriver {
        fileDb.parentFile?.mkdirs()
        val databaseBaru = !fileDb.exists()
        val driver = JdbcSqliteDriver("jdbc:sqlite:${fileDb.absolutePath}")
        if (databaseBaru) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }

    companion object {
        fun dariBerkas(fileDb: File): DriverFactory = DriverFactory().apply {
            this.fileDb = fileDb
        }

        private fun defaultDatabaseFile(): File {
            val folder = File(System.getProperty("user.home"), ".peminjaman_ruang_lab")
            return File(folder, "peminjaman.db")
        }
    }
}
