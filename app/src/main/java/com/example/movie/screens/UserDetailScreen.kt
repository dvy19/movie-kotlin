package com.example.movie.auth

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.movie.createImagePart
import java.io.File
import java.io.FileOutputStream

data class CountryOption(
    val code: String, // ISO 3166-1 alpha-2 code for TMDb (e.g., "IN", "US")
    val name: String  // Label shown in the dropdown
)

val supportedCountries = listOf(
    CountryOption(code = "IN", name = "India"),
    CountryOption(code = "US", name = "United States"),
    CountryOption(code = "GB", name = "United Kingdom"),
    CountryOption(code = "KR", name = "South Korea"),
    CountryOption(code = "JP", name = "Japan"),
    CountryOption(code = "FR", name = "France"),
    CountryOption(code = "DE", name = "Germany"),
    CountryOption(code = "CA", name = "Canada")
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    rootNavController: NavController,

    ) {
    val context = LocalContext.current
    val sessionManager = SessionManager(context)
    val viewModel: AuthVM = viewModel()

    var selectedCountryCode by remember { mutableStateOf("IN") }
    var countryDropdownExpanded by remember { mutableStateOf(false) }

    val cityOptions = listOf("Delhi", "Mumbai", "Bangalore", "Chennai", "Kolkata")
    val genderOptions = listOf("male", "female", "Other")

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var name by rememberSaveable { mutableStateOf("") }
    var profileFilePath by rememberSaveable { mutableStateOf<String?>(null) }
    val profileFile = remember(profileFilePath) { profileFilePath?.let(::File) }

    var selectedGender by rememberSaveable { mutableStateOf("") }
    var selectedCity by rememberSaveable { mutableStateOf("") }
    var cityDropdownExpanded by remember { mutableStateOf(false) }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
        profileFilePath = uri?.let { copyPickedProfileImage(context, it) }
    }

    val userProfileState by viewModel.createUserState.collectAsState()

    val isFormValid = name.isNotBlank() &&
            selectedGender.isNotBlank() &&
            selectedCity.isNotBlank()

    val selectedCountry = supportedCountries.firstOrNull { it.code == selectedCountryCode }
        ?: supportedCountries.first()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    LaunchedEffect(userProfileState) {
        if (userProfileState is CreateUserState.Success) {
            rootNavController.navigate("main")
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    MaterialTheme(colorScheme = CineSphereDarkColors) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF181016),
                                MaterialTheme.colorScheme.background,
                                Color(0xFF080A0E)
                            )
                        )
                    )
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MovieFilter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(22.dp)
                            )
                        }
                        Text(
                            text = "CineSphere",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Complete your profile",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Set your region for TMDb catalog filtering and personalize your community card.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(20.dp),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            // Profile Avatar Picker
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (selectedImageUri != null) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outline
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable { imagePickerLauncher.launch("image/*") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selectedImageUri != null || profileFile != null) {
                                        AsyncImage(
                                            model = selectedImageUri ?: profileFile,
                                            contentDescription = "Selected profile photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.CameraAlt,
                                            contentDescription = "Upload profile photo",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Profile photo",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = profileFile?.name ?: "JPG or PNG from your device",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    OutlinedButton(
                                        onClick = { imagePickerLauncher.launch("image/*") },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = if (selectedImageUri == null) "Choose photo" else "Change photo",
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Name
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Display name") },
                                placeholder = { Text("Enter your name") },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(imageVector = Icons.Outlined.Person, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { focusManager.clearFocus() }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors
                            )

                            // Gender Selector
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Gender",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    genderOptions.forEach { gender ->
                                        val isSelected = selectedGender == gender
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedGender = gender },
                                            label = {
                                                Text(
                                                    text = gender.replaceFirstChar { it.uppercase() }
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }

                            // Country Dropdown (TMDb ISO 3166-1 alpha-2)
                            ExposedDropdownMenuBox(
                                expanded = countryDropdownExpanded,
                                onExpandedChange = { countryDropdownExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = "${selectedCountry.name} (${selectedCountry.code})",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                    label = { Text("Country / Region") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Outlined.Public, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryDropdownExpanded)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors
                                )

                                ExposedDropdownMenu(
                                    expanded = countryDropdownExpanded,
                                    onDismissRequest = { countryDropdownExpanded = false },
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    supportedCountries.forEach { country ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${country.name} (${country.code})",
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                selectedCountryCode = country.code
                                                sessionManager.saveCountry(selectedCountryCode)
                                                countryDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // City Dropdown
                            ExposedDropdownMenuBox(
                                expanded = cityDropdownExpanded,
                                onExpandedChange = { cityDropdownExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = selectedCity,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                    label = { Text("City") },
                                    placeholder = { Text("Select your city") },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Outlined.LocationCity, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityDropdownExpanded)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors
                                )

                                ExposedDropdownMenu(
                                    expanded = cityDropdownExpanded,
                                    onDismissRequest = { cityDropdownExpanded = false },
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    cityOptions.forEach { city ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = city,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                selectedCity = city
                                                cityDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (userProfileState is CreateUserState.Error) {
                                Text(
                                    text = (userProfileState as CreateUserState.Error).message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    sessionManager.saveCountry(selectedCountryCode)

                                    val imagePart =
                                        selectedImageUri?.let {

                                            createImagePart(
                                                context,
                                                it
                                            )

                                        }

                                    Log.d("m","clicked button")

                                    Log.d("cc",selectedCountryCode)

                                    sessionManager.saveCountry(selectedCountryCode)


                                    viewModel.createUserProfile(
                                        name=name,
                                        gender=selectedGender,
                                        city=selectedCity,
                                        profile=imagePart,
                                        country = selectedCountryCode
                                    )
                                },
                                enabled = isFormValid && userProfileState !is CreateUserState.Loading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                )
                            ) {
                                when (val state = userProfileState) {
                                    is CreateUserState.Loading -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    }
                                    is CreateUserState.Error -> {
                                        Text(text = "Retry Save Profile")
                                    }
                                    else -> {
                                        Text(text = "Save & Continue")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun copyPickedProfileImage(context: Context, uri: Uri): String? {
    return runCatching {
        val targetFile = File(context.cacheDir, "profile_upload.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output)
            }
        }
        targetFile.absolutePath
    }.getOrNull()
}

@Preview
@Composable
fun PreviewDetails(){
    UserDetailScreen(
        rootNavController = rememberNavController()
    )
}
