package com.example.tr.uitr.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.tr.ui.theme.BgLight
import com.example.tr.ui.theme.DarkNavy
import com.example.tr.ui.theme.PurplePrimary
import com.example.tr.ui.theme.TextGray
import com.example.tr.uitr.navigation.Screen
import com.example.tr.uitr.viewmodel.AuthViewModel
import com.example.tr.uitr.components.AppDrawer
import kotlinx.coroutines.launch

// 🔴 1. STRUKTUR DATA BOTTOM NAV ITEM
data class ProfilBottomNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilEmployeeScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    val utamaHijau = Color(0xFF0F6E52) // Warna dasar hijau utama aplikasi

    val user = authViewModel.user
    val userName = user?.name ?: "User"
    val userRole = user?.role ?: "Employee"

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // 🔴 2. DAFTAR NAV ITEM UNTUK NAVBAR BOTTOM
    val items = listOf(
        ProfilBottomNavItem("Home", Screen.DashboardKasir.route, Icons.Outlined.Home, Icons.Filled.Home),
        ProfilBottomNavItem("Transaksi", Screen.TransaksiBaru.route, Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
        ProfilBottomNavItem("Absensi", Screen.Absensi.route, Icons.Outlined.Schedule, Icons.Filled.Schedule),
        ProfilBottomNavItem("Profil", Screen.Profil.route, Icons.Outlined.Person, Icons.Filled.Person)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                navController = navController,
                currentRoute = currentRoute,
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            containerColor = BgLight,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Profil", fontWeight = FontWeight.Bold, color = DarkNavy) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = DarkNavy)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BgLight)
                )
            },
            // 🔴 3. TAMBAHKAN BOTTOM BAR DI SINI
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    items.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (!isSelected) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            label = { Text(item.title, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                                    contentDescription = item.title
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = utamaHijau,
                                selectedTextColor = utamaHijau,
                                indicatorColor = utamaHijau.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues) // 🔴 Mencegah bagian tombol keluar tertutup oleh Navbar
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // Profile Header
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(PurplePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = userName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
                Text(text = userRole, fontSize = 16.sp, color = TextGray)

                Spacer(modifier = Modifier.height(40.dp))

                // Menu Options
                ProfileMenuItem(icon = Icons.Outlined.Person, label = "Edit Profil")
                ProfileMenuItem(icon = Icons.Outlined.Settings, label = "Pengaturan")
                ProfileMenuItem(icon = Icons.Outlined.HelpOutline, label = "Bantuan")

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        authViewModel.logout {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = "Logout", tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Keluar dari Akun", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProfileEmployeeMenuItem(icon: ImageVector, label: String) {
    Surface(
        onClick = { /* Handle Click */ },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = DarkNavy, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, modifier = Modifier.weight(1f), fontSize = 16.sp, color = DarkNavy)
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextGray)
        }
    }
}