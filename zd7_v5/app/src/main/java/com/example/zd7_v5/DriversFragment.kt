package com.example.zd7_v5

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DriversFragment : Fragment() {

    private lateinit var dao: AutoparkDao
    private lateinit var adapter: DriverAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_drivers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = AutoparkDatabase.getDatabase(requireContext()).dao()
        val prefs = requireActivity().getSharedPreferences("autopark_prefs", Context.MODE_PRIVATE)
        val role = prefs.getString("role", "Диспетчер") ?: "Диспетчер"
        val isDispatcher = role == "Диспетчер"
        val showSalary = role != "Пассажир"

        val btnAddDriver = view.findViewById<AppCompatButton>(R.id.btnAddDriver)
        val rvDrivers = view.findViewById<RecyclerView>(R.id.rvDrivers)

        btnAddDriver.visibility = if (isDispatcher) View.VISIBLE else View.GONE

        adapter = DriverAdapter(
            items = emptyList(),
            dao = dao,
            showSalary = showSalary,
            canEdit = isDispatcher,
            onEdit = { showDriverDialog(it) },
            onDelete = { driver ->
                dao.clearRoutesForDriver(driver.driverId)
                dao.deleteDriver(driver)
                loadDrivers()
                Toast.makeText(requireContext(), "Водитель удалён", Toast.LENGTH_SHORT).show()
            }
        )

        rvDrivers.layoutManager = LinearLayoutManager(requireContext())
        rvDrivers.adapter = adapter
        loadDrivers()

        btnAddDriver.setOnClickListener {
            showDriverDialog(null)
        }
    }

    private fun loadDrivers() {
        adapter.update(dao.getAllDrivers())
    }

    private fun showDriverDialog(driver: Driver?) {
        val buses = dao.getAllBuses()
        if (buses.isEmpty()) {
            Toast.makeText(requireContext(), "Сначала добавьте хотя бы один автобус", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_driver, null)
        val etName = dialogView.findViewById<EditText>(R.id.etDriverName)
        val etSalary = dialogView.findViewById<EditText>(R.id.etDriverSalary)
        val spBus = dialogView.findViewById<Spinner>(R.id.spBus)
        val layoutRoutes = dialogView.findViewById<LinearLayout>(R.id.layoutRoutesCheck)

        val busLabels = buses.map { "Ном. №${it.nomenclatureNumber} — ${it.model} (${it.plateNumber})" }
        spBus.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, busLabels)

        val allRoutes = dao.getAllRoutes()
        val currentRouteIds = if (driver != null) {
            dao.getRoutesForDriver(driver.driverId).map { it.routeId }.toSet()
        } else {
            emptySet()
        }

        val checkBoxes = mutableListOf<Pair<Int, CheckBox>>()
        allRoutes.forEach { route ->
            val cb = CheckBox(requireContext()).apply {
                text = "${route.number} — ${route.name}"
                isChecked = currentRouteIds.contains(route.routeId)
            }
            layoutRoutes.addView(cb)
            checkBoxes.add(route.routeId to cb)
        }

        if (driver != null) {
            etName.setText(driver.fullName)
            etSalary.setText(driver.baseSalary.toString())
            val busIdx = buses.indexOfFirst { it.nomenclatureNumber == driver.assignedBusNumber }
            if (busIdx >= 0) spBus.setSelection(busIdx)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (driver == null) "Новый водитель" else "Назначить автобус и маршруты")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = etName.text.toString().trim()
                val salary = etSalary.text.toString().toIntOrNull() ?: 60_000
                val selectedBusNum = buses[spBus.selectedItemPosition].nomenclatureNumber

                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "Введите ФИО водителя", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val savedId = if (driver == null) {
                    dao.insertDriver(Driver(fullName = name, assignedBusNumber = selectedBusNum, baseSalary = salary)).toInt()
                } else {
                    dao.updateDriver(driver.copy(fullName = name, assignedBusNumber = selectedBusNum, baseSalary = salary))
                    driver.driverId
                }

                dao.clearRoutesForDriver(savedId)
                checkBoxes.forEach { (routeId, cb) ->
                    if (cb.isChecked) {
                        dao.insertDriverRoute(DriverRoute(savedId, routeId))
                    }
                }
                loadDrivers()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
