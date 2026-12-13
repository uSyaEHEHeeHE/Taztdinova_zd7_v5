package com.example.zd7_v5

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class BusesFragment : Fragment() {

    private lateinit var dao: AutoparkDao
    private lateinit var adapter: BusAdapter
    private val conditions = listOf("Исправен", "На ТО", "Требует ремонта", "Списан")
    private var selectedFilter = "Все (группировка по состоянию)"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_buses, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = AutoparkDatabase.getDatabase(requireContext()).dao()
        val prefs = requireActivity().getSharedPreferences("autopark_prefs", Context.MODE_PRIVATE)
        val isDispatcher = prefs.getString("role", "Диспетчер") == "Диспетчер"

        val spFilter = view.findViewById<Spinner>(R.id.spFilterCondition)
        val btnAddBus = view.findViewById<AppCompatButton>(R.id.btnAddBus)
        val rvBuses = view.findViewById<RecyclerView>(R.id.rvBuses)

        btnAddBus.visibility = if (isDispatcher) View.VISIBLE else View.GONE

        val filterOptions = listOf("Все (группировка по состоянию)") + conditions
        spFilter.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, filterOptions)
        spFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedFilter = filterOptions[pos]
                loadBuses()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        adapter = BusAdapter(
            items = emptyList(),
            dao = dao,
            canEdit = isDispatcher,
            onEdit = { showBusDialog(it) },
            onDelete = { bus ->
                dao.deleteBus(bus)
                loadBuses()
                Toast.makeText(requireContext(), "Автобус удалён", Toast.LENGTH_SHORT).show()
            }
        )

        rvBuses.layoutManager = LinearLayoutManager(requireContext())
        rvBuses.adapter = adapter
        loadBuses()

        btnAddBus.setOnClickListener {
            showBusDialog(null)
        }
    }

    private fun loadBuses() {
        val list = if (selectedFilter.startsWith("Все")) {
            dao.getAllBuses()
        } else {
            dao.getBusesByCondition(selectedFilter)
        }
        adapter.update(list)
    }

    private fun showBusDialog(bus: Bus?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_bus, null)
        val etModel = dialogView.findViewById<EditText>(R.id.etModel)
        val etPlate = dialogView.findViewById<EditText>(R.id.etPlate)
        val etYear = dialogView.findViewById<EditText>(R.id.etYear)
        val etMileage = dialogView.findViewById<EditText>(R.id.etMileage)
        val spCondition = dialogView.findViewById<Spinner>(R.id.spCondition)

        spCondition.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, conditions)

        if (bus != null) {
            etModel.setText(bus.model)
            etPlate.setText(bus.plateNumber)
            etYear.setText(bus.year.toString())
            etMileage.setText(bus.mileageKm.toString())
            val idx = conditions.indexOf(bus.condition)
            if (idx >= 0) spCondition.setSelection(idx)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (bus == null) "Новый автобус" else "Изменить автобус №${bus.nomenclatureNumber}")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val model = etModel.text.toString().trim()
                val plate = etPlate.text.toString().trim()
                val year = etYear.text.toString().toIntOrNull() ?: 2022
                val mileage = etMileage.text.toString().toIntOrNull() ?: 50_000
                val condition = spCondition.selectedItem.toString()

                if (model.isEmpty() || plate.isEmpty()) {
                    Toast.makeText(requireContext(), "Заполните модель и гос. номер", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (bus == null) {
                    dao.insertBus(Bus(model = model, plateNumber = plate, year = year, mileageKm = mileage, condition = condition))
                } else {
                    dao.updateBus(bus.copy(model = model, plateNumber = plate, year = year, mileageKm = mileage, condition = condition))
                }
                loadBuses()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
