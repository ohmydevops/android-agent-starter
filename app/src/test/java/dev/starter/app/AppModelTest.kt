package dev.starter.app

import androidx.lifecycle.viewModelScope
import dev.starter.app.data.SettingsRepository
import dev.starter.app.domain.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppModelTest {
    private val store = FakeSettings()
    private lateinit var model: AppModel

    @Before fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After fun tearDown() {
        model.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test fun failedReadCanRecoverWithoutShowingFirstRun() = runTest {
        store.unavailable = true
        model = AppModel(store)
        assertNull(model.state.value.snapshot)
        runCurrent()
        assertEquals(State(error = true), model.state.value)
        store.unavailable = false
        model.reload()
        runCurrent()
        assertEquals(State(Snapshot(7, Appearance.Dark, true)), model.state.value)
    }

    @Test fun failedWriteKeepsTheLastPersistedCount() = runTest {
        model = AppModel(store)
        runCurrent()
        store.unavailable = true
        model.change(1)
        runCurrent()
        assertTrue(model.state.value.error)
        assertEquals(7, model.state.value.snapshot?.total)
        store.unavailable = false
        model.reload()
        runCurrent()
        assertFalse(model.state.value.error)
        assertEquals(7, model.state.value.snapshot?.total)
        model.change(1)
        runCurrent()
        assertEquals(8, model.state.value.snapshot?.total)
    }
}

private class FakeSettings : SettingsRepository {
    var unavailable = false
    private val data = MutableStateFlow(Snapshot(7, Appearance.Dark, true))

    override val snapshots = data.onStart { checkAccess() }

    private fun checkAccess() {
        if (unavailable) throw IOException("Storage unavailable")
    }

    override suspend fun increment(delta: Int) {
        checkAccess()
        data.update { it.copy(total = nextTotal(it.total, delta)) }
    }

    override suspend fun setTheme(value: Appearance) {
        checkAccess()
        data.update { it.copy(appearance = value) }
    }

    override suspend fun completeGuide() {
        checkAccess()
        data.update { it.copy(introduced = true) }
    }
}
