package com.example.tr.uitr.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.tr.uitr.components.AppDrawer
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tr.data.remote.model.Attendance
import com.example.tr.uitr.viewmodel.AttendanceViewModel
import com.example.tr.uitr.viewmodel.AuthViewModel
import com.example.tr.ui.theme.BgLight
import com.example.tr.ui.theme.DarkNavy
import com.example.tr.ui.theme.GreenIcon
import com.example.tr.ui.theme.RedIcon
import com.example.tr.ui.theme.TextGray
import com.example.tr.ui.theme.YellowIcon
import com.example.tr.uitr.components.StatusBadge
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarHadirScreen(
    navController: NavController,
    viewModel: AttendanceViewModel = viewModel(),
    authViewModel: AuthViewModel
) {
    val userRole = authViewModel.user?.role ?: ""
    val attendanceList = viewModel.attendances
    var searchQuery by remember { mutableStateOf("") }

    // Mengambil tanggal hari ini secara dinamis untuk UI pemilih tanggal
    val currentDate = remember {
        SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
    }

    var showFormDialog by remember { mutableStateOf(false) }

    // Hitung Ringkasan Dinamis (Kebal huruf kapital/kecil dari database)
    val totalHadir = attendanceList.count { it.status.equals("Hadir", ignoreCase = true) || it.status.equals("success", ignoreCase = true) }
    val totalAbsen = attendanceList.count { it.status.equals("Absen", ignoreCase = true) }
    val totalIzin = attendanceList.count { it.status.equals("Izin", ignoreCase = true) }

    // Filter List berdasarkan pencarian nama
    val filteredList = attendanceList.filter {
        it.user?.name?.contains(searchQuery, ignoreCase = true) ?: false
    }

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // 🔴 PERBAIKAN: Paksa muat ulang data kehadiran begitu layar diakses dengan token admin yang aktif
    LaunchedEffect(authViewModel.user) {
        if (authViewModel.user != null) {
            // Begitu Token Admin terdeteksi valid, paksa tembak API ulang untuk mengambil data segar
            viewModel.fetchAttendances()
        }
    }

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
                    title = { Text("Presensi", fontWeight = FontWeight.Bold, color = DarkNavy) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = DarkNavy)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BgLight)
                )
            }
        ) { paddingValues ->
            if (viewModel.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DarkNavy)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Daftar Hadir", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Kelola presensi karyawan hari ini.", fontSize = 13.sp, color = TextGray)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Pemilih Tanggal
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.wrapContentWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.ChevronLeft, contentDescription = "Prev", tint = DarkNavy)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(Icons.Outlined.CalendarToday, contentDescription = "Calendar", tint = DarkNavy, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(currentDate, fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            IconButton(onClick = { }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.ChevronRight, contentDescription = "Next", tint = DarkNavy)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Kartu Ringkasan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryBox(Modifier.weight(1f), "HADIR", totalHadir.toString(), Icons.Filled.CheckCircle, GreenIcon)
                        SummaryBox(Modifier.weight(1f), "ABSEN", totalAbsen.toString(), Icons.Filled.Cancel, RedIcon)
                        SummaryBox(Modifier.weight(1f), "IZIN", totalIzin.toString(), Icons.Filled.Info, YellowIcon)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Wadah Putih Utama
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Data\nKehadiran", fontWeight = FontWeight.Bold, color = DarkNavy, fontSize = 16.sp, lineHeight = 20.sp)
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Cari karyawan...", fontSize = 12.sp, color = TextGray) },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search", modifier = Modifier.size(16.dp), tint = TextGray) },
                                    modifier = Modifier.width(180.dp).height(48.dp),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                            HorizontalDivider(color = Color(0xFFF8F9FE), thickness = 2.dp)

                            LazyColumn(modifier = Modifier.weight(1f)) {
                                items(filteredList) { attendance ->
                                    KehadiranItemRow(attendance)
                                    HorizontalDivider(color = Color(0xFFF8F9FE), thickness = 2.dp)
                                }
                            }


                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }


}

@Composable
fun SummaryBox(modifier: Modifier, title: String, count: String, icon: ImageVector, color: Color) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGray)
            Text(text = count, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun KehadiranItemRow(attendance: Attendance) {
    // 🔴 PERBAIKAN: Pembersihan String Jam agar terbebas dari format ISO mentah database
    val jamTampil = remember(attendance.checkInTime) {
        val rawTime = attendance.checkInTime ?: "--:--"
        if (rawTime.contains("T")) rawTime.substringAfter("T").take(5) else rawTime.take(5)
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                //profil inisial nama
                Text(
                    text = attendance.user?.name?.take(1)?.uppercase() ?: "?",
                    color = TextGray,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = attendance.user?.name ?: "Unknown Karyawan", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkNavy)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccessTime, contentDescription = "Waktu", modifier = Modifier.size(12.dp), tint = TextGray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "$jamTampil WIB", fontSize = 12.sp, color = TextGray)
                }
            }
        }
        StatusBadge(status = attendance.status)
    }
}



@Composable
fun StatusChip(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (isSelected) selectedColor.copy(alpha = 0.1f) else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            if (isSelected) selectedColor else Color.LightGray
        ),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (isSelected) selectedColor else TextGray,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 12.sp
            )
        }
    }
}