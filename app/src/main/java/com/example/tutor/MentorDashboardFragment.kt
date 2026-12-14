package com.example.tutor

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment

class MentorDashboardFragment :
    Fragment(R.layout.fragment_mentor_dashboard) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnNewApplications)
            .setOnClickListener {
                showMessage("Новые заявки")
            }

        view.findViewById<View>(R.id.btnSessionToday)
            .setOnClickListener {
                showMessage("Подключение к сегодняшней сессии")
            }

        view.findViewById<View>(R.id.btnSessionTomorrow)
            .setOnClickListener {
                showMessage("Подключение к завтрашней сессии")
            }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
