package com.shuo.travel.ui

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shuo.travel.R
import com.shuo.travel.ui.components.Label
import com.shuo.travel.ui.components.Symbol
import kotlinx.coroutines.CoroutineScope

// Google Play manages installation and updates outside the application.
@Suppress("UNUSED_PARAMETER")
class Distribution(app: Application, scope: CoroutineScope) {
    @Composable
    fun Effects(ready: Boolean, route: String, snackbar: SnackbarHostState, openSettings: () -> Unit) = Unit

    @Composable
    fun Settings() {
        var showing by rememberSaveable { mutableStateOf(false) }
        Surface(onClick = { showing = true }, shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("privacy")) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Symbol("shield-check", size = 25, tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Label(stringResource(R.string.privacy_title), 15, weight = FontWeight.SemiBold)
                    Label(stringResource(R.string.privacy_summary), 12, MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Symbol("chevron-right", size = 18, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (showing) AlertDialog(
            onDismissRequest = { showing = false },
            title = { Text(stringResource(R.string.privacy_title)) },
            text = {
                SelectionContainer {
                    Text(stringResource(R.string.privacy_body),
                        Modifier.testTag("privacy-body").verticalScroll(rememberScrollState()))
                }
            },
            confirmButton = {
                TextButton({ showing = false }, Modifier.testTag("privacy-close")) {
                    Text(stringResource(R.string.privacy_close))
                }
            })
    }
}
