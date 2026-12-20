package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import lt.vilniustech.gsk.mkdfs_23.rusne.MainViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.data.DefaultContent
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red
import androidx.compose.ui.graphics.Color

@Composable
fun ContactScreen(vm: MainViewModel, wide: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("") }
    var triedSend by rememberSaveable { mutableStateOf(false) }

    val nameError = triedSend && name.isBlank()
    val emailError = triedSend && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val questionError = triedSend && question.isBlank()

    val myEmail = stringResource(R.string.email_address)
    val subject = stringResource(R.string.contact_subject, name.trim())
    val body = stringResource(R.string.contact_body, question.trim(), name.trim(), email.trim())

    SpriteBackground(
        listOf(SpritePlacement(DefaultContent.SPRITE_CORNER, Alignment.BottomStart, if (wide) 0.45f else 1f))
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(stringResource(R.string.contact_title), vm::toggleLanguage, onBack) },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.contact_intro), style = MaterialTheme.typography.bodyLarge)
                RedDivider()
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.contact_name)) },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text(stringResource(R.string.required_field)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(stringResource(R.string.contact_email)) },
                    isError = emailError,
                    supportingText = if (emailError) {
                        { Text(stringResource(R.string.contact_invalid_email)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text(stringResource(R.string.contact_question)) },
                    isError = questionError,
                    supportingText = if (questionError) {
                        { Text(stringResource(R.string.required_field)) }
                    } else null,
                    minLines = 5,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        triedSend = true
                        val valid = name.isNotBlank() && question.isNotBlank() &&
                            Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                        if (valid) context.openEmail(myEmail, subject, body)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Red),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.contact_send).uppercase())
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
    }
}
