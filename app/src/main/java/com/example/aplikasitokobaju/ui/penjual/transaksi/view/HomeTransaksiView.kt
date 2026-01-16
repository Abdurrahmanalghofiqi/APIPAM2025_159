package com.example.aplikasitokobaju.ui.penjual.transaksi.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.aplikasitokobaju.model.Transaksi
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.auth.view.DestinasiLogin
import com.example.aplikasitokobaju.ui.customwidget.CostumeBottomAppBar
import com.example.aplikasitokobaju.ui.customwidget.TopAppBarHome
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel.HomeTransaksiUiState
import com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel.HomeTransaksiViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class TransaksiFilter {
    ALL, TODAY, LAST_7_DAYS, THIS_MONTH
}

object DestinasiHomeTransaksi : DestinasiNavigasi {
    override val route = "home_transaksi"
    override val titleRes = "List Transaksi"
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTransaksiView(
    navController: NavController,
    navigateUser: () -> Unit = {},
    navigateProduk: () -> Unit = {},
    navigateTransaksi: () -> Unit = {},
    modifier: Modifier = Modifier,
    onDetailClick: (String) -> Unit = {},
    activeMenu: String,
    viewModel: HomeTransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {

    var selectedFilter by rememberSaveable {
        mutableStateOf(TransaksiFilter.ALL)
    }

    LaunchedEffect(Unit) {
        viewModel.getTransaksi()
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
                title = DestinasiHomeTransaksi.titleRes,
                username = viewModel.username
            )
        },
        bottomBar = {
            CostumeBottomAppBar(
                navigateUser = navigateUser,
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilterButton("Semua", selectedFilter == TransaksiFilter.ALL) {
                    selectedFilter = TransaksiFilter.ALL
                }
                FilterButton("Hari Ini", selectedFilter == TransaksiFilter.TODAY) {
                    selectedFilter = TransaksiFilter.TODAY
                }
                FilterButton("7 Hari", selectedFilter == TransaksiFilter.LAST_7_DAYS) {
                    selectedFilter = TransaksiFilter.LAST_7_DAYS
                }
                FilterButton("Bulan Ini", selectedFilter == TransaksiFilter.THIS_MONTH) {
                    selectedFilter = TransaksiFilter.THIS_MONTH
                }
            }

            HomeTransaksiStatus(
                homeTransaksiUiState = viewModel.transaksiUiState,
                retryAction = { viewModel.getTransaksi() },
                modifier = Modifier.fillMaxSize(),
                onDetailClick = onDetailClick,
                selectedFilter = selectedFilter,
                userList = viewModel.userList,
                produkList = viewModel.produkList
            )
        }
    }
}

@Composable
fun FilterButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primary
            else
                Color.LightGray
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else Color.Black
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeTransaksiStatus(
    homeTransaksiUiState: HomeTransaksiUiState,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    onDetailClick: (String) -> Unit,
    selectedFilter: TransaksiFilter,
    userList: List<User>,
    produkList: List<Produk>
) {
    when (homeTransaksiUiState) {
        is HomeTransaksiUiState.Loading -> OnLoading(modifier)

        is HomeTransaksiUiState.Success -> {

            val today = LocalDate.now()

            val filteredTransaksi = homeTransaksiUiState.transaksi
                .filter { transaksi ->
                    val date = Instant.parse(transaksi.tanggal)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()

                    when (selectedFilter) {
                        TransaksiFilter.ALL -> true
                        TransaksiFilter.TODAY -> date == today
                        TransaksiFilter.LAST_7_DAYS ->
                            !date.isBefore(today.minusDays(6))
                        TransaksiFilter.THIS_MONTH ->
                            date.month == today.month && date.year == today.year
                    }
                }
                .sortedByDescending { it.tanggal }

            if (filteredTransaksi.isEmpty()) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Transaksi tidak ditemukan")
                }
            } else {
                TransaksiLayout(
                    transaksi = filteredTransaksi,
                    modifier = modifier,
                    onDetailClick = {
                        onDetailClick(it.idTransaksi.toString())
                    },
                    userList = userList,
                    produkList = produkList
                )
            }
        }

        is HomeTransaksiUiState.Error -> OnError(retryAction, modifier)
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
        Text("Loading Failed", modifier = Modifier.padding(16.dp))
        Button(onClick = retryAction) {
            Text("Retry")
        }
    }
}

@Composable
fun TransaksiLayout(
    transaksi: List<Transaksi>,
    modifier: Modifier = Modifier,
    onDetailClick: (Transaksi) -> Unit,
    userList: List<User>,
    produkList: List<Produk>,
    viewModel: HomeTransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(transaksi) { trnsk ->
            TransaksiCard(
                transaksi = trnsk,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDetailClick(trnsk) },
                userList = userList,
                produkList = produkList,
                isPenjual = viewModel.isPenjual,
                onUpdateStatus = { id, status ->
                    viewModel.updateStatusTransaksi(id, status)
                }
            )
        }
    }
}

@Composable
fun TransaksiCard(
    transaksi: Transaksi,
    modifier: Modifier = Modifier,
    userList: List<User>,
    produkList: List<Produk>,
    isPenjual: Boolean,
    onUpdateStatus: (Int, String) -> Unit
) {
    val userMap = userList.associate { it.idUser to it.nama }
    val user = userMap[transaksi.idUser] ?: ""

    val produkMap = produkList.associate { it.idProduk to it.namaProduk }
    val produk = produkMap[transaksi.idProduk] ?: ""

    fun colorStatus(status: String): Color {
        return when (status) {
            "DITERIMA" -> Color.Green
            "PENDING" -> Color.Yellow
            else -> Color.Red
        }
    }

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
                        text = produk.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = produk,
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
                        text = "Pembeli",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = user,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = transaksi.status,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorStatus(status = transaksi.status)
                    )
                }
            }
            if (isPenjual && transaksi.status == "PENDING") {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Button(
                        onClick = {
                            onUpdateStatus(transaksi.idTransaksi, "DITERIMA")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("DITERIMA", color = Color.White)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            onUpdateStatus(transaksi.idTransaksi, "DITOLAK")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("DITOLAK", color = Color.White)
                    }
                }
            }
        }
    }
}