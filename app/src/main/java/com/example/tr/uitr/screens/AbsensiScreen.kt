package com.example.tr.uitr.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.tr.uitr.navigation.Screen
import com.example.tr.uitr.viewmodel.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbsensiScreen(
    navController: NavController,
    attendanceViewModel: AttendanceViewModel
) {
    val utamaHijau = Color(0xFF0F6E52)
    val merahTombol = Color(0xFFC62828)
    val bgLight = Color(0xFFF8F9FA)

    val listAbsensi = attendanceViewModel.attendances
    val isLoading = attendanceViewModel.isLoading

    val todayDisplay = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
    val todayIsoDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Logika pencarian data absensi hari ini yang aman (take 10 karakter pertama)
    val absensiHariIni = listAbsensi.find {
        if (it.attendanceDate.isNullOrBlank()) false
        else it.attendanceDate.take(10) == todayIsoDate
    }

    val sudahCheckIn = absensiHariIni != null
    val sudahCheckOut = sudahCheckIn &&
            !absensiHariIni?.checkOutTime.isNullOrBlank() &&
            absensiHariIni?.checkOutTime != " " &&
            absensiHariIni?.checkOutTime != "--:--"

    val jamMasuk = if (sudahCheckIn) formatJamIso(absensiHariIni?.checkInTime) else "--:--"
    val jamKeluar = if (sudahCheckOut) formatJamIso(absensiHariIni?.checkOutTime) else "--:--"
    val statusHariIni = absensiHariIni?.status ?: "Belum Presensi"

    LaunchedEffect(Unit) {
        attendanceViewModel.fetchAttendances()
    }

    // 🔴 2. DAFTAR NAV ITEM UNTUK NAVBAR
    val items = listOf(
        BottomNavItem("Home", Screen.DashboardKasir.route, Icons.Outlined.Home, Icons.Filled.Home),
        BottomNavItem("Transaksi", Screen.TransaksiBaru.route, Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
        BottomNavItem("Absensi", Screen.Absensi.route, Icons.Outlined.Schedule, Icons.Filled.Schedule),
        BottomNavItem("Profil", Screen.ProfilEmployee.route, Icons.Outlined.Person, Icons.Filled.Person)
    )

    // 🔴 3. TRACKING ROUTE AKTIF
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = bgLight,
        // 🔴 4. TAMBAHKAN BOTTOM BAR DI SINI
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
        if (isLoading && listAbsensi.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = utamaHijau)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues) // 🔴 Mencegah konten tertabrak bottomBar
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))

                    // 1. TOP HEADER PROFILE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.size(40.dp).background(Color.LightGray, shape = CircleShape)) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                            }
                            Text("KasirKu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = utamaHijau)
                        }
                        IconButton(onClick = { /* Aksi Notifikasi */ }) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.DarkGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. JUDUL HALAMAN
                    Text(text = "Absensi Saya", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. CARD UTAMA ABSENSI HARI INI
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(todayDisplay, color = Color.Gray, fontSize = 14.sp)
                                BadgeStatusAbsen(status = statusHariIni)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Jam Masuk", fontSize = 12.sp, color = Color.Gray)
                                    Text(jamMasuk, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                }

                                Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color(0xFFE0E0E0)))

                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Jam Keluar", fontSize = 12.sp, color = Color.Gray)
                                    Text(jamKeluar, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = if (sudahCheckOut) Color.Black else Color.Gray)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    if (!sudahCheckIn) {
                                        attendanceViewModel.checkIn()
                                    } else if (!sudahCheckOut) {
                                        attendanceViewModel.checkOut()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!sudahCheckIn) utamaHijau else merahTombol
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                enabled = !sudahCheckOut && !isLoading
                            ) {
                                val textTombol = when {
                                    sudahCheckOut -> "Sudah Selesai Shift"
                                    sudahCheckIn -> "Absen Keluar"
                                    else -> "Absen Masuk"
                                }
                                Text(textTombol, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(text = "Riwayat Absensi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                // 5. LIST DAFTAR RIWAYAT ABSENSI
                items(listAbsensi) { riwayat ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                val formattedDate = riwayat.attendanceDate.take(10)
                                Text(text = formattedDate, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                                Text(
                                    text = "Masuk: ${formatJamIso(riwayat.checkInTime)} - Keluar: ${formatJamIso(riwayat.checkOutTime)}",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            BadgeStatusAbsen(status = riwayat.status)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun BadgeStatusAbsen(status: String) {
    val normalized = status.lowercase()
    val isHadir = normalized == "hadir" || normalized == "success" || normalized == "present"
    val bgBadge = if (isHadir) Color(0xFFE8F5E9) else if (normalized == "belum presensi") Color(0xFFF1F5F9) else Color(0xFFFFEBEE)
    val textBadge = if (isHadir) Color(0xFF2E7D32) else if (normalized == "belum presensi") Color.Gray else Color(0xFFC62828)

    Box(
        modifier = Modifier
            .background(color = bgBadge, shape = RoundedCornerShape(50.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(text = status, color = textBadge, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

fun formatJamIso(isoString: String?): String {
    if (isoString.isNullOrBlank() || isoString == " " || isoString == "--:--") return "--:--"
    return try {
        if (isoString.contains("T")) {
            val timePart = isoString.substringAfter("T")
            timePart.take(5)
        } else {
            isoString.take(5)
        }
    } catch (e: Exception) {
        "--:--"
    }
}