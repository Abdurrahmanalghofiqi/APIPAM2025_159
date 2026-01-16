package com.rafi.aplikasitokobaju.ui.User.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.customwidget.CostumeTopAppBar
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.FormUserErrorState
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.InsertUserUiEvent
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.InsertUserUiState
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.InsertUserViewModel
import kotlinx.coroutines.launch

object DestinasiInsertUser: DestinasiNavigasi {
    override val route = "insert_user"
    override val titleRes = "Tambah User"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertUserView(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InsertUserViewModel = viewModel(factory = PenyediaViewModel.Factory)
){
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold (
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CostumeTopAppBar(
                title = DestinasiInsertUser.titleRes,
                canNavigateBack = true,
                canRefresh = false,
                scrollBehavior = scrollBehavior,
                onRefresh = {},
                navigateUp = navigateBack
            )
        }
    ){ innerPadding ->
        InsertBodyUser(
            uiState = viewModel.uiEvent,
            onValueChange = viewModel::updateInsertUserState,
            onClick = {
                if (viewModel.validateUserFields()){
                    coroutineScope.launch {
                        viewModel.insertUser()
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun InsertBodyUser(
    modifier: Modifier = Modifier,
    onValueChange: (InsertUserUiEvent) -> Unit,
    uiState: InsertUserUiState,
    onClick: () -> Unit
){
    Column (
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.padding(12.dp)
    ){
        FormUser(
            insertUserUiEvent = uiState.insertUserUiEvent,
            onValueChange = onValueChange,
            errorState = uiState.isEntryValid,
            modifier = Modifier.fillMaxWidth()
        )
        Button (
            onClick = onClick,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ){
            Text(text = "Simpan")
        }
    }
}

@Composable
fun FormUser(
    insertUserUiEvent: InsertUserUiEvent = InsertUserUiEvent(),
    onValueChange: (InsertUserUiEvent) -> Unit,
    errorState: FormUserErrorState = FormUserErrorState(),
    modifier: Modifier = Modifier
){
    val role = listOf("PENJUAL", "PEMBELI")

    Column (
        modifier = modifier.fillMaxWidth()
    ){
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = insertUserUiEvent.nama,
            onValueChange = {
                onValueChange(insertUserUiEvent.copy(nama = it))
            },
            label = { Text("Nama User") },
            isError = errorState.nama != null,
            placeholder = { Text("Masukkan Nama User") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        Text(
            text = errorState.nama ?: "",
            color = Color.Red
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = insertUserUiEvent.email,
            onValueChange = {
                onValueChange(insertUserUiEvent.copy(email = it))
            },
            label = { Text("Email") },
            isError = errorState.email != null,
            placeholder = { Text("Masukkan Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Text(
            text = errorState.email ?: "",
            color = Color.Red
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = insertUserUiEvent.password,
            onValueChange = {
                onValueChange(insertUserUiEvent.copy(password = it))
            },
            label = { Text("Password") },
            isError = errorState.password != null,
            placeholder = { Text("Masukkan Password") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Text(
            text = errorState.password ?: "",
            color = Color.Red
        )

        Text(text = "Role")
        Row (
            modifier = Modifier.fillMaxWidth()
        ){
            role.forEach { sp ->
                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ){
                    RadioButton(
                        selected = insertUserUiEvent.role == sp,
                        onClick = {
                            onValueChange(insertUserUiEvent.copy(role = sp))
                        },
                    )
                    Text(text = sp)
                }
            }
        }
        Text(
            text = errorState.role ?: "",
            color = Color.Red
        )

        Divider(thickness = 5.dp)

        Text("ISI SEMUA DATA")
    }
}