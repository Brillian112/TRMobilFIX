package com.example.tr.uitr.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.tr.data.remote.model.Transaction // 🔴 Disesuaikan dengan package model kamu
import com.example.tr.uitr.navigation.Screen
import com.example.tr.uitr.viewmodel.AuthViewModel
import com.example.tr.uitr.viewmodel.TransactionViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

private val UtamaHijau = Color(0xFF0F6E52)
private val BgLight = Color(0xFFFDFBFF)
private val TextGray = Color(0xFF666666)
private val SoftPurpleBg = Color(0xFFF3EDF7)
private val PurpleText = Color(0xFF65558F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatTransaksiScreenEmployee(
    navController: NavController,
    authViewModel: AuthViewModel,
    transactionViewModel: TransactionViewModel // 🔴 Menggunakan TransactionViewModel kamu
) {
    val namaKasir = authViewModel.user?.name ?: "Kasir"
    val listTransaksi = transactionViewModel.transactions
    val isLoading = transactionViewModel.isLoading

    // State Filter
    var selectedFilter by remember { mutableStateOf("Hari Ini") }
    val filters = listOf("Hari Ini", "Minggu Ini", "Bulan Ini")

    // Otomatis fetch ulang data ketika halaman dibuka
    LaunchedEffect(Unit) {
        transactionViewModel.fetchTransactions()
    }

    // --- LOGIKA FILTERING DATA TRANSAKSI ---
    val filteredList = remember(listTransaksi, selectedFilter) {
        val today = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        listTransaksi.filter { tx ->
            // Filter status transaksi completed / berhasil
            val isSuccess = tx.status.equals("completed", ignoreCase = true) ||
                    tx.status.equals("berhasil", ignoreCase = true)

            // Mengambil field tanggal yang tersedia (antisipasi perbedaan nama properti di objek Transaction)
            val rawDate = tx.transactionsDate ?: tx.createdAt ?: ""

            if (!isSuccess || rawDate.isBlank()) return@filter false

            try {
                val txDateStr = rawDate.take(10)
                val txDate = sdf.parse(txDateStr) ?: return@filter false
                val calTx = Calendar.getInstance().apply { time = txDate }

                when (selectedFilter) {
                    "Hari Ini" -> {
                        calTx.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                                calTx.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                    }
                    "Minggu Ini" -> {
                        calTx.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                                calTx.get(Calendar.WEEK_OF_YEAR) == today.get(Calendar.WEEK_OF_YEAR)
                    }
                    "Bulan Ini" -> {
                        calTx.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                                calTx.get(Calendar.MONTH) == today.get(Calendar.MONTH)
                    }
                    else -> true
                }
            } catch (e: Exception) {
                false
            }
        }
    }

    val totalTransaksi = filteredList.size
    val totalPendapatan = filteredList.sumOf { it.totalAmount }

    // Setup Navigasi Bawah
    val navItems = listOf(
        BottomNavItem("Beranda", Screen.DashboardKasir.route, Icons.Outlined.Home, Icons.Filled.Home),
        BottomNavItem("Transaksi", Screen.TransaksiBaru.route, Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong),
        BottomNavItem("Absensi", Screen.Absensi.route, Icons.Outlined.Schedule, Icons.Filled.Schedule),
        BottomNavItem("Profil", Screen.ProfilEmployee.route, Icons.Outlined.Person, Icons.Filled.Person)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = BgLight,
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                navItems.forEach { item ->
                    val isSelected = currentRoute == item.route || item.title == "Transaksi"
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        label = { Text(item.title, fontSize = 12.sp) },
                        icon = { Icon(if (isSelected) item.selectedIcon else item.icon, contentDescription = item.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = UtamaHijau,
                            selectedTextColor = UtamaHijau,
                            indicatorColor = UtamaHijau.copy(alpha = 0.2f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        if (isLoading && listTransaksi.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = UtamaHijau)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                // HEADER KASIRKU
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.size(36.dp).background(Color.LightGray, shape = CircleShape)) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                            }
                            Text("KasirKu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = UtamaHijau)
                        }
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = UtamaHijau)
                        }
                    }
                }

                // TITLE SECTION
                item {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text("Riwayat Saya", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Daftar transaksi yang diproses oleh $namaKasir.", fontSize = 14.sp, color = TextGray)
                    }
                }

                // FILTER ROW BUTTONS
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                    ) {
                        filters.forEach { filter ->
                            val isActive = selectedFilter == filter
                            Button(
                                onClick = { selectedFilter = filter },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isActive) Color(0xFFA7F3D0) else Color.White
                                ),
                                border = if (isActive) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = filter,
                                    color = if (isActive) UtamaHijau else Color.Black,
                                    fontWeight = if (isActive) FontWeight.Bold else Modifier.run { FontWeight.Medium },
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // TOTAL TRANSAKSI CARD
                item {
                    Card(
                        modifier = Modifier.width(180.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Transaksi", fontSize = 11.sp, color = TextGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(totalTransaksi.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }

                // TOTAL PENDAPATAN CARD
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Pendapatan ($selectedFilter)", fontSize = 11.sp, color = TextGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            val formatRupiah = NumberFormat.getNumberInstance(Locale("id", "ID")).format(totalPendapatan)
                            Text("Rp $formatRupiah", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = UtamaHijau)
                        }
                    }
                }

                // LISTING TRANSAKSI
                items(filteredList) { tx ->
                    ItemTransactionCard(transaction = tx)
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun ItemTransactionCard(transaction: Transaction) {
    // Ekstraksi Jam WIB dari data string tanggal/waktu transaksi
    val rawDate = transaction.transactionsDate ?: transaction.createdAt ?: ""
    val jamDisplay = try {
        if (rawDate.isNotBlank() && rawDate.contains("T")) {
            // 1. Siapkan parser membaca jam server (UTC)
            val parser = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
            parser.timeZone = java.util.TimeZone.getTimeZone("UTC")

            // Buang milidetik di belakang titik agar tidak gagal saat di-parse
            val cleanIso = rawDate.substringBefore(".")
            val date = parser.parse(cleanIso)

            // 2. Format ulang ke zona waktu lokal HP kasir (WIB)
            val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            formatter.timeZone = java.util.TimeZone.getDefault()

            if (date != null) formatter.format(date) else "00:00"
        } else if (rawDate.isNotBlank()) {
            // Jika dari sananya memang tidak pakai format 'T', potong seperti biasa
            rawDate.take(5)
        } else {
            "00:00"
        }
    } catch (e: Exception) {
        // Cadangan aman jika server mengembalikan format yang berantakan
        if (rawDate.contains("T")) rawDate.substringAfter("T").take(5) else "00:00"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(46.dp).background(SoftPurpleBg, shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(22.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(text = "#INV-${transaction.id}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "$jamDisplay WIB • Pelanggan Umum", fontSize = 12.sp, color = TextGray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val formatHarga = NumberFormat.getNumberInstance(Locale("id", "ID")).format(transaction.totalAmount)
                    Text(text = "Rp $formatHarga", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)

                    Surface(
                        color = SoftPurpleBg,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Selesai",
                            color = PurpleText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}