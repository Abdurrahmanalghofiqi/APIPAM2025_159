package com.example.aplikasitokobaju.ui.penjual.produk.view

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
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.customwidget.CostumeTopAppBar
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.DetailProdukUiState
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.DetailProdukViewModel
import com.example.aplikasitokobaju.ui.penjual.user.view.OnError
import com.example.aplikasitokobaju.ui.penjual.user.view.OnLoading

object DestinasiDetailProduk : DestinasiNavigasi {
    override val route = "detail_produk"
    override val titleRes = "Detail Produk"
    const val ID = "idProduk"
    val routeWithArg = "$route/{$ID}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailProdukView(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            CostumeTopAppBar(
                title = DestinasiDetailProduk.titleRes,
                canNavigateBack = true,
                canRefresh = false,
                onRefresh = {},
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        DetailProdukStatus(
            modifier = Modifier.padding(innerPadding),
            detailProdukUiState = viewModel.produkDetailState,
            retryAction = { viewModel.getProdukbyID() }
        )
    }
}

@Composable
fun DetailProdukStatus(
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    detailProdukUiState: DetailProdukUiState
) {
    when (detailProdukUiState) {
        is DetailProdukUiState.Loading -> OnLoading(modifier = modifier.fillMaxSize())

        is DetailProdukUiState.Success -> {
            if (detailProdukUiState.produk.idProduk.toString().isEmpty()) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Data tidak ditemukan.")
                }
            } else {
                ItemDetailProduk(
                    produk = detailProdukUiState.produk,
                    modifier = modifier.fillMaxWidth()
                )
            }
        }

        is DetailProdukUiState.Error -> OnError(retryAction, modifier = modifier.fillMaxSize())
    }
}

@Composable
fun ItemDetailProduk(
    modifier: Modifier = Modifier,
    produk: Produk
) {
    Card (
        modifier = modifier.padding(16.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            ComponentDetailProduk(judul = "ID Produk", isinya = produk.idProduk.toString())
            ComponentDetailProduk(judul = "Nama Produk", isinya = produk.namaProduk)
            ComponentDetailProduk(judul = "Jenis Fashion", isinya = produk.jenisFashion)
            ComponentDetailProduk(judul = "Harga", isinya = produk.harga.toString())
            ComponentDetailProduk(judul = "Stok", isinya = produk.stok.toString())
            ComponentDetailProduk(judul = "Terjual", isinya = produk.terjual.toString())
        }
    }
}

@Composable
fun ComponentDetailProduk(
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