package com.example.aplikasitokobaju.ui.pembeli.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.auth.view.DestinasiLogin
import com.example.aplikasitokobaju.ui.customwidget.CostumeBottomAppBar
import com.example.aplikasitokobaju.ui.customwidget.TopAppBarHome
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.pembeli.viewmodel.RiwayatTransaksiUiState
import com.example.aplikasitokobaju.ui.pembeli.viewmodel.RiwayatTransaksiViewModel
import com.example.aplikasitokobaju.utils.formatTanggal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class RiwayatTransaksiFilter {
    ALL, TODAY, LAST_7_DAYS, THIS_MONTH
}

object DestinasiRiwayatTransaksi : DestinasiNavigasi {
    override val route = "riwayat_transaksi"
    override val titleRes = "Riwayat Transaksi"
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatTransaksiView(
    navController: NavController,
    navigateProduk: () -> Unit = {},
    navigateTransaksi: () -> Unit = {},
    modifier: Modifier = Modifier,
    activeMenu: String,
    viewModel: RiwayatTransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {

    var selectedFilter by rememberSaveable {
        mutableStateOf(RiwayatTransaksiFilter.ALL)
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
                title = DestinasiRiwayatTransaksi.titleRes,
                username = viewModel.username
            )
        },
        bottomBar = {
            CostumeBottomAppBar(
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
                FilterButton("Semua", selectedFilter == RiwayatTransaksiFilter.ALL) {
                    selectedFilter = RiwayatTransaksiFilter.ALL
                }
                FilterButton("Hari Ini", selectedFilter == RiwayatTransaksiFilter.TODAY) {
                    selectedFilter = RiwayatTransaksiFilter.TODAY
                }
                FilterButton("7 Hari", selectedFilter == RiwayatTransaksiFilter.LAST_7_DAYS) {
                    selectedFilter = RiwayatTransaksiFilter.LAST_7_DAYS
                }
                FilterButton("Bulan Ini", selectedFilter == RiwayatTransaksiFilter.THIS_MONTH) {
                    selectedFilter = RiwayatTransaksiFilter.THIS_MONTH
                }
            }

            RiwayatTransaksiStatus(
                riwayatTransaksiUiState = viewModel.transaksiUiState,
                retryAction = { viewModel.getTransaksi() },
                modifier = Modifier.fillMaxSize(),
                selectedFilter = selectedFilter,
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
fun RiwayatTransaksiStatus(
    riwayatTransaksiUiState: RiwayatTransaksiUiState,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    selectedFilter: RiwayatTransaksiFilter,
    produkList: List<Produk>
) {
    when (riwayatTransaksiUiState) {
        is RiwayatTransaksiUiState.Loading -> OnLoadingRiwayat(modifier)

        is RiwayatTransaksiUiState.Success -> {

            val today = LocalDate.now()

            val filteredTransaksi = riwayatTransaksiUiState.transaksi
                .filter { transaksi ->
                    val date = Instant.parse(transaksi.tanggal)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()

                    when (selectedFilter) {
                        RiwayatTransaksiFilter.ALL -> true
                        RiwayatTransaksiFilter.TODAY -> date == today
                        RiwayatTransaksiFilter.LAST_7_DAYS ->
                            !date.isBefore(today.minusDays(6))
                        RiwayatTransaksiFilter.THIS_MONTH ->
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
                    produkList = produkList
                )
            }
        }

        is RiwayatTransaksiUiState.Error -> OnErrorRiwayat(retryAction, modifier)
    }
}

@Composable
fun OnLoadingRiwayat(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(200.dp),
        painter = painterResource(R.drawable.loading),
        contentDescription = "Loading"
    )
}

@Composable
fun OnErrorRiwayat(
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

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransaksiLayout(
    transaksi: List<Transaksi>,
    modifier: Modifier = Modifier,
    produkList: List<Produk>,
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
                    .fillMaxWidth(),
                produkList = produkList
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransaksiCard(
    transaksi: Transaksi,
    modifier: Modifier = Modifier,
    produkList: List<Produk>
) {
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

            /* ===== HEADER ===== */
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
                        text = "Tanggal",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = formatTanggal(transaksi.tanggal),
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
        }
    }
}