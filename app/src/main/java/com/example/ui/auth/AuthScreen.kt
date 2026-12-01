package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseNetworkException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private fun resolveDefaultWebClientId(context: Context): String? {
    return try {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId == 0) null else context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

/** Arabic message for the usual Firebase auth failures. */
fun authErrorMessage(error: Exception): String {
    val raw = error.message.orEmpty()
    return when {
        error is FirebaseNetworkException || raw.contains("network", true) ->
            "مفيش اتصال بالإنترنت. اتأكد من الشبكة وجرب تاني."
        raw.contains("TOO_MANY_ATTEMPTS", true) || raw.contains("too many", true) ->
            "محاولات كتير في وقت قصير. استنى دقيقة وجرب تاني."
        error is FirebaseAuthUserCollisionException ->
            "الإيميل ده معمول بيه حساب قبل كده. جرّب تسجيل الدخول."
        error is FirebaseAuthWeakPasswordException ->
            "كلمة السر ضعيفة. خليها ٦ حروف أو أكتر."
        error is FirebaseAuthInvalidCredentialsException && raw.contains("email", true) ->
            "الإيميل مش مظبوط. اتأكد من كتابته."
        error is FirebaseAuthInvalidCredentialsException ->
            "الإيميل أو كلمة السر غلط. جرب تاني."
        raw.contains("user-not-found", true) || raw.contains("USER_NOT_FOUND", true) ->
            "مفيش حساب بالإيميل ده. اعمل حساب جديد."
        raw.contains("wrong-password", true) || raw.contains("INVALID_LOGIN_CREDENTIALS", true) ->
            "كلمة السر غلط. جرب تاني."
        else -> error.localizedMessage ?: "حصلت مشكلة، جرب تاني."
    }
}

fun signInWithEmail(
    email: String,
    password: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    scope.launch {
        try {
            Firebase.auth.signInWithEmailAndPassword(email.trim(), password).await()
            onAuthSuccess()
        } catch (e: Exception) {
            Log.w("Auth", "Email sign-in failed: ${e.message}")
            onAuthError(authErrorMessage(e))
        }
    }
}

fun signUpWithEmail(
    name: String,
    email: String,
    password: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    scope.launch {
        try {
            val result = Firebase.auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val cleanName = name.trim()
            if (cleanName.isNotEmpty()) {
                result.user?.updateProfile(
                    UserProfileChangeRequest.Builder().setDisplayName(cleanName.take(80)).build()
                )?.await()
            }
            onAuthSuccess()
        } catch (e: Exception) {
            Log.w("Auth", "Email sign-up failed: ${e.message}")
            onAuthError(authErrorMessage(e))
        }
    }
}

fun sendPasswordResetEmail(
    email: String,
    onSent: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(email.trim()).await()
            onSent()
        } catch (e: Exception) {
            Log.w("Auth", "Password reset failed: ${e.message}")
            onAuthError(authErrorMessage(e))
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onAuthError("تسجيل الدخول بجوجل مش متظبط في النسخة دي. استخدم الإيميل وكلمة السر تحت.")
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError("تعذر فتح نافذة تسجيل الدخول.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("نوع بيانات الاعتماد غير متوقع، حاول مرة أخرى.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(
                "تسجيل الدخول بجوجل مش شغال على النسخة دي. جرّب الإيميل وكلمة السر تحت."
            )
        }
    }
}

fun performSignOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

private enum class AuthMode { LOGIN, SIGNUP }

/**
 * Sign-in screen: email + password first (works everywhere, no extra setup), Google second.
 * The account is what keeps level, words and finished stories on every device.
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val canSubmit = email.isNotBlank() && password.length >= 6 && !busy

    fun submit() {
        if (!canSubmit) return
        errorMessage = null
        infoMessage = null
        busy = true
        if (mode == AuthMode.LOGIN) {
            signInWithEmail(
                email = email,
                password = password,
                onAuthSuccess = { busy = false; onAuthSuccess() },
                onAuthError = { busy = false; errorMessage = it },
                scope = scope
            )
        } else {
            signUpWithEmail(
                name = name,
                email = email,
                password = password,
                onAuthSuccess = { busy = false; onAuthSuccess() },
                onAuthError = { busy = false; errorMessage = it },
                scope = scope
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .widthIn(max = 520.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("LW", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "LingoWorld AI",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "سجّل دخولك، وتقدمك يفضل معاك: مستواك، كلماتك، والقصص اللي خلصتها.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = mode == AuthMode.LOGIN,
                                onClick = { mode = AuthMode.LOGIN; errorMessage = null; infoMessage = null },
                                label = { Text("تسجيل الدخول") },
                                modifier = Modifier.weight(1f).testTag("auth_mode_login")
                            )
                            FilterChip(
                                selected = mode == AuthMode.SIGNUP,
                                onClick = { mode = AuthMode.SIGNUP; errorMessage = null; infoMessage = null },
                                label = { Text("حساب جديد") },
                                modifier = Modifier.weight(1f).testTag("auth_mode_signup")
                            )
                        }

                        if (mode == AuthMode.SIGNUP) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it.take(60) },
                                label = { Text("اسمك") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("auth_name_field")
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it.trim() },
                            label = { Text("الإيميل") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("auth_email_field")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("كلمة السر") },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (passwordVisible) "إخفاء كلمة السر" else "إظهار كلمة السر"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("auth_password_field")
                        )

                        if (mode == AuthMode.SIGNUP && password.isNotEmpty() && password.length < 6) {
                            Text(
                                "كلمة السر لازم ٦ حروف على الأقل",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = { submit() },
                            enabled = canSubmit,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("auth_submit_button")
                        ) {
                            if (busy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Text(
                                    if (mode == AuthMode.LOGIN) "دخول" else "اعمل حساب",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (mode == AuthMode.LOGIN) {
                            TextButton(
                                onClick = {
                                    if (email.isBlank()) {
                                        errorMessage = "اكتب إيميلك الأول عشان نبعتلك رابط تغيير كلمة السر."
                                    } else {
                                        errorMessage = null
                                        infoMessage = null
                                        busy = true
                                        sendPasswordResetEmail(
                                            email = email,
                                            onSent = {
                                                busy = false
                                                infoMessage = "بعتنالك رابط تغيير كلمة السر على الإيميل. شوف الـ Spam لو مش لاقيه."
                                            },
                                            onAuthError = { busy = false; errorMessage = it },
                                            scope = scope
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("auth_forgot_password")
                            ) { Text("نسيت كلمة السر؟") }
                        }
                    }
                }

                errorMessage?.let { message ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                infoMessage?.let { message ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text("أو", modifier = Modifier.padding(horizontal = 10.dp), style = MaterialTheme.typography.labelMedium)
                    HorizontalDivider(Modifier.weight(1f))
                }

                OutlinedButton(
                    onClick = {
                        errorMessage = null
                        infoMessage = null
                        busy = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { busy = false; onAuthSuccess() },
                            onAuthError = { msg -> busy = false; errorMessage = msg },
                            scope = scope,
                            onAuthCancelled = { busy = false }
                        )
                    },
                    enabled = !busy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("google_sign_in_button")
                ) {
                    Text("الدخول بحساب Google", fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "تقدمك بيتحفظ على حسابك في السحابة، فتقدر تفتح التطبيق من أي موبايل وتلاقي كل حاجة زي ما هي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
