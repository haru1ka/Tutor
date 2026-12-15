package com.example.tutor

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment

class StudentHomeFragment : Fragment(R.layout.fragment_student_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnWriteMentor)
            .setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Переход к чату с наставником",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
