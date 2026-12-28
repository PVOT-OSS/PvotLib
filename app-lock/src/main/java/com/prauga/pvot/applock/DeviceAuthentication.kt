// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService

@Composable
internal fun rememberDeviceAuthentication(
    lock: PvotAppLock,
    title: String,
    onResult: (Boolean) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val result by rememberUpdatedState(onResult)
    val finish: (Boolean) -> Unit = { succeeded ->
        lock.finishAuthentication(succeeded)
        result(succeeded)
    }
    val credential =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            finish(it.resultCode == Activity.RESULT_OK)
        }
    return {
        lock.startAuthentication()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            showPrompt(context, title, finish)
        } else {
            val intent =
                context
                    .getSystemService<KeyguardManager>()
                    ?.createConfirmDeviceCredentialIntent(title, null)
            if (intent == null) finish(false) else credential.launch(intent)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun showPrompt(context: Context, title: String, finish: (Boolean) -> Unit) {
    val builder = BiometricPrompt.Builder(context).setTitle(title)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        builder.setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        )
    } else {
        @Suppress("DEPRECATION") builder.setDeviceCredentialAllowed(true)
    }
    builder
        .build()
        .authenticate(
            CancellationSignal(),
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult,
                ) {
                    finish(true)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    finish(false)
                }
            },
        )
}
