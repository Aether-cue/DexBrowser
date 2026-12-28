package com.example

import android.app.Application
import com.example.data.BrowserLocalRepository
import com.example.data.BrowserSettingsRepository
import com.example.data.KomaDatabase
import com.example.data.LocalBackupManager
import com.example.data.WebAppManager
import com.example.data.WorkspaceStore
import com.example.diagnostics.CrashReporter
import com.example.engine.DownloadController
import com.example.engine.GeckoEngineManager

class AppContainer(application: Application) {
  val database: KomaDatabase = KomaDatabase.get(application)
  val localRepository: BrowserLocalRepository = BrowserLocalRepository(database)
  val settingsRepository: BrowserSettingsRepository = BrowserSettingsRepository(application)
  val backupManager: LocalBackupManager = LocalBackupManager(application)
  val workspaceStore: WorkspaceStore = WorkspaceStore(application)
  val webAppManager: WebAppManager = WebAppManager(application)
  val downloadController: DownloadController = DownloadController(application, localRepository)
  val geckoEngine: GeckoEngineManager = GeckoEngineManager(application)
}

class KomaApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    CrashReporter.install(this)
    container = AppContainer(this)
  }
}
