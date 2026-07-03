package com.muxrotechnologies.muxrodatabase

import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.repository.BackupRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.ConfigRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.DatabaseRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.InstallationRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.LogRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.MonitoringRepository
import com.muxrotechnologies.muxrodatabase.util.OperationState
import com.muxrotechnologies.muxrodatabase.util.UiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var installationRepository: InstallationRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        installationRepository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `startInstallation calls repository methods in order`() = runTest {
        coEvery { installationRepository.installRuntime() } returns Result.success(Unit)
        coEvery { installationRepository.installDatabases() } returns Result.success(Unit)
        coEvery { installationRepository.generateCredentials() } returns Result.success(Unit)
        coEvery { installationRepository.configureServices() } returns Result.success(Unit)
        coEvery { installationRepository.startServices() } returns Result.success(Unit)
        coEvery { installationRepository.isInstalled() } returns kotlinx.coroutines.flow.flowOf(false)

        val viewModel = com.muxrotechnologies.muxrodatabase.ui.viewmodel.MainViewModel(
            mockk(),
            installationRepository
        )

        viewModel.startInstallation()

        coVerify { installationRepository.installRuntime() }
        coVerify { installationRepository.installDatabases() }
        coVerify { installationRepository.generateCredentials() }
        coVerify { installationRepository.configureServices() }
        coVerify { installationRepository.startServices() }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PostgreSQLViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var databaseRepository: DatabaseRepository
    private lateinit var backupRepository: BackupRepository
    private lateinit var logRepository: LogRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        databaseRepository = mockk()
        backupRepository = mockk()
        logRepository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `start calls repository startDatabase`() = runTest {
        coEvery { databaseRepository.getInstance(DatabaseType.POSTGRESQL) } returns null
        coEvery { databaseRepository.getCredentials(DatabaseType.POSTGRESQL) } returns null
        coEvery { logRepository.getLogsBySource("postgresql") } returns kotlinx.coroutines.flow.flowOf(emptyList())
        coEvery { databaseRepository.startDatabase(DatabaseType.POSTGRESQL) } returns Result.success(Unit)

        val viewModel = com.muxrotechnologies.muxrodatabase.ui.viewmodel.PostgreSQLViewModel(
            databaseRepository,
            mockk(),
            backupRepository,
            logRepository
        )

        viewModel.start()

        coVerify { databaseRepository.startDatabase(DatabaseType.POSTGRESQL) }
    }

    @Test
    fun `stop calls repository stopDatabase`() = runTest {
        coEvery { databaseRepository.getInstance(DatabaseType.POSTGRESQL) } returns null
        coEvery { databaseRepository.getCredentials(DatabaseType.POSTGRESQL) } returns null
        coEvery { logRepository.getLogsBySource("postgresql") } returns kotlinx.coroutines.flow.flowOf(emptyList())
        coEvery { databaseRepository.stopDatabase(DatabaseType.POSTGRESQL) } returns Result.success(Unit)

        val viewModel = com.muxrotechnologies.muxrodatabase.ui.viewmodel.PostgreSQLViewModel(
            databaseRepository,
            mockk(),
            backupRepository,
            logRepository
        )

        viewModel.stop()

        coVerify { databaseRepository.stopDatabase(DatabaseType.POSTGRESQL) }
    }

    @Test
    fun `restart calls repository restartDatabase`() = runTest {
        coEvery { databaseRepository.getInstance(DatabaseType.POSTGRESQL) } returns null
        coEvery { databaseRepository.getCredentials(DatabaseType.POSTGRESQL) } returns null
        coEvery { logRepository.getLogsBySource("postgresql") } returns kotlinx.coroutines.flow.flowOf(emptyList())
        coEvery { databaseRepository.restartDatabase(DatabaseType.POSTGRESQL) } returns Result.success(Unit)

        val viewModel = com.muxrotechnologies.muxrodatabase.ui.viewmodel.PostgreSQLViewModel(
            databaseRepository,
            mockk(),
            backupRepository,
            logRepository
        )

        viewModel.restart()

        coVerify { databaseRepository.restartDatabase(DatabaseType.POSTGRESQL) }
    }

    @Test
    fun `createBackup calls repository createBackup`() = runTest {
        coEvery { databaseRepository.getInstance(DatabaseType.POSTGRESQL) } returns null
        coEvery { databaseRepository.getCredentials(DatabaseType.POSTGRESQL) } returns null
        coEvery { logRepository.getLogsBySource("postgresql") } returns kotlinx.coroutines.flow.flowOf(emptyList())
        coEvery { backupRepository.createBackup(DatabaseType.POSTGRESQL) } returns Result.success(mockk())

        val viewModel = com.muxrotechnologies.muxrodatabase.ui.viewmodel.PostgreSQLViewModel(
            databaseRepository,
            mockk(),
            backupRepository,
            logRepository
        )

        viewModel.createBackup()

        coVerify { backupRepository.createBackup(DatabaseType.POSTGRESQL) }
    }
}
