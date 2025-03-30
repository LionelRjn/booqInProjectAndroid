package fr.uge.booqin.screen.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.uge.booqin.api.ApiResponse
import fr.uge.booqin.viewmodel.user.RegisterViewModel
import fr.uge.booqin.model.user.Country

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegistrationSuccess: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    var username by remember { mutableStateOf("") }
    var firstname by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var streetNumber by remember { mutableStateOf("") }
    var streetName by remember { mutableStateOf("") }
    var zipCode by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf(Country.FRANCE) } // Valeur par défaut: France
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showCountryDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val registrationState by viewModel.registrationState.collectAsState()

    LaunchedEffect(registrationState) {
        when (registrationState) {
            is ApiResponse.Success -> {
                onRegistrationSuccess()
                viewModel.resetState()
            }
            is ApiResponse.Error<*> -> {
                errorMessage = (registrationState as ApiResponse.Error<*>).message
            }
            else -> {}
        }
    }

    // Dialog pour la sélection du pays
    if (showCountryDialog) {
        Dialog(onDismissRequest = { showCountryDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Sélectionnez un pays",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Country.values().forEach { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCountry = country
                                    showCountryDialog = false
                                }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(text = getCountryDisplayName(country))
                        }
                        if(country != Country.values().last()) {
                            Divider()
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Inscription",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                // User information fields
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; errorMessage = null },
                    label = { Text("Nom d'utilisateur") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = firstname,
                    onValueChange = { firstname = it; errorMessage = null },
                    label = { Text("Prénom") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = lastname,
                    onValueChange = { lastname = it; errorMessage = null },
                    label = { Text("Nom") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = { Text("Email") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null },
                    label = { Text("Mot de passe") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true
                )

                // Address section
                Text(
                    text = "Adresse",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp)
                )

                OutlinedTextField(
                    value = streetNumber,
                    onValueChange = { streetNumber = it; errorMessage = null },
                    label = { Text("Numéro de rue") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                OutlinedTextField(
                    value = streetName,
                    onValueChange = { streetName = it; errorMessage = null },
                    label = { Text("Nom de la rue") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = zipCode,
                    onValueChange = { zipCode = it; errorMessage = null },
                    label = { Text("Code postal") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it; errorMessage = null },
                    label = { Text("Ville") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    singleLine = true
                )

                // Sélection du pays avec Box comme conteneur
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = getCountryDisplayName(selectedCountry),
                        onValueChange = { },
                        label = { Text("Pays") },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Sélectionner un pays"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                    )

                    // Couche transparente cliquable par-dessus le champ
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showCountryDialog = true }
                            .background(Color.Transparent)
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                Button(
                    onClick = {
                        if (validateInputs(
                                username, firstname, lastname, email, password,
                                streetNumber, streetName, zipCode, city, selectedCountry
                            )
                        ) {
                            viewModel.register(
                                username = username,
                                firstname = firstname,
                                lastname = lastname,
                                email = email,
                                password = password,
                                streetNumber = streetNumber.toIntOrNull() ?: 0,
                                streetName = streetName,
                                zipCode = zipCode.toIntOrNull() ?: 0,
                                city = city,
                                country = selectedCountry
                            )
                        } else {
                            errorMessage = "Veuillez remplir tous les champs obligatoires"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                ) {
                    Text(
                        text = "S'inscrire",
                        color = Color.White
                    )
                }

                when (registrationState) {
                    is ApiResponse.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(8.dp),
                            color = Color(0xFF2196F3)
                        )
                    }
                    else -> {}
                }

                TextButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = "Déjà un compte ? Se connecter",
                        color = Color(0xFF2196F3)
                    )
                }
            }
        }
    }
}

private fun getCountryDisplayName(country: Country): String {
    return when (country) {
        Country.FRANCE -> "France"
        Country.SPAIN -> "Espagne"
        Country.GERMANY -> "Allemagne"
        Country.USA -> "États-Unis"
        Country.UK -> "Royaume-Uni"
    }
}

private fun validateInputs(
    username: String, firstname: String, lastname: String, email: String, password: String,
    streetNumber: String, streetName: String, zipCode: String, city: String, country: Country?
): Boolean {
    return username.isNotBlank() && firstname.isNotBlank() && lastname.isNotBlank() &&
            email.isNotBlank() && password.isNotBlank() && streetNumber.isNotBlank() &&
            streetName.isNotBlank() && zipCode.isNotBlank() && city.isNotBlank() && country != null
}