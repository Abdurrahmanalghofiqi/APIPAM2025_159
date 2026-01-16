package com.example.aplikasitokobaju.ui.pembeli.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aplikasitokobaju.R
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.auth.view.DestinasiLogin
import com.example.aplikasitokobaju.ui.customwidget.CostumeBottomAppBar
import com.example.aplikasitokobaju.ui.customwidget.TopAppBarHome
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.pembeli.viewmodel.HomeDashboardUiState
import com.example.aplikasitokobaju.ui.pembeli.viewmodel.HomeDashboardViewModel
import java.text.NumberFormat
import java.util.Locale

object DestinasiDashboardPembeli : DestinasiNavigasi {
    override val route = "dashboard_pembeli"
    override val titleRes = "Dashboard Pembeli"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardPembeliView(
    navController: NavController,
    navigateTransaksi: () -> Unit = {},
    navigateProduk: () -> Unit = {},
    modifier: Modifier = Modifier,
    onDetailClick: (String) -> Unit = {},
    activeMenu: String,
    viewModel: HomeDashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.getProduk()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBarHome(
                onLogout = {
                    viewModel.logout {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                title = DestinasiDashboardPembeli.titleRes,
                username = viewModel.username
            )
        },
        bottomBar = {
            CostumeBottomAppBar(
                navigateUser = {},
                navigateProduk = navigateProduk,
                navigateTransaksi = navigateTransaksi,
                activeMenu = activeMenu,
                userRole = viewModel.userRole
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
        ) {

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                placeholder = { Text("Cari produk berdasarkan nama") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                singleLine = true
            )

            HomeDashboardStatus(
                homeProdukUiState = viewModel.produkUiState,
                retryAction = { viewModel.getProduk() },
                modifier = Modifier.fillMaxSize(),
                onDetailClick = onDetailClick,
                searchQuery = searchQuery
            )
        }
    }
}


@Composable
fun HomeDashboardStatus(
    homeProdukUiState: HomeDashboardUiState,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    onDetailClick: (String) -> Unit,
    searchQuery: String
){
    when (homeProdukUiState) {
        is HomeDashboardUiState.Loading -> OnLoading(modifier = modifier.fillMaxSize())

        is HomeDashboardUiState.Success -> {

            val sortedAndFilteredProduk = homeProdukUiState.produk
                .sortedByDescending { it.terjual }
                .filter {
                    it.namaProduk.contains(searchQuery, ignoreCase = true)
                }

            if (sortedAndFilteredProduk.isEmpty()) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Produk tidak ditemukan")
                }
            } else {
                DashboardLayout(
                    dashboard = sortedAndFilteredProduk,
                    modifier = modifier.fillMaxWidth(),
                    onDetailClick = {
                        onDetailClick(it.idProduk.toString())
                    }
                )
            }
        }

        is HomeDashboardUiState.Error -> OnError(retryAction, modifier = modifier.fillMaxSize())
    }
}


@Composable
fun OnLoading(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(200.dp),
        painter = painterResource(R.drawable.loading),
        contentDescription = "Loading"
    )
}

@Composable
fun OnError(
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.connection_error),
            contentDescription = ""
        )
        Text(
            text = "Loading Failed",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = retryAction,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Retry", color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Composable
fun DashboardLayout(
    dashboard: List<Produk>,
    modifier: Modifier = Modifier,
    onDetailClick: (Produk) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(dashboard) { dshbrd ->
            DashboardCard(
                produk = dshbrd,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDetailClick(dshbrd) }
            )
        }
    }
}

@Composable
fun DashboardCard(
    produk: Produk,
    modifier: Modifier = Modifier,
) {
    val formattedHarga = NumberFormat.getNumberInstance(Locale("id", "ID")).format(produk.harga)

    Card(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                )
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = produk.namaProduk.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = produk.namaProduk,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(thickness = 1.dp)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Harga",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = "Rp $formattedHarga",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Terjual",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = produk.terjual.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (produk.terjual > 0)
                            MaterialTheme.colorScheme.secondary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
