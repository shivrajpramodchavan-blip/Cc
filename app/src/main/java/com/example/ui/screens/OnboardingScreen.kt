package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.SafeCheckStrings
import com.example.model.AppLanguage
import com.example.ui.components.LanguageSwitcherBar
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.DeepOrange
import com.example.ui.theme.GentlePeach
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PeachBorder
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeOrange
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmCream

@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    strings: SafeCheckStrings,
    onLanguageSelected: (AppLanguage) -> Unit,
    onComplete: (name: String, mobile: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var mobileError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WarmCream, SoftCream, GentlePeach.copy(alpha = 0.45f))
                )
            )
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            LanguageSwitcherBar(
                selectedLanguage = currentLanguage,
                onLanguageSelected = onLanguageSelected
            )

            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(GentlePeach, SoftCream)
                        )
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_safecheck_logo),
                    contentDescription = stringResource(R.string.logo_description),
                    modifier = Modifier.size(84.dp)
                )
            }

            Surface(
                color = GentlePeach,
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(1.dp, PeachBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = DeepOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.exhibitionBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.displaySmall,
                color = DarkSlate,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = strings.welcomeTitle,
                style = MaterialTheme.typography.titleLarge,
                color = SafeOrange,
                textAlign = TextAlign.Center
            )

            Text(
                text = strings.welcomeSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSlate,
                textAlign = TextAlign.Center
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, PeachBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (nameError && it.isNotBlank()) nameError = false
                        },
                        label = { Text(strings.nameLabel) },
                        placeholder = { Text(strings.namePlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = SafeOrange
                            )
                        },
                        isError = nameError,
                        supportingText = if (nameError) {
                            { Text(strings.nameError, color = SignalRed) }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafeOrange,
                            unfocusedBorderColor = PeachBorder,
                            focusedContainerColor = SoftCream.copy(alpha = 0.5f),
                            unfocusedContainerColor = SoftCream.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(10)
                            mobile = digits
                            if (mobileError && digits.length == 10) mobileError = false
                        },
                        label = { Text(strings.mobileLabel) },
                        placeholder = { Text(strings.mobilePlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = null,
                                tint = SafeOrange
                            )
                        },
                        prefix = {
                            Text(
                                text = "+91 ",
                                fontWeight = FontWeight.Bold,
                                color = DarkSlate
                            )
                        },
                        isError = mobileError,
                        supportingText = if (mobileError) {
                            { Text(strings.mobileError, color = SignalRed) }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SafeOrange,
                            unfocusedBorderColor = PeachBorder,
                            focusedContainerColor = SoftCream.copy(alpha = 0.5f),
                            unfocusedContainerColor = SoftCream.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_mobile_input")
                    )

                    Button(
                        onClick = {
                            val validName = name.trim().isNotEmpty()
                            val validMobile = mobile.length == 10
                            nameError = !validName
                            mobileError = !validMobile
                            if (validName && validMobile) {
                                onComplete(name.trim(), mobile)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("activate_safecheck_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafeOrange,
                            contentColor = PureWhite
                        )
                    ) {
                        Text(
                            text = strings.startProtectingBtn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    initialName: String,
    initialMobile: String,
    strings: SafeCheckStrings,
    onDismiss: () -> Unit,
    onSave: (name: String, mobile: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var mobile by remember { mutableStateOf(initialMobile) }
    var nameError by remember { mutableStateOf(false) }
    var mobileError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = strings.editProfileTitle,
                style = MaterialTheme.typography.titleLarge,
                color = DarkSlate
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError && it.isNotBlank()) nameError = false
                    },
                    label = { Text(strings.nameLabel) },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text(strings.nameError, color = SignalRed) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(10)
                        mobile = digits
                        if (mobileError && digits.length == 10) mobileError = false
                    },
                    label = { Text(strings.mobileLabel) },
                    prefix = { Text("+91 ", fontWeight = FontWeight.Bold) },
                    isError = mobileError,
                    supportingText = if (mobileError) {
                        { Text(strings.mobileError, color = SignalRed) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val validName = name.trim().isNotEmpty()
                    val validMobile = mobile.length == 10
                    nameError = !validName
                    mobileError = !validMobile
                    if (validName && validMobile) {
                        onSave(name.trim(), mobile)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SafeOrange,
                    contentColor = PureWhite
                )
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelBtn, color = MutedSlate)
            }
        }
    )
}
