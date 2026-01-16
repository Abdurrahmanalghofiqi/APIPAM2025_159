package com.example.aplikasitokobaju.ui.penjual.produk.view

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
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.FormProdukErrorState
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.InsertProdukUiEvent
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.InsertProdukUiState
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.InsertProdukViewModel
import kotlinx.coroutines.launch

object DestinasiInsertProduk : DestinasiNavigasi {
    override val route = "insert_produk"
    override val titleRes = "Tambah Produk"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertProdukView(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InsertProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
){
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold (
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CostumeTopAppBar(
                title = DestinasiInsertProduk.titleRes,
                canNavigateBack = true,
                canRefresh = false,
                scrollBehavior = scrollBehavior,
                onRefresh = {},
                navigateUp = navigateBack
            )
        }
    ){ innerPadding ->
        InsertBodyProduk(
            uiState = viewModel.uiEvent,
            onValueChange = viewModel::updateInsertProdukState,
            onClick = {
                if (viewModel.validateProdukFields()){
                    coroutineScope.launch {
                        viewModel.insertProduk()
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
fun InsertBodyProduk(
    modifier: Modifier = Modifier,
    onValueChange: (InsertProdukUiEvent) -> Unit,
    uiState: InsertProdukUiState,
    onClick: () -> Unit
){
    Column (
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.padding(12.dp)
    ){
        FormProduk(
            insertProdukUiEvent = uiState.insertProdukUiEvent,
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
fun FormProduk(
    insertProdukUiEvent: InsertProdukUiEvent = InsertProdukUiEvent(),
    onValueChange: (InsertProdukUiEvent) -> Unit,
    errorState: FormProdukErrorState = FormProdukErrorState(),
    modifier: Modifier = Modifier
){
    val jenisFashion = listOf("Baju", "Kaos", "Celana", "Topi")

    Column (
        modifier = modifier.fillMaxWidth()
    ){
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = insertProdukUiEvent.namaProduk,
            onValueChange = {
                onValueChange(insertProdukUiEvent.copy(namaProduk = it))
            },
            label = { Text("Nama Produk") },
            isError = errorState.namaProduk != null,
            placeholder = { Text("Masukkan Nama Produk") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        Text(
            text = errorState.namaProduk ?: "",
            color = Color.Red
        )

        Text(text = "Jenis Fashion")
        Row (
            modifier = Modifier.fillMaxWidth()
        ){
            jenisFashion.forEach { sp ->
                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ){
                    RadioButton(
                        selected = insertProdukUiEvent.jenisFashion == sp,
                        onClick = {
                            onValueChange(insertProdukUiEvent.copy(jenisFashion = sp))
                        },
                    )
                    Text(text = sp)
                }
            }
        }
        Text(
            text = errorState.jenisFashion ?: "",
            color = Color.Red
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = insertProdukUiEvent.harga.toString(),
            onValueChange = {
                val newHarga = if (it.isEmpty()) 0 else it.toIntOrNull() ?: 0
                onValueChange(insertProdukUiEvent.copy(harga = newHarga))
            },
            label = { Text("Harga") },
            isError = errorState.harga != null,
            placeholder = { Text("Masukkan Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Text(
            text = errorState.harga ?: "",
            color = Color.Red
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = insertProdukUiEvent.stok.toString(),
            onValueChange = {
                val newStok = if (it.isEmpty()) 0 else it.toIntOrNull() ?: 0
                onValueChange(insertProdukUiEvent.copy(stok = newStok))
            },
            label = { Text("Stok") },
            isError = errorState.stok != null,
            placeholder = { Text("Masukkan Stok (jika kosong isi 0)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Text(
            text = errorState.stok ?: "",
            color = Color.Red
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = insertProdukUiEvent.terjual.toString(),
            onValueChange = {
                val newTerjual = if (it.isEmpty()) 0 else it.toIntOrNull() ?: 0
                onValueChange(insertProdukUiEvent.copy(terjual = newTerjual))
            },
            label = { Text("Terjual") },
            isError = errorState.terjual != null,
            placeholder = { Text("Masukkan Terjual (jika belum terjual isi 0)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Text(
            text = errorState.terjual ?: "",
            color = Color.Red
        )

        Divider(thickness = 5.dp)

        Text("ISI SEMUA DATA")
    }
}