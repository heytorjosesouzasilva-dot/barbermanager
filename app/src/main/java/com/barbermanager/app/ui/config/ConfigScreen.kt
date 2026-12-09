package com.barbermanager.app.ui.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.barbermanager.app.data.remote.ApiProvider
import com.barbermanager.app.data.repository.Repository
import com.barbermanager.app.ui.common.AppField
import com.barbermanager.app.ui.common.ModuleScaffold
import com.barbermanager.app.ui.theme.SuccessGreen
import kotlinx.coroutines.launch

/** Permite trocar o endereço da API sem recompilar (o valor fica salvo em SharedPreferences). */
@Composable
fun ConfigScreen(onBack: () -> Unit) {
    var url by remember { mutableStateOf(ApiProvider.baseUrl()) }
    var resultado by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var testando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    fun salvar(): Boolean = try {
        ApiProvider.setBaseUrl(url)
        url = ApiProvider.baseUrl()
        true
    } catch (e: IllegalArgumentException) {
        resultado = "URL inválida. Exemplo: http://192.168.0.10:8000/" to false
        false
    }

    ModuleScaffold(title = "Configurações", onBack = onBack, snackbar = snackbar) { pad ->
        Column(
            Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Endereço da API", style = MaterialTheme.typography.titleMedium)
            Text(
                "O app não acessa o banco do Aiven diretamente: ele conversa com a API (pasta backend/), " +
                    "e é a API que se conecta ao MySQL do Aiven.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AppField(
                value = url,
                onValueChange = { url = it; resultado = null },
                label = "URL da API",
                keyboardType = KeyboardType.Uri
            )
            Text(
                "• Emulador do Android Studio: http://10.0.2.2:8000/\n" +
                    "• Celular real (mesmo Wi-Fi do PC): http://IP-DO-PC:8000/\n" +
                    "• API hospedada na internet: https://seu-dominio/",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { if (salvar()) resultado = "URL salva." to true },
                    modifier = Modifier.weight(1f)
                ) { Text("Salvar") }
                Button(
                    enabled = !testando,
                    onClick = {
                        if (salvar()) {
                            scope.launch {
                                testando = true
                                Repository.ping().fold(
                                    onSuccess = { resultado = "Conectado! ${it.mensagem}" to true },
                                    onFailure = { resultado = (it.message ?: "Falha na conexão.") to false }
                                )
                                testando = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    if (testando) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Testar conexão")
                }
            }
            resultado?.let { (msg, ok) ->
                Text(msg, color = if (ok) SuccessGreen else MaterialTheme.colorScheme.error)
            }
        }
    }
}
