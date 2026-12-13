package com.example.zd7_v5

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.min

@Entity(tableName = "buses")
data class Bus(
    @PrimaryKey(autoGenerate = true)
    val nomenclatureNumber: Int = 0,
    val model: String,
    val plateNumber: String,
    val year: Int,
    val mileageKm: Int,
    val condition: String
) {
    // Начисление процента амортизации по году выпуска и пробегу
    fun getDepreciationPercent(): Int {
        if (condition == "Списан") return 100
        val age = (2026 - year).coerceAtLeast(0)
        val percent = age * 8 + (mileageKm / 20_000)
        return min(100, percent)
    }
}

@Entity(tableName = "routes")
data class Route(
    @PrimaryKey(autoGenerate = true)
    val routeId: Int = 0,
    val number: String,
    val name: String,
    val mapUrl: String
)

@Entity(tableName = "drivers")
data class Driver(
    @PrimaryKey(autoGenerate = true)
    val driverId: Int = 0,
    val fullName: String,
    val assignedBusNumber: Int,
    val baseSalary: Int
) {
    fun getBonus(routesCount: Int): Int {
        val extra = (routesCount - 1).coerceAtLeast(0)
        return (baseSalary * 0.10 * extra).toInt()
    }
}

@Entity(tableName = "driver_routes", primaryKeys = ["driverId", "routeId"])
data class DriverRoute(
    val driverId: Int,
    val routeId: Int
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val email: String,
    val login: String,
    val password: String,
    val role: String
)
