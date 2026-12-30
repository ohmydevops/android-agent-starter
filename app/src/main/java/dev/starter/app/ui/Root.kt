package dev.starter.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import dev.starter.app.R
import dev.starter.app.State
import dev.starter.app.domain.*

@Composable
fun Root(
    state: State,
    change: (Int) -> Unit,
    theme: (Appearance) -> Unit,
    finishIntro: () -> Unit,
    retry: () -> Unit,
) {
    var settings by rememberSaveable { mutableStateOf(false) }
    var replay by rememberSaveable { mutableStateOf(false) }
    val snapshot = state.snapshot
    BackHandler(settings && !replay) { settings = false }
    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.Center) {
            when {
                state.error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.error))
                    Button(shape = actionShape, onClick = retry) { Text(stringResource(R.string.retry)) }
                }
                snapshot == null -> CircularProgressIndicator()
                else -> key(settings) {
                    Column(
                        Modifier.widthIn(max = 560.dp).fillMaxSize()
                            .verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        if (settings) {
                            TextButton(shape = actionShape, onClick = { settings = false }) { Text(stringResource(R.string.back)) }
                            Text(stringResource(R.string.appearance), style = MaterialTheme.typography.headlineMedium)
                            Appearance.entries.forEach { option ->
                                val label = when (option) {
                                    Appearance.System -> R.string.system
                                    Appearance.Light -> R.string.light
                                    Appearance.Dark -> R.string.dark
                                }
                                FilterChip(shape = actionShape, selected = snapshot.appearance == option,
                                    onClick = { theme(option) }, label = { Text(stringResource(label)) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp))
                            }
                            OutlinedButton(shape = actionShape, onClick = { replay = true }, modifier = Modifier.testTag("replay")) {
                                Text(stringResource(R.string.guide))
                            }
                        } else {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.app_name), Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleLarge)
                                TextButton(shape = actionShape, onClick = { settings = true }, modifier = Modifier.testTag("settings")) {
                                    Text(stringResource(R.string.settings))
                                }
                            }
                            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primaryContainer) {
                                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(stringResource(R.string.title), style = MaterialTheme.typography.headlineMedium)
                                    val fa = LocalConfiguration.current.locales[0].language == "fa"
                                    Text(formatTotal(snapshot.total, fa), style = MaterialTheme.typography.displayLarge,
                                        modifier = Modifier.testTag("total").semantics { liveRegion = LiveRegionMode.Polite })
                                    Text(stringResource(R.string.hint), style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                            Button(shape = actionShape, onClick = { change(1) }, enabled = snapshot.total < Int.MAX_VALUE,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("add")) {
                                Text(stringResource(R.string.add))
                            }
                            OutlinedButton(shape = actionShape, onClick = { change(-1) }, enabled = snapshot.total > 0,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("undo")) {
                                Text(stringResource(R.string.undo))
                            }
                        }
                    }
                }
            }
        }
    }
    if (!state.error && snapshot != null && (!snapshot.introduced || replay)) {
        val dismiss = { if (replay) replay = false else finishIntro() }
        AlertDialog(onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.guide)) },
            text = { Text(stringResource(R.string.help)) },
            confirmButton = {
                TextButton(shape = actionShape, onClick = dismiss, modifier = Modifier.testTag("done")) {
                    Text(stringResource(R.string.start))
                }
            })
    }
}
