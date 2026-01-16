package com.example.aplikasitokobaju.ui.customwidget

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplikasitokobaju.R

@Composable
fun CostumeBottomAppBar(
    navigateUser: () -> Unit = {},
    navigateTransaksi: () -> Unit = {},
    navigateProduk: () -> Unit = {},
    activeMenu: String,
    userRole: String, // ROLE DITERIMA DARI VIEWMODEL
    modifier: Modifier = Modifier
) {
    BottomAppBar(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .shadow(10.dp),
        containerColor = Color(0xFF1E88E5),
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconWithText(
                isActive = activeMenu == "Produk",
                iconRes = R.drawable.order,
                text = "Produk",
                onClick = navigateProduk
            )

            IconWithText(
                isActive = activeMenu == "Transaksi",
                iconRes = R.drawable.rupiah,
                text = "Transaksi",
                onClick = navigateTransaksi
            )

            if (userRole == "PENJUAL") {
                IconWithText(
                    isActive = activeMenu == "User",
                    iconRes = R.drawable.user,
                    text = "User",
                    onClick = navigateUser
                )
            }
        }
    }
}

@Composable
fun IconWithText(
    isActive: Boolean,
    @DrawableRes iconRes: Int,
    text: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 10.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = text,
            tint = if (isActive) Color.DarkGray else Color.White,
            modifier = Modifier.size(30.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (isActive) Color.DarkGray else Color.White,
            fontSize = 14.sp
        )
    }
}