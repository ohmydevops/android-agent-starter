package dev.starter.app

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dev.starter.app.data.Store
import dev.starter.app.domain.*
import dev.starter.app.ui.*
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val model by viewModels<AppModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            StarterTheme(state.snapshot?.appearance ?: Appearance.System) {
                Root(state, model::change, model::theme, model::finishIntro, model::reload)
            }
        }
    }
}

data class State(val snapshot: Snapshot? = null, val error: Boolean = false)

class AppModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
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
