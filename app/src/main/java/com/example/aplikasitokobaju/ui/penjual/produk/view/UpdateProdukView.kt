package com.example.aplikasitokobaju.ui.penjual.produk.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasitokobaju.ui.PenyediaViewModel
import com.example.aplikasitokobaju.ui.customwidget.CostumeTopAppBar
import com.example.aplikasitokobaju.ui.navigation.DestinasiNavigasi
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.UpdateProdukViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object DestinasiUpdateProduk : DestinasiNavigasi {
    override val route = "update_produk"
    override val titleRes = "Update Produk"
    const val ID = "idProduk"
    val routeWithArg = "$route/{$ID}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProdukView(
    onBack: () -> Unit,
    onNavigate:()-> Unit,
    modifier: Modifier = Modifier,
    viewModel: UpdateProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
){
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold (
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CostumeTopAppBar(
                title = DestinasiUpdateProduk.titleRes,
                canNavigateBack = true,
                canRefresh = false,
                onRefresh = {},
                navigateUp = onBack
            )
        }
    ){ padding ->
        InsertBodyProduk(
            modifier = Modifier.padding(padding),
            onValueChange = viewModel::updateInsertProdukState,
            uiState = viewModel.updateProdukUiState,
            onClick = {
                coroutineScope.launch {
                    if (viewModel.validateProdukFields()){
                        viewModel.updateProduk()
                        delay(600)
                        withContext(Dispatchers.Main){
                            onNavigate()
                        }
                    }
                }
            }
        )
    }
}