package com.example.aplikasitokobaju.ui.penjual.transaksi.view

import android.os.Build
import androidx.annotation.RequiresApi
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
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.model.Transaksi
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.customwidget.CostumeTopAppBar
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel.DetailTransaksiUiState
import com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel.DetailTransaksiViewModel
import com.example.aplikasitokobaju.ui.penjual.user.view.OnError
import com.example.aplikasitokobaju.ui.penjual.user.view.OnLoading
import com.example.aplikasitokobaju.utils.formatTanggal

object DestinasiDetailTransaksi : DestinasiNavigasi {
    override val route = "detail_transaksi"
    override val titleRes = "Detail Transaksi"
    const val ID = "idTransaksi"
    val routeWithArg = "$route/{$ID}"
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTransaksiView(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailTransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            CostumeTopAppBar(
                title = DestinasiDetailTransaksi.titleRes,
                canNavigateBack = true,
                canRefresh = false,
                onRefresh = {},
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        DetailTransaksiStatus(
            modifier = Modifier.padding(innerPadding),
            detailTransaksiUiState = viewModel.transaksiDetailState,
            retryAction = { viewModel.getTransaksibyID() },
            userList = viewModel.userList,
            produkList = viewModel.produkList
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DetailTransaksiStatus(
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    userList: List<User>,
    produkList: List<Produk>,
    detailTransaksiUiState: DetailTransaksiUiState
) {
    when (detailTransaksiUiState) {
        is DetailTransaksiUiState.Loading -> OnLoading(modifier = modifier.fillMaxSize())

        is DetailTransaksiUiState.Success -> {
            if (detailTransaksiUiState.transaksi.idTransaksi.toString().isEmpty()) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Data tidak ditemukan.")
                }
            } else {
                ItemDetailTransaksi(
                    transaksi = detailTransaksiUiState.transaksi,
                    modifier = modifier.fillMaxWidth(),
                    userList = userList,
                    produkList = produkList
                )
            }
        }

        is DetailTransaksiUiState.Error -> OnError(retryAction, modifier = modifier.fillMaxSize())
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ItemDetailTransaksi(
    modifier: Modifier = Modifier,
    userList: List<User>,
    produkList: List<Produk>,
    transaksi: Transaksi
) {
    val userMap = userList.associate { it.idUser to it.nama }
    val user = userMap[transaksi.idUser] ?: ""

    val produkMap = produkList.associate { it.idProduk to it.namaProduk }
    val produk = produkMap[transaksi.idProduk] ?: ""

    Card (
        modifier = modifier.padding(16.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            ComponentDetailTransaksi(judul = "ID Transaksi", isinya = transaksi.idTransaksi.toString())
            ComponentDetailTransaksi(judul = "Pembeli", isinya = user)
            ComponentDetailTransaksi(judul = "Produk", isinya = produk)
            ComponentDetailTransaksi(judul = "Tanggal", isinya = formatTanggal(transaksi.tanggal))
            ComponentDetailTransaksi(judul = "Status", isinya = transaksi.status, isStatus = true)
        }
    }
}

@Composable
fun ComponentDetailTransaksi(
    modifier: Modifier = Modifier,
    judul: String,
    isinya: String,
    isStatus: Boolean = false
){
    fun colorStatus(status: String): Color {
        return when (status) {
            "DITERIMA" -> Color.Green
            "PENDING" -> Color.Yellow
            "DITOLAK" -> Color.Red
            else -> Color.Black
        }
    }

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
            fontWeight = FontWeight.Bold,
            color = if (isStatus) colorStatus(isinya) else Color.Black
        )
    }
}