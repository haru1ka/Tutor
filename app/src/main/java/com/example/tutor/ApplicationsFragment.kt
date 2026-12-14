package com.example.tutor

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class ApplicationsFragment : Fragment(R.layout.fragment_applications) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val incoming = view.findViewById<View>(R.id.incomingContainer)
        val empty = view.findViewById<View>(R.id.emptyContainer)

        val tabs = listOf(
            R.id.tabIncoming,
            R.id.tabSent,
            R.id.tabHistory
        )

        tabs.forEachIndexed { index, id ->
            view.findViewById<TextView>(id).setOnClickListener {

                tabs.forEach { tabId ->
                    val tab = view.findViewById<TextView>(tabId)
                    tab.setBackgroundResource(R.drawable.bg_gray_card)
                    tab.setTextColor(0xFF78A3C7.toInt())
                }

                it.setBackgroundResource(R.drawable.bg_blue_button)
                (it as TextView).setTextColor(0xFFFFFFFF.toInt())

                // Демонстрационное переключение вкладок
                incoming.visibility =
                    if (index == 0) View.VISIBLE else View.GONE

                empty.visibility =
                    if (index == 0) View.GONE else View.VISIBLE
            }
        }

        view.findViewById<View>(R.id.btnAccept).setOnClickListener {
            view.findViewById<TextView>(R.id.statusEkaterina).text = "Принята"
            Toast.makeText(requireContext(), "Заявка принята", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<View>(R.id.btnReject).setOnClickListener {
            view.findViewById<TextView>(R.id.statusEkaterina).text = "Отклонена"
            Toast.makeText(requireContext(), "Заявка отклонена", Toast.LENGTH_SHORT).show()
        }
    }
}
