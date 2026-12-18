package com.cinevault.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/** First screen: the address of the PC and the CineVault user name and password. */
@Composable
fun AuthScreen() {
    val cine = LocalCine.current
    val session = cine.session
    val scope = rememberCoroutineScope()

    var address by rememberSaveable { mutableStateOf(session.baseURL) }
    var username by rememberSaveable { mutableStateOf(session.username) }
    var password by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var registering by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun submit() {
        message = null
        busy = true
        val isNew = registering
        scope.launch {
            try {
                if (isNew) {
                    session.register(address, fullName, username, password, phone)
                } else {
                    session.login(address, username, password)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                message = e.message ?: "Could not sign in."
            }
            busy = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Theme.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.height(34.dp))
        Text("CINEVAULT", color = Theme.accent, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
        Text("Your movies from your PC", color = Theme.muted, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))

        TabRow(
            selectedTabIndex = if (registering) 1 else 0,
            containerColor = Theme.bg,
            contentColor = Color.White
        ) {
            Tab(selected = !registering, onClick = { registering = false }, text = { Text("Sign in") })
            Tab(selected = registering, onClick = { registering = true }, text = { Text("Create account") })
        }
        Spacer(Modifier.height(4.dp))

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("PC address") },
            placeholder = { Text("192.168.1.20:8750") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "On the PC: open CineVault, press the iPhone button (it also works for Android) and type the address it shows.",
            color = Theme.muted,
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth()
        )

        if (registering) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Your name") },
                singleLine = true,
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Mobile Money number (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("User name") },
            singleLine = true,
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        val m = message
        if (m != null) {
            Text(m, color = Theme.danger, fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (busy) CircularProgressIndicator(color = Theme.accent, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            PrimaryButton(
                text = if (registering) "Create account" else "Sign in",
                enabled = !busy,
                modifier = Modifier.weight(1f)
            ) { submit() }
        }
    }
}
