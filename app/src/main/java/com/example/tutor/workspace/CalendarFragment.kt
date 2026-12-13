package com.example.tutor.workspace

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.tutor.R
import com.example.tutor.databinding.FragmentCalendarBinding
import com.example.tutor.databinding.ItemSessionBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

class CalendarFragment : Fragment(R.layout.fragment_calendar) {
    private data class Session(val date: LocalDate, val time: LocalTime, val topic: Int, val student: Int)

    private val locale = Locale.forLanguageTag("ru-RU")
    private val monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", locale)
    private val dateFormat = DateTimeFormatter.ofPattern("d MMMM", locale)
    private val weekdayFormat = DateTimeFormatter.ofPattern("EE", locale)
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", locale)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentCalendarBinding.bind(view)
        val nav = findNavController()
        val isMentor = nav.isMentorWorkspace()
        val state = nav.getBackStackEntry(R.id.nav_graph).savedStateHandle
        val today = LocalDate.now()
        var selectedDay = state.get<Long>("selectedDay")?.let(LocalDate::ofEpochDay) ?: today
        val sessions = listOf(
            Session(today, LocalTime.of(18, 0), R.string.session_portfolio, R.string.chat_student),
            Session(today.plusDays(1), LocalTime.of(14, 0), R.string.session_python, R.string.calendar_student_dmitry),
            Session(today.plusDays(2), LocalTime.of(15, 0), R.string.session_sql, R.string.calendar_student_victoria)
        )

        fun render() {
            state["selectedDay"] = selectedDay.toEpochDay()
            val monday = selectedDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            binding.calendarMonth.text = selectedDay.format(monthFormat)
                .replaceFirstChar { it.titlecase(locale) }
            showWeek(binding.calendarWeek, monday, selectedDay) { day ->
                selectedDay = day
                render()
            }
            val upcoming = sessions.filter { it.date >= selectedDay && it.date < monday.plusWeeks(1) }
            val rows = upcoming.map { session ->
                val row = ItemSessionBinding.inflate(layoutInflater, binding.sessionList, false)
                val time = session.time.format(timeFormat)
                val dateTime = when (session.date) {
                    today -> getString(R.string.calendar_today, time)
                    today.plusDays(1) -> getString(R.string.calendar_tomorrow, time)
                    else -> getString(R.string.calendar_date_time, session.date.format(dateFormat), time)
                }
                val topic = getString(session.topic)
                row.root.setBackgroundResource(
                    if (session.date == selectedDay) R.drawable.bg_session_primary
                    else R.drawable.bg_session_secondary
                )
                val person = getString(if (isMentor) session.student else R.string.chat_mentor)
                row.sessionTime.text = dateTime
                row.sessionPerson.text = person
                row.sessionTopic.text = topic
                row.sessionJoin.setOnClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(topic)
                        .setMessage(getString(R.string.calendar_demo_details, dateTime, person))
                        .setPositiveButton(android.R.string.ok, null)
                        .show()
                }
                row.root.apply {
                    layoutParams = ConstraintLayout.LayoutParams(
                        0, ConstraintLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        matchConstraintMaxWidth = dp(240)
                        horizontalBias = 0f
                    }
                }
            }
            if (rows.isEmpty()) {
                binding.sessionList.showRows(listOf(TextView(requireContext()).apply {
                    setText(R.string.calendar_empty)
                    textSize = 15f
                    setTextColor(ContextCompat.getColor(context, R.color.dark_blue))
                }))
            } else {
                binding.sessionList.showRows(rows, spacing = 12)
            }
        }

        binding.previousWeek.setOnClickListener {
            selectedDay = selectedDay.minusWeeks(1)
            render()
        }
        binding.nextWeek.setOnClickListener {
            selectedDay = selectedDay.plusWeeks(1)
            render()
        }
        render()
    }

    private fun showWeek(
        container: ConstraintLayout,
        monday: LocalDate,
        selected: LocalDate,
        onSelect: (LocalDate) -> Unit
    ) {
        container.removeAllViews()
        val days = (0L..6L).map { offset ->
            val day = monday.plusDays(offset)
            TextView(container.context).apply {
                id = View.generateViewId()
                text = "${day.format(weekdayFormat)}\n${day.dayOfMonth}"
                contentDescription = "${day.format(weekdayFormat)}, ${day.format(dateFormat)}"
                isSelected = day == selected
                gravity = Gravity.CENTER
                textSize = 13f
                typeface = ResourcesCompat.getFont(context, R.font.inter)
                setTextColor(ContextCompat.getColor(context, if (isSelected) R.color.white else R.color.dark_blue))
                setBackgroundResource(if (isSelected) R.drawable.bg_week_selected else R.drawable.bg_week_day)
                isFocusable = true
                setOnClickListener { onSelect(day) }
                container.addView(this, ConstraintLayout.LayoutParams(0, 0))
            }
        }
        val constraints = ConstraintSet()
        constraints.clone(container)
        val ids = days.map { it.id }.toIntArray()
        constraints.createHorizontalChainRtl(
            ConstraintSet.PARENT_ID, ConstraintSet.START,
            ConstraintSet.PARENT_ID, ConstraintSet.END,
            ids, null, ConstraintSet.CHAIN_SPREAD
        )
        days.forEach { day ->
            constraints.connect(day.id, ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP)
            constraints.connect(day.id, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM)
            constraints.setMargin(day.id, ConstraintSet.START, day.dp(2))
            constraints.setMargin(day.id, ConstraintSet.END, day.dp(2))
        }
        constraints.applyTo(container)
    }
}
