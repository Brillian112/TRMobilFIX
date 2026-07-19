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
import com.example.tr.uitr.viewmodel.AuthViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbsensiScreen(
    navController: NavController,
    attendanceViewModel: AttendanceViewModel,
    authViewModel: AuthViewModel
) {
    val utamaHijau = Color(0xFF0F6E52)
    val merahTombol = Color(0xFFC62828)
    val biruTombol = Color(0xFF1976D2) // 🔴 Warna untuk tombol Shift Baru
    val bgLight = Color(0xFFF8F9FA)

    val listAbsensi = attendanceViewModel.attendances
    val isLoading = attendanceViewModel.isLoading
    val currentUser = authViewModel.user // 🔴 Mengambil data user yang sedang login

    val todayDisplay = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
    val todayIsoDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // 🔴 STATE BARU: Untuk memicu "Shift Baru" yang mereset layar
    var forceNewShift by remember { mutableStateOf(false) }

    // Jalankan ulang fetch data absensi setiap kali user berubah
    LaunchedEffect(authViewModel.user) {
        if (authViewModel.user != null) {
            attendanceViewModel.fetchAttendances()
            forceNewShift = false // Reset status shift baru jika beda user
        } else {
            attendanceViewModel.clearData()
        }
    }

    // 🔴 PERBAIKAN LOGIKA: Sekarang mencari absensi khusus milik USER YANG LOGIN, dan menggunakan findLast untuk shift terbaru
    val absensiHariIni = if (forceNewShift) null else listAbsensi.findLast {
        val isToday = !it.attendanceDate.isNullOrBlank() && it.attendanceDate.take(10) == todayIsoDate
        val isMyAttendance = (it.user?.id == currentUser?.id) || (it.userId == currentUser?.id)
        isToday && isMyAttendance
    }

    val sudahCheckIn = absensiHariIni != null
    val sudahCheckOut = sudahCheckIn &&
            !absensiHariIni?.checkOutTime.isNullOrBlank() &&
            absensiHariIni?.checkOutTime != " " &&
            absensiHariIni?.checkOutTime != "--:--"

    val jamMasuk = if (sudahCheckIn) formatJamIso(absensiHariIni?.checkInTime) else "--:--"
    val jamKeluar = if (sudahCheckOut) formatJamIso(absensiHariIni?.checkOutTime) else "--:--"
    val statusHariIni = absensiHariIni?.status ?: "Belum Presensi"

    // DAFTAR NAV ITEM UNTUK NAVBAR
    val items = listOf(
        BottomNavItem("Home", Screen.DashboardKasir.route, Icons.Outlined.Home, Icons.Filled.Home),
        BottomNavItem("Transaksi", Screen.TransaksiBaru.route, Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
        BottomNavItem("Absensi", Screen.Absensi.route, Icons.Outlined.Schedule, Icons.Filled.Schedule),
        BottomNavItem("Profil", Screen.ProfilEmployee.route, Icons.Outlined.Person, Icons.Filled.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = bgLight,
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
                    .padding(paddingValues)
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
                            // 🔴 Menampilkan nama user yang sedang login di pojok atas
                            Text(currentUser?.name ?: "KasirKu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = utamaHijau)
                        }
                        IconButton(onClick = { /* Aksi Notifikasi */ }) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.DarkGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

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

                            // 🔴 PERBAIKAN TOMBOL LOGIKA: Tombol Shift Baru Ditambahkan
                            Button(
                                onClick = {
                                    if (sudahCheckOut) {
                                        // Aksi jika tombol "Mulai Shift Baru" ditekan
                                        forceNewShift = true
                                    } else if (!sudahCheckIn) {
                                        // Aksi Absen Masuk
                                        attendanceViewModel.checkIn()
                                        forceNewShift = false
                                    } else {
                                        // Aksi Absen Keluar
                                        attendanceViewModel.checkOut()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (sudahCheckOut) biruTombol else if (!sudahCheckIn) utamaHijau else merahTombol
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                enabled = !isLoading
                            ) {
                                val textTombol = when {
                                    sudahCheckOut -> "Mulai Shift Baru"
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
                                //nama
                                Text(text = riwayat.user?.name ?: "Unknown", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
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
            // 1. Siapkan parser untuk membaca jam server (UTC)
            val parser = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
            parser.timeZone = java.util.TimeZone.getTimeZone("UTC")

            // Bersihkan milidetik di belakang koma/titik agar tidak error saat di-parse
            val cleanIso = isoString.substringBefore(".")
            val date = parser.parse(cleanIso)

            // 2. Siapkan formatter untuk mengubahnya ke zona waktu lokal (HP)
            val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            formatter.timeZone = java.util.TimeZone.getDefault()

            if (date != null) formatter.format(date) else "--:--"
        } else {
            // Jika formatnya sudah jam biasa (HH:mm:ss)
            isoString.take(5)
        }
    } catch (e: Exception) {
        // Fallback (cadangan) jika parsing gagal
        if (isoString.contains("T")) {
            isoString.substringAfter("T").take(5)
        } else {
            isoString.take(5)
        }
    }
}