package com.example.zd7_v5

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Bus::class, Route::class, Driver::class, DriverRoute::class, User::class],
    version = 3,
    exportSchema = false
)
abstract class AutoparkDatabase : RoomDatabase() {

    abstract fun dao(): AutoparkDao

    companion object {
        const val YANDEX_STATIC_API_KEY = "cc7f774b-910e-458c-bc91-fb0f7660333e"

        fun buildYandexMapUrl(lon: Double, lat: Double): String {
            return "https://static-maps.yandex.ru/v1?ll=$lon,$lat&z=12&size=600,300&apikey=$YANDEX_STATIC_API_KEY"
        }

        @Volatile
        private var INSTANCE: AutoparkDatabase? = null

        fun getDatabase(context: Context): AutoparkDatabase {
            val db = INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AutoparkDatabase::class.java,
                    "autopark_db"
                )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
            fillInitialData(db.dao())
            return db
        }

        private fun fillInitialData(dao: AutoparkDao) {
            if (dao.getAllBuses().isNotEmpty()) return

            val b1 = dao.insertBus(Bus(model = "ЛиАЗ-5292", plateNumber = "А 142 ЕК 96", year = 2022, mileageKm = 80_000, condition = "Исправен")).toInt()
            val b2 = dao.insertBus(Bus(model = "НЕФАЗ-5299", plateNumber = "В 508 МТ 96", year = 2020, mileageKm = 160_000, condition = "Исправен")).toInt()
            val b3 = dao.insertBus(Bus(model = "ПАЗ Вектор", plateNumber = "Е 319 КХ 96", year = 2019, mileageKm = 240_000, condition = "На ТО")).toInt()
            val b4 = dao.insertBus(Bus(model = "МАЗ-203", plateNumber = "К 774 ОР 96", year = 2017, mileageKm = 320_000, condition = "Требует ремонта")).toInt()

            val r1 = dao.insertRoute(Route(number = "№ 14", name = "Ж/д вокзал — Академический", mapUrl = buildYandexMapUrl(60.56, 56.82))).toInt()
            val r2 = dao.insertRoute(Route(number = "№ 28", name = "Площадь 1905 года — Уралмаш", mapUrl = buildYandexMapUrl(60.60, 56.86))).toInt()
            val r3 = dao.insertRoute(Route(number = "№ 50", name = "УрФУ — Южный автовокзал", mapUrl = buildYandexMapUrl(60.63, 56.82))).toInt()
            val r4 = dao.insertRoute(Route(number = "№ 61", name = "Пехотинцев — Ботаническая", mapUrl = buildYandexMapUrl(60.58, 56.83))).toInt()

            val d1 = dao.insertDriver(Driver(fullName = "Соколов А.В.", assignedBusNumber = b1, baseSalary = 65_000)).toInt()
            val d2 = dao.insertDriver(Driver(fullName = "Морозов Д.С.", assignedBusNumber = b1, baseSalary = 60_000)).toInt()
            val d3 = dao.insertDriver(Driver(fullName = "Кузнецов И.Н.", assignedBusNumber = b2, baseSalary = 68_000)).toInt()
            val d4 = dao.insertDriver(Driver(fullName = "Волков П.А.", assignedBusNumber = b3, baseSalary = 62_000)).toInt()
            val d5 = dao.insertDriver(Driver(fullName = "Новиков С.В.", assignedBusNumber = b4, baseSalary = 64_000)).toInt()

            listOf(
                d1 to r1, d1 to r2, d1 to r3,
                d2 to r1, d2 to r4,
                d3 to r2, d3 to r3,
                d4 to r3, d4 to r4,
                d5 to r4
            ).forEach { (dId, rId) ->
                dao.insertDriverRoute(DriverRoute(dId, rId))
            }
        }
    }
}
