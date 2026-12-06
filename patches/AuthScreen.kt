from pathlib import Path

p = Path("app/src/main/java/com/example/ui/screens/AuthScreen.kt")
s = p.read_text()

def add_once(old, new):
    global s
    if new.strip() not in s:
        if old not in s:
            raise SystemExit("Patch anchor missing: " + old[:80])
        s = s.replace(old, new, 1)

add_once("import androidx.compose.material3.Text\n",
"""import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
""")
add_once("import com.example.ui.theme.SkullBone\n",
"""import com.example.ui.theme.SkullBone
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
""")
add_once("    var demoExpired by remember { mutableStateOf(false) }\n",
"""    var demoExpired by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(true) }
""")
anchor = """            Button(
                onClick = {
                    authError = null
                    isLoading = true
                    onGoogleSignInClicked("""
block = """            Text(
                text = if (isRegisterMode) "CREATE ACCOUNT WITH EMAIL" else "SIGN IN WITH EMAIL",
                style = MaterialTheme.typography.titleMedium,
                color = CyberGold,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it.trim() },
                modifier = Modifier.fillMaxWidth().testTag("email_input"),
                label = { Text("Email address") },
                singleLine = true,
                enabled = !isLoading,
                colors = TextFieldDefaults.colors(
                    focusedTextColor = SkullBone, unfocusedTextColor = SkullBone,
                    focusedContainerColor = CyberSteel, unfocusedContainerColor = CyberSteel,
                    focusedLabelColor = NeonBlue, unfocusedLabelColor = SkullBone.copy(alpha = 0.7f)
                )
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth().testTag("password_input"),
                label = { Text("Password (at least 6 characters)") },
                singleLine = true,
                enabled = !isLoading,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = SkullBone, unfocusedTextColor = SkullBone,
                    focusedContainerColor = CyberSteel, unfocusedContainerColor = CyberSteel,
                    focusedLabelColor = NeonBlue, unfocusedLabelColor = SkullBone.copy(alpha = 0.7f)
                )
            )
            Button(
                onClick = {
                    authError = null
                    val cleanEmail = email.trim()
                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                        authError = "Valid email address enter karo."
                    } else if (password.length < 6) {
                        authError = "Password kam se kam 6 characters ka hona chahiye."
                    } else {
                        isLoading = true
                        scope.launch {
                            try {
                                val auth = Firebase.auth
                                if (isRegisterMode) {
                                    auth.createUserWithEmailAndPassword(cleanEmail, password).await()
                                } else {
                                    auth.signInWithEmailAndPassword(cleanEmail, password).await()
                                }
                                isLoading = false
                                onAuthSuccess()
                            } catch (e: Exception) {
                                isLoading = false
                                authError = when (e) {
                                    is FirebaseAuthUserCollisionException -> "Is email se account pehle se bana hai. Sign In chuno."
                                    is FirebaseAuthWeakPasswordException -> "Password kamzor hai. Kam se kam 6 characters rakho."
                                    is FirebaseAuthInvalidCredentialsException -> "Email ya password galat hai. Email dobara check karo."
                                    else -> e.localizedMessage ?: "Firebase authentication failed."
                                }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                shape = CutCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = ObsidianBlack),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("email_auth_button")
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ObsidianBlack)
                else Text(if (isRegisterMode) "REGISTER WITH EMAIL" else "SIGN IN WITH EMAIL", fontWeight = FontWeight.Bold)
            }
            TextButton(
                onClick = { isRegisterMode = !isRegisterMode; authError = null },
                enabled = !isLoading
            ) {
                Text(if (isRegisterMode) "Already registered? Sign in" else "New here? Create account", color = CyberGold)
            }

            Button(
                onClick = {
                    authError = null
                    isLoading = true
                    onGoogleSignInClicked("""
add_once(anchor, block)
s = s.replace('text = "Secured by Google Identity & Firebase App Check",',
              'text = "Secured by Firebase Authentication",')
p.write_text(s)
print("Firebase email/password auth patch applied.")
