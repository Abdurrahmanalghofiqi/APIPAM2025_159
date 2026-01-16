package com.example.aplikasitokobaju.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aplikasitokobaju.ui.auth.view.DestinasiLogin
import com.example.aplikasitokobaju.ui.auth.view.DestinasiRegister
import com.example.aplikasitokobaju.ui.auth.view.LoginView
import com.example.aplikasitokobaju.ui.auth.view.RegisterView
import com.example.aplikasitokobaju.ui.pembeli.view.DashboardPembeliView
import com.example.aplikasitokobaju.ui.pembeli.view.DestinasiDashboardPembeli
import com.example.aplikasitokobaju.ui.pembeli.view.DestinasiDetail
import com.example.aplikasitokobaju.ui.pembeli.view.DestinasiRiwayatTransaksi
import com.example.aplikasitokobaju.ui.pembeli.view.DetailView
import com.example.aplikasitokobaju.ui.pembeli.view.RiwayatTransaksiView
import com.example.aplikasitokobaju.ui.penjual.produk.view.DestinasiDetailProduk
import com.example.aplikasitokobaju.ui.penjual.produk.view.DestinasiHomeProduk
import com.example.aplikasitokobaju.ui.penjual.produk.view.DestinasiInsertProduk
import com.example.aplikasitokobaju.ui.penjual.produk.view.DestinasiUpdateProduk
import com.example.aplikasitokobaju.ui.penjual.produk.view.DetailProdukView
import com.example.aplikasitokobaju.ui.penjual.produk.view.HomeProdukView
import com.example.aplikasitokobaju.ui.penjual.produk.view.InsertProdukView
import com.example.aplikasitokobaju.ui.penjual.produk.view.UpdateProdukView
import com.example.aplikasitokobaju.ui.penjual.transaksi.view.DestinasiDetailTransaksi
import com.example.aplikasitokobaju.ui.penjual.transaksi.view.DestinasiHomeTransaksi
import com.example.aplikasitokobaju.ui.penjual.transaksi.view.DetailTransaksiView
import com.example.aplikasitokobaju.ui.penjual.transaksi.view.HomeTransaksiView
import com.example.aplikasitokobaju.ui.penjual.user.view.DestinasiDetailUser
import com.example.aplikasitokobaju.ui.penjual.user.view.DestinasiHomeUser
import com.example.aplikasitokobaju.ui.penjual.user.view.DestinasiUpdateUser
import com.example.aplikasitokobaju.ui.penjual.user.view.DetailUserView
import com.example.aplikasitokobaju.ui.penjual.user.view.HomeUserView
import com.example.aplikasitokobaju.ui.penjual.user.view.UpdateUserView
import com.rafi.aplikasitokobaju.ui.User.view.DestinasiInsertUser
import com.rafi.aplikasitokobaju.ui.User.view.InsertUserView

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PengelolaHalaman(
    navController: NavHostController = rememberNavController()
){
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = Modifier,
    ){
        composable(DestinasiLogin.route) {
            LoginView(
                onLoginPenjual = {
                    navController.navigate(DestinasiHomeProduk.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onLoginPembeli = {
                    navController.navigate(DestinasiDashboardPembeli.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterView(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onLoginClick = {
                    navController.navigate(DestinasiLogin.route)
                }
            )
        }

        // User
        composable(DestinasiHomeUser.route){
            HomeUserView(
                navigateToItemEntry = {
                    navController.navigate(DestinasiInsertUser.route)
                },
                onDetailClick = { id ->
                    navController.navigate("${DestinasiDetailUser.route}/$id")
                    println("PengelolaHalaman: idUser = $id")
                },
                onEditClick = { id ->
                    navController.navigate("${DestinasiUpdateUser.route}/$id")
                    println("PengelolaHalaman: idUser = $id")
                },
                navigateTransaksi = {
                    navController.navigate(DestinasiHomeTransaksi.route)
                },
                navigateProduk = {
                    navController.navigate(DestinasiHomeProduk.route)
                },
                activeMenu = "User",
                navController = navController
            )
        }

        composable(DestinasiInsertUser.route){
            InsertUserView(
                navigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable (
            DestinasiDetailUser.routeWithArg,
            arguments = listOf(
                navArgument(DestinasiDetailUser.ID) {
                    type = NavType.IntType
                }
            )
        ){
            val id = it.arguments?.getInt(DestinasiDetailUser.ID)

            id?.let { id ->
                DetailUserView(
                    navigateBack = {
                        navController.navigate(DestinasiHomeUser.route) {
                            popUpTo(DestinasiHomeUser.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }

        composable(
            DestinasiUpdateUser.routeWithArg,
            arguments = listOf(
                navArgument(DestinasiUpdateUser.ID){
                    type = NavType.IntType
                }
            )
        ){
            val id = it.arguments?.getInt(DestinasiUpdateUser.ID)
            id?.let { id ->
                UpdateUserView(
                    onBack = {
                        navController.popBackStack()
                    },
                    onNavigate = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // Produk
        composable(DestinasiHomeProduk.route){
            HomeProdukView(
                navigateToItemEntry = {
                    navController.navigate(DestinasiInsertProduk.route)
                },
                onDetailClick = {
                    id ->
                    navController.navigate("${DestinasiDetailProduk.route}/$id")
                    println("PengelolaHalaman: idProduk = $id")
                },
                onEditClick = {
                    id ->
                    navController.navigate("${DestinasiUpdateProduk.route}/$id")
                    println("PengelolaHalaman: idUser = $id")
                },
                navigateTransaksi = {
                    navController.navigate(DestinasiHomeTransaksi.route)
                },
                navigateUser = {
                    navController.navigate(DestinasiHomeUser.route)
                },
                activeMenu = "Produk",
                navController = navController
            )
        }
        composable(DestinasiInsertProduk.route){
            InsertProdukView(
                navigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable (
            DestinasiDetailProduk.routeWithArg,
            arguments = listOf(
                navArgument(DestinasiDetailProduk.ID) {
                    type = NavType.IntType
                }
            )
        ){
            val id = it.arguments?.getInt(DestinasiDetailProduk.ID)

            id?.let { id ->
                DetailProdukView(
                    navigateBack = {
                        navController.navigate(DestinasiHomeProduk.route) {
                            popUpTo(DestinasiHomeProduk.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }
        composable(
            DestinasiUpdateProduk.routeWithArg,
            arguments = listOf(
                navArgument(DestinasiUpdateProduk.ID){
                    type = NavType.IntType
                }
            )
        ){
            val id = it.arguments?.getInt(DestinasiUpdateProduk.ID)
            id?.let { id ->
                UpdateProdukView(
                    onBack = {
                        navController.popBackStack()
                    },
                    onNavigate = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // Transaksi
        composable(DestinasiHomeTransaksi.route){
            HomeTransaksiView(
                onDetailClick = {
                    id ->
                    navController.navigate("${DestinasiDetailTransaksi.route}/$id")
                    println("PengelolaHalaman: idTransaksi = $id")
                },
                navigateProduk = {
                    navController.navigate(DestinasiHomeProduk.route)
                },
                navigateUser = {
                    navController.navigate(DestinasiHomeUser.route)
                },
                activeMenu = "Transaksi",
                navController = navController
            )
        }
        composable (
            DestinasiDetailTransaksi.routeWithArg,
            arguments = listOf(
                navArgument(DestinasiDetailTransaksi.ID) {
                    type = NavType.IntType
                }
            )
        ){
            val id = it.arguments?.getInt(DestinasiDetailTransaksi.ID)

            id?.let { id ->
                DetailTransaksiView(
                    navigateBack = {
                        navController.navigate(DestinasiHomeTransaksi.route) {
                            popUpTo(DestinasiHomeTransaksi.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }


        // Pembeli
        composable(DestinasiDashboardPembeli.route) {
            DashboardPembeliView(
                onDetailClick = {
                    id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                    println("PengelolaHalaman: idProduk = $id")
                },
                navigateTransaksi = {
                    navController.navigate(DestinasiRiwayatTransaksi.route)
                },
                activeMenu = "Produk",
                navController = navController
            )
        }
        composable (
            DestinasiDetail.routeWithArg,
            arguments = listOf(
                navArgument(DestinasiDetail.ID) {
                    type = NavType.IntType
                }
            )
        ){
            val id = it.arguments?.getInt(DestinasiDetail.ID)

            id?.let { id ->
                DetailView(
                    navigateBack = {
                        navController.navigate(DestinasiDashboardPembeli.route) {
                            popUpTo(DestinasiDashboardPembeli.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        }
        composable(DestinasiRiwayatTransaksi.route) {
            RiwayatTransaksiView(
                navigateProduk = {
                    navController.navigate(DestinasiDashboardPembeli.route)
                },
                activeMenu = "Transaksi",
                navController = navController
            )
        }
    }
}