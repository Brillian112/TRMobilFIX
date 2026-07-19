package com.example.tr.uitr.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tr.data.remote.api.RetrofitClient
import com.example.tr.data.remote.model.RegisterRequest
import com.example.tr.data.remote.model.User
import kotlinx.coroutines.launch

class KaryawanViewModel : ViewModel() {
    var employees = mutableStateListOf<User>()
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        fetchEmployees()
    }

    fun fetchEmployees() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.instance.getManagerEmployees()
                if (response.success) {
                    employees.clear()
                    employees.addAll(response.data)
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun createEmployee(name: String, password: String, role: String) {
        viewModelScope.launch {
            try {
                // 🔴 PERBAIKAN 1: Pastikan role dikirim dengan huruf kecil semua ke backend
                val roleSafe = role.lowercase()

                RetrofitClient.instance.createUser(RegisterRequest(name, password, roleSafe))
                fetchEmployees()

            } catch (e: retrofit2.HttpException) {
                // 🔴 PERBAIKAN 2: Tangkap respons error spesifik dari backend (Misal: HTTP 400 Bad Request)
                val errorBody = e.response()?.errorBody()?.string()
                errorMessage = errorBody
                android.util.Log.e("KARYAWAN_API", "Gagal Tambah Karyawan: $errorBody")
            } catch (e: Exception) {
                errorMessage = e.message
                android.util.Log.e("KARYAWAN_API", "Error Sistem: ${e.message}")
            }
        }
    }

    fun updateEmployee(id: Long, name: String, password: String, role: String) {
        viewModelScope.launch {
            try {
                val roleSafe = role.lowercase()
                RetrofitClient.instance.updateUser(id, RegisterRequest(name, password, roleSafe))
                fetchEmployees()
            } catch (e: retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                errorMessage = errorBody
                android.util.Log.e("KARYAWAN_API", "Gagal Update Karyawan: $errorBody")
            } catch (e: Exception) {
                errorMessage = e.message
                android.util.Log.e("KARYAWAN_API", "Error Sistem: ${e.message}")
            }
        }
    }

    fun deleteEmployee(id: Long) {
        viewModelScope.launch {
            try {
                // 1. Simpan hasil kembalian dari Retrofit ke dalam variabel
                val response = RetrofitClient.instance.deleteUser(id)

                // 2. Cek apakah status HTTP-nya sukses (200-299)
                if (response.isSuccessful) {
                    fetchEmployees() // Jika sukses terhapus di backend, refresh list di layar
                } else {
                    // 3. Jika ditolak server, baca pesan error aslinya di sini
                    val errorBody = response.errorBody()?.string()
                    errorMessage = errorBody
                    android.util.Log.e("KARYAWAN_API", "Gagal Hapus Karyawan: $errorBody")
                }
            } catch (e: Exception) {
                errorMessage = e.message
                android.util.Log.e("KARYAWAN_API", "Error Sistem: ${e.message}")
            }
        }
    }
}
