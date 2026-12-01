package com.example.tutor.auth

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.tutor.R

class MentorComparisonFragment :
    Fragment(R.layout.fragment_mentor_comparison) {

    private data class Mentor(
        val id: Int,
        val name: String,
        val compatibility: String,
        val experience: String,
        val availability: String,
        val format: String,
        val conditions: String
    )

    private val mentors = listOf(
        Mentor(
            1, "Алексей С.", "95%", "7 лет",
            "1–2 часа", "Видео, чат", "Бесплатно"
        ),
        Mentor(
            2, "Мария И.", "88%", "5 лет",
            "1–2 часа", "Чат", "Валюта"
        ),
        Mentor(
            3, "Иван П.", "82%", "4 года",
            "2–4 часа", "Видео", "Бесплатно"
        )
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val table = view.findViewById<LinearLayout>(
            R.id.comparisonTable
        )

        val ids = arguments?.getIntegerArrayList("selectedMentors")
            ?: arrayListOf()

        val selected = mentors.filter { it.id in ids }

        // Удаляем статические строки из XML
        table.removeAllViews()

        if (selected.size < 2) {
            val message = TextView(requireContext()).apply {
                text = "Для сравнения необходимо выбрать двух или трёх наставников."
                textSize = 16f
                setTextColor(Color.parseColor("#164B7D"))
                gravity = Gravity.CENTER
                setPadding(24, 32, 24, 32)
            }

            table.addView(message)
        } else {
            val rows = listOf(
                listOf("Критерий") + selected.map { it.name },
                listOf("Совместимость") + selected.map { it.compatibility },
                listOf("Опыт") + selected.map { it.experience },
                listOf("Время") + selected.map { it.availability },
                listOf("Формат") + selected.map { it.format },
                listOf("Условия") + selected.map { it.conditions }
            )

            rows.forEachIndexed { index, row ->
                val rowLayout = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                row.forEachIndexed { cellIndex, value ->
                    val cell = TextView(requireContext()).apply {
                        text = value
                        textSize = 12f
                        gravity = Gravity.CENTER
                        setTextColor(Color.parseColor("#164B7D"))
                        setPadding(8, 20, 8, 20)

                        background = if (index == 0) {
                            requireContext().getDrawable(
                                R.drawable.bg_comparison_header
                            )
                        } else {
                            requireContext().getDrawable(
                                R.drawable.bg_comparison_cell
                            )
                        }

                        if (index == 0) {
                            typeface = Typeface.DEFAULT_BOLD
                        }

                        if (cellIndex == 0) {
                            gravity = Gravity.CENTER_VERTICAL
                        }
                    }

                    val width = if (cellIndex == 0) {
                        112
                    } else {
                        89
                    }

                    rowLayout.addView(
                        cell,
                        LinearLayout.LayoutParams(
                            dp(width),
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    )
                }

                table.addView(rowLayout)
            }
            // Строка выбора одного наставника
            val chooseRow = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val emptyCell = TextView(requireContext())
            chooseRow.addView(
                emptyCell,
                LinearLayout.LayoutParams(dp(112), dp(55))
            )

            val chooseButtons = mutableListOf<android.widget.Button>()

            selected.forEach { mentor ->
                val button = android.widget.Button(requireContext()).apply {
                    text = "ВЫБРАТЬ"
                    textSize = 10f
                    isAllCaps = false
                    setPadding(0, 0, 0, 0)
                    minWidth = 0
                    minHeight = 0

                    backgroundTintList =
                        android.content.res.ColorStateList.valueOf(
                            Color.parseColor("#DCECFB")
                        )

                    setTextColor(Color.parseColor("#164B7D"))
                }

                chooseButtons.add(button)

                button.setOnClickListener {
                    val bundle = Bundle().apply {
                        putInt("mentorId", mentor.id)
                    }

                    findNavController().navigate(
                        R.id.action_mentorComparisonFragment_to_mentorProfileFragment,
                        bundle
                    )
                }

                chooseRow.addView(
                    button,
                    LinearLayout.LayoutParams(dp(89), dp(45))
                )
            }

            table.addView(chooseRow)
        }

        view.findViewById<TextView>(R.id.btnBackComparison)
            .setOnClickListener {
                findNavController().popBackStack()
            }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
