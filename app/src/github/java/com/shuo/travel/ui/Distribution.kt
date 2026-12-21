package com.shuo.travel.ui

import android.app.Application
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shuo.travel.BuildConfig
import com.shuo.travel.R
import com.shuo.travel.ui.screens.UpdateSection
import com.shuo.travel.update.GitHubUpdateClient
import com.shuo.travel.update.UpdateController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay

class Distribution(app: Application, scope: CoroutineScope) {
    private val updates = UpdateController(app, scope,
        GitHubUpdateClient(app, BuildConfig.UPDATE_REPOSITORY, BuildConfig.VERSION_NAME))

    @Composable
    fun Effects(ready: Boolean, route: String, snackbar: SnackbarHostState, openSettings: () -> Unit) {
        val state by updates.state.collectAsStateWithLifecycle()
        val open by rememberUpdatedState(openSettings)
        val notice = stringResource(R.string.update_notice, state.release?.version?.toString().orEmpty())
        val action = stringResource(R.string.update_view)
        LaunchedEffect(ready) {
            if (ready && !BuildConfig.DEBUG) {
                delay(2_000)
                updates.check(manual = false)
            }
        }
        LaunchedEffect(state.release?.version) {
            if (state.release != null && route != "settings") {
                if (snackbar.showSnackbar(notice, action, withDismissAction = true,
                        duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed) open()
            }
        }
    }

    @Composable
    fun Settings() = UpdateSection(updates)
}
