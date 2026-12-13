package com.example.zd7_v5

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface AutoparkDao {

    // Автобусы
    @Query("SELECT * FROM buses ORDER BY condition ASC, nomenclatureNumber ASC")
    fun getAllBuses(): List<Bus>

    @Query("SELECT * FROM buses WHERE condition = :condition ORDER BY nomenclatureNumber ASC")
    fun getBusesByCondition(condition: String): List<Bus>

    @Query("SELECT * FROM buses WHERE nomenclatureNumber = :num LIMIT 1")
    fun getBusByNumber(num: Int): Bus?

    @Insert
    fun insertBus(bus: Bus): Long

    @Update
    fun updateBus(bus: Bus)

    @Delete
    fun deleteBus(bus: Bus)

    // Маршруты
    @Query("SELECT * FROM routes ORDER BY routeId ASC")
    fun getAllRoutes(): List<Route>

    @Query("SELECT * FROM routes WHERE number LIKE '%' || :q || '%' OR name LIKE '%' || :q || '%'")
    fun searchRoutes(q: String): List<Route>

    @Insert
    fun insertRoute(route: Route): Long

    @Update
    fun updateRoute(route: Route)

    @Delete
    fun deleteRoute(route: Route)

    // Водители и связи
    @Query("SELECT * FROM drivers ORDER BY driverId ASC")
    fun getAllDrivers(): List<Driver>

    @Query("SELECT * FROM drivers WHERE assignedBusNumber = :busNum")
    fun getDriversByBus(busNum: Int): List<Driver>

    @Insert
    fun insertDriver(driver: Driver): Long

    @Update
    fun updateDriver(driver: Driver)

    @Delete
    fun deleteDriver(driver: Driver)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertDriverRoute(link: DriverRoute)

    @Query("DELETE FROM driver_routes WHERE driverId = :driverId")
    fun clearRoutesForDriver(driverId: Int)

    @Query(
        "SELECT d.* FROM drivers d " +
            "INNER JOIN driver_routes dr ON d.driverId = dr.driverId " +
            "WHERE dr.routeId = :routeId"
    )
    fun getDriversForRoute(routeId: Int): List<Driver>

    @Query(
        "SELECT r.* FROM routes r " +
            "INNER JOIN driver_routes dr ON r.routeId = dr.routeId " +
            "WHERE dr.driverId = :driverId"
    )
    fun getRoutesForDriver(driverId: Int): List<Route>

    // Пользователи
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUser(user: User)
}
