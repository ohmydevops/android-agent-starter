package dev.starter.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.starter.app.data.SettingsRepository
import dev.starter.app.domain.Appearance
import dev.starter.app.domain.Snapshot
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class State(val snapshot: Snapshot? = null, val error: Boolean = false)

class AppModel(private val store: SettingsRepository) : ViewModel() {
    private val current = MutableStateFlow(State())
    val state = current.asStateFlow()
    private var reader: Job? = null
    init { reload() }

    fun reload() {
        reader?.cancel()
        reader = viewModelScope.launch {
            store.snapshots.catch { if (it is IOException) current.value = State(error = true) else throw it }
                .collect { current.value = State(it) }
        }
    }
    private fun write(block: suspend () -> Unit) {
        viewModelScope.launch {
            try { block() } catch (_: IOException) { current.update { it.copy(error = true) } }
        }
    }
    fun change(delta: Int) = write { store.increment(delta) }
    fun theme(value: Appearance) = write { store.setTheme(value) }
    fun finishIntro() = write { store.completeGuide() }
}
