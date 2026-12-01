package com.example.tutor.auth

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.tutor.R
import com.google.android.material.button.MaterialButton

class MentorProfileFragment : Fragment(R.layout.fragment_mentor_profile) {

    data class MentorProfile(
        val id: Int,
        val name: String,
        val initials: String,
        val experience: String,
        val compatibility: String,
        val about: String,
        val skills: String
    )

    private val mentors = listOf(
        MentorProfile(
            1,
            "Алексей Смирнов",
            "АС",
            "Опыт: 7 лет",
            "Совместимость: 95%",
            "Senior Data Scientist в Яндексе. Помогаю изучать анализ данных, машинное обучение и Python. Делюсь практическим опытом работы над IT-проектами.",
            "Python • SQL • Машинное обучение"
        ),
        MentorProfile(
            2,
            "Мария Иванова",
            "МИ",
            "Опыт: 5 лет",
            "Совместимость: 88%",
            "Product Designer. Помогаю развивать навыки дизайна интерфейсов, работать с пользовательским опытом и создавать сильное портфолио.",
            "UI/UX • Портфолио • Figma"
        ),
        MentorProfile(
            3,
            "Иван Петров",
            "ИП",
            "Опыт: 4 года",
            "Совместимость: 82%",
            "Помогаю изучать разработку, разбираться в программировании и создавать собственные проекты.",
            "Excel • SQL • Управление проектами"
        )
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mentorId = arguments?.getInt("mentorId") ?: 1
        val mentor = mentors.find { it.id == mentorId } ?: mentors.first()

        view.findViewById<TextView>(R.id.tvProfileAvatar).text =
            mentor.initials

        view.findViewById<TextView>(R.id.tvProfileName).text =
            mentor.name

        view.findViewById<TextView>(R.id.tvProfileExperience).text =
            mentor.experience

        view.findViewById<TextView>(R.id.tvProfileCompatibility).text =
            mentor.compatibility

        view.findViewById<TextView>(R.id.tvProfileAbout).text =
            mentor.about

        view.findViewById<TextView>(R.id.btnBackProfile)
            .setOnClickListener {
                findNavController().popBackStack()
            }

        view.findViewById<MaterialButton>(R.id.btnRequestMentorship)
            .setOnClickListener {
                // Обработчик запроса на менторство добавим отдельно
            }
    }
}
