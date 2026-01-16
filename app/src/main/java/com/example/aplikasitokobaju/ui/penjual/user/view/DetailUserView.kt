package com.example.aplikasitokobaju.ui.penjual.user.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.customwidget.CostumeTopAppBar
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.DetailUserUiState
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.DetailUserViewModel

object DestinasiDetailUser : DestinasiNavigasi {
    override val route = "detail_user"
    override val titleRes = "Detail User"
    const val ID = "idUser"
    val routeWithArg = "$route/{$ID}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailUserView(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailUserViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            CostumeTopAppBar(
                title = DestinasiDetailUser.titleRes,
                canNavigateBack = true,
                canRefresh = false,
                onRefresh = {},
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        DetailUserStatus(
            modifier = Modifier.padding(innerPadding),
            detailUserUiState = viewModel.userDetailState,
            retryAction = { viewModel.getUserbyID() }
        )
    }
}

@Composable
fun DetailUserStatus(
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    detailUserUiState: DetailUserUiState
) {
    when (detailUserUiState) {
        is DetailUserUiState.Loading -> OnLoading(modifier = modifier.fillMaxSize())

        is DetailUserUiState.Success -> {
            if (detailUserUiState.user.idUser.toString().isEmpty()) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Data tidak ditemukan.")
                }
            } else {
                ItemDetailUser(
                    user = detailUserUiState.user,
                    modifier = modifier.fillMaxWidth()
                )
            }
        }

        is DetailUserUiState.Error -> OnError(retryAction, modifier = modifier.fillMaxSize())
    }
}

@Composable
fun ItemDetailUser(
    modifier: Modifier = Modifier,
    user: User
) {
    Card (
        modifier = modifier.padding(16.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            ComponentDetailUser(judul = "ID User", isinya = user.idUser.toString())
            ComponentDetailUser(judul = "Nama User", isinya = user.nama)
            ComponentDetailUser(judul = "Email", isinya = user.email)
            ComponentDetailUser(judul = "Password", isinya = user.password ?: "-")
            ComponentDetailUser(judul = "Role", isinya = user.role)
        }
    }
}

@Composable
fun ComponentDetailUser(
    modifier: Modifier = Modifier,
    judul: String,
    isinya: String,
){
    Column (
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "$judul : ",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Text(
            text = isinya,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}