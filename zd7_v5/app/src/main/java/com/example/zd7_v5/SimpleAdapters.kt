package com.example.zd7_v5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class RouteAdapter(
    private var items: List<Route>,
    private val dao: AutoparkDao,
    private val canEdit: Boolean,
    private val onEdit: (Route) -> Unit,
    private val onDelete: (Route) -> Unit
) : RecyclerView.Adapter<RouteAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val ivMap: ImageView = v.findViewById(R.id.ivRouteMap)
        val tvTitle: TextView = v.findViewById(R.id.tvRouteTitle)
        val tvDrivers: TextView = v.findViewById(R.id.tvRouteDrivers)
        val layoutActions: View = v.findViewById(R.id.layoutActions)
        val btnEdit: AppCompatButton = v.findViewById(R.id.btnEdit)
        val btnDelete: AppCompatButton = v.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_route, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val route = items[position]
        holder.tvTitle.text = "${route.number} — ${route.name}"

        val drivers = dao.getDriversForRoute(route.routeId)
        holder.tvDrivers.text = if (drivers.isEmpty()) {
            "Водители на маршруте: не назначены"
        } else {
            "Водители на маршруте: " + drivers.joinToString(", ") { "${it.fullName} (Авт. №${it.assignedBusNumber})" }
        }

        if (route.mapUrl.isNotBlank()) {
            Picasso.get()
                .load(route.mapUrl)
                .placeholder(R.drawable.placeholder_route)
                .error(R.drawable.placeholder_route)
                .into(holder.ivMap)
        } else {
            holder.ivMap.setImageResource(R.drawable.placeholder_route)
        }

        holder.layoutActions.visibility = if (canEdit) View.VISIBLE else View.GONE
        holder.btnEdit.setOnClickListener { onEdit(route) }
        holder.btnDelete.setOnClickListener { onDelete(route) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<Route>) {
        items = newItems
        notifyDataSetChanged()
    }
}

class BusAdapter(
    private var items: List<Bus>,
    private val dao: AutoparkDao,
    private val canEdit: Boolean,
    private val onEdit: (Bus) -> Unit,
    private val onDelete: (Bus) -> Unit
) : RecyclerView.Adapter<BusAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvTitle: TextView = v.findViewById(R.id.tvBusTitle)
        val tvInfo: TextView = v.findViewById(R.id.tvBusInfo)
        val tvDepreciation: TextView = v.findViewById(R.id.tvBusDepreciation)
        val tvDrivers: TextView = v.findViewById(R.id.tvBusDrivers)
        val layoutActions: View = v.findViewById(R.id.layoutActions)
        val btnEdit: AppCompatButton = v.findViewById(R.id.btnEdit)
        val btnDelete: AppCompatButton = v.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_bus, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val bus = items[position]
        holder.tvTitle.text = "Ном. №${bus.nomenclatureNumber} — ${bus.model} (${bus.plateNumber})"
        holder.tvInfo.text = "Состояние: ${bus.condition} • ${bus.year} г. • ${bus.mileageKm} км"
        holder.tvDepreciation.text = "Амортизация: ${bus.getDepreciationPercent()}%"

        val drivers = dao.getDriversByBus(bus.nomenclatureNumber)
        holder.tvDrivers.text = if (drivers.isEmpty()) {
            "Закреплённые водители: нет"
        } else {
            "Закреплённые водители: " + drivers.joinToString(", ") { it.fullName }
        }

        holder.layoutActions.visibility = if (canEdit) View.VISIBLE else View.GONE
        holder.btnEdit.setOnClickListener { onEdit(bus) }
        holder.btnDelete.setOnClickListener { onDelete(bus) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<Bus>) {
        items = newItems
        notifyDataSetChanged()
    }
}

class DriverAdapter(
    private var items: List<Driver>,
    private val dao: AutoparkDao,
    private val showSalary: Boolean,
    private val canEdit: Boolean,
    private val onEdit: (Driver) -> Unit,
    private val onDelete: (Driver) -> Unit
) : RecyclerView.Adapter<DriverAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvDriverName)
        val tvBus: TextView = v.findViewById(R.id.tvDriverBus)
        val tvRoutes: TextView = v.findViewById(R.id.tvDriverRoutes)
        val tvSalary: TextView = v.findViewById(R.id.tvDriverSalary)
        val layoutActions: View = v.findViewById(R.id.layoutActions)
        val btnEdit: AppCompatButton = v.findViewById(R.id.btnEdit)
        val btnDelete: AppCompatButton = v.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_driver, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val driver = items[position]
        val bus = dao.getBusByNumber(driver.assignedBusNumber)
        val routes = dao.getRoutesForDriver(driver.driverId)

        holder.tvName.text = driver.fullName
        holder.tvBus.text = if (bus != null) {
            "Закреплённый автобус: Ном. №${bus.nomenclatureNumber} (${bus.model})"
        } else {
            "Закреплённый автобус: №${driver.assignedBusNumber}"
        }
        holder.tvRoutes.text = if (routes.isEmpty()) {
            "Знаемые маршруты: не выбраны"
        } else {
            "Знаемые маршруты: " + routes.joinToString(", ") { it.number }
        }

        if (showSalary) {
            holder.tvSalary.visibility = View.VISIBLE
            val bonus = driver.getBonus(routes.size)
            val total = driver.baseSalary + bonus
            holder.tvSalary.text = "Оклад: ${driver.baseSalary} ₽ • Премия: +$bonus ₽ • Итого: $total ₽"
        } else {
            holder.tvSalary.visibility = View.GONE
        }

        holder.layoutActions.visibility = if (canEdit) View.VISIBLE else View.GONE
        holder.btnEdit.setOnClickListener { onEdit(driver) }
        holder.btnDelete.setOnClickListener { onDelete(driver) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<Driver>) {
        items = newItems
        notifyDataSetChanged()
    }
}
