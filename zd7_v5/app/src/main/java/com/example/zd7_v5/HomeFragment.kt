package com.example.zd7_v5

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.helper.widget.Carousel
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class HomeFragment : Fragment() {

    private lateinit var dao: AutoparkDao
    private lateinit var adapter: RouteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = AutoparkDatabase.getDatabase(requireContext()).dao()
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val carousel = view.findViewById<Carousel>(R.id.carousel)
        val rvHomeRoutes = view.findViewById<RecyclerView>(R.id.rvHomeRoutes)

        val allRoutes = dao.getAllRoutes()
        setupCarousel(carousel, allRoutes)

        adapter = RouteAdapter(
            items = emptyList(),
            dao = dao,
            canEdit = false,
            onEdit = {},
            onDelete = {}
        )
        rvHomeRoutes.layoutManager = LinearLayoutManager(requireContext())
        rvHomeRoutes.adapter = adapter
        adapter.update(allRoutes)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                val all = dao.getAllRoutes()
                val result = if (query.isEmpty()) {
                    all
                } else {
                    all.filter {
                        it.number.contains(query, ignoreCase = true) ||
                            it.name.contains(query, ignoreCase = true)
                    }
                }
                adapter.update(result)
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun setupCarousel(carousel: Carousel, routes: List<Route>) {
        if (routes.isEmpty()) return

        carousel.setAdapter(object : Carousel.Adapter {
            override fun count(): Int = routes.size

            override fun populate(view: View, index: Int) {
                val route = routes[index]
                val ivMap = view.findViewById<ImageView>(R.id.ivCarouselMap)
                val tvNumber = view.findViewById<TextView>(R.id.tvCarouselNumber)
                val tvName = view.findViewById<TextView>(R.id.tvCarouselName)

                tvNumber.text = route.number
                tvName.text = route.name

                if (route.mapUrl.isNotBlank()) {
                    Picasso.get()
                        .load(route.mapUrl)
                        .placeholder(R.drawable.placeholder_route)
                        .error(R.drawable.placeholder_route)
                        .into(ivMap)
                } else {
                    ivMap.setImageResource(R.drawable.placeholder_route)
                }
            }

            override fun onNewItem(index: Int) = Unit
        })
        carousel.post {
            if (carousel.isAttachedToWindow) {
                carousel.refresh()
            }
        }
    }
}
