package com.example.zd7_v5

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class RoutesFragment : Fragment() {

    private lateinit var dao: AutoparkDao
    private lateinit var adapter: RouteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_routes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = AutoparkDatabase.getDatabase(requireContext()).dao()
        val prefs = requireActivity().getSharedPreferences("autopark_prefs", Context.MODE_PRIVATE)
        val isDispatcher = prefs.getString("role", "Диспетчер") == "Диспетчер"

        val btnAddRoute = view.findViewById<AppCompatButton>(R.id.btnAddRoute)
        val rvRoutes = view.findViewById<RecyclerView>(R.id.rvRoutes)

        btnAddRoute.visibility = if (isDispatcher) View.VISIBLE else View.GONE

        adapter = RouteAdapter(
            items = emptyList(),
            dao = dao,
            canEdit = isDispatcher,
            onEdit = { showRouteDialog(it) },
            onDelete = { route ->
                dao.deleteRoute(route)
                loadRoutes()
                Toast.makeText(requireContext(), "Маршрут удалён", Toast.LENGTH_SHORT).show()
            }
        )

        rvRoutes.layoutManager = LinearLayoutManager(requireContext())
        rvRoutes.adapter = adapter
        loadRoutes()

        btnAddRoute.setOnClickListener {
            showRouteDialog(null)
        }
    }

    private fun loadRoutes() {
        adapter.update(dao.getAllRoutes())
    }

    private fun showRouteDialog(route: Route?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_route, null)
        val etNumber = dialogView.findViewById<EditText>(R.id.etNumber)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etMapUrl = dialogView.findViewById<EditText>(R.id.etMapUrl)

        if (route != null) {
            etNumber.setText(route.number)
            etName.setText(route.name)
            etMapUrl.setText(route.mapUrl)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (route == null) "Новый маршрут" else "Изменить маршрут")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val number = etNumber.text.toString().trim()
                val name = etName.text.toString().trim()
                val url = etMapUrl.text.toString().trim().ifEmpty {
                    AutoparkDatabase.buildYandexMapUrl(60.60, 56.83)
                }

                if (number.isEmpty() || name.isEmpty()) {
                    Toast.makeText(requireContext(), "Заполните номер и название", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (route == null) {
                    dao.insertRoute(Route(number = number, name = name, mapUrl = url))
                } else {
                    dao.updateRoute(route.copy(number = number, name = name, mapUrl = url))
                }
                loadRoutes()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
