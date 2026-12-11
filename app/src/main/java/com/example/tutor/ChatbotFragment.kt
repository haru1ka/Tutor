package com.example.tutor.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.tutor.R
import com.example.tutor.databinding.FragmentChatbotBinding

class ChatbotFragment : Fragment(R.layout.fragment_chatbot) {

    private var _binding: FragmentChatbotBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentChatbotBinding.bind(view)

        // Кнопка назад
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Выбор темы
        binding.btnMentorQuestion.setOnClickListener {
            binding.etMessage.setText("Как выбрать наставника?")
        }

        binding.btnSessionQuestion.setOnClickListener {
            binding.etMessage.setText("Как перенести сессию?")
        }

        binding.btnPaymentQuestion.setOnClickListener {
            binding.etMessage.setText("У меня проблемы с оплатой")
        }

        // Позвать куратора
        binding.btnCallCurator.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Запрос куратору отправлен",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
