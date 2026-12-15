package com.example.tutor.workspace

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.tutor.R
import com.example.tutor.databinding.FragmentCabinetBinding

class CabinetFragment : Fragment(R.layout.fragment_cabinet) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentCabinetBinding.bind(view)
        val nav = findNavController()
        val isMentor = nav.isMentorWorkspace()
        val state = nav.getBackStackEntry(R.id.nav_graph).savedStateHandle
        val displayName = state.get<String>(cabinetNameKey(isMentor))
            ?.split(' ', limit = 2)
            ?.firstOrNull()
            ?.takeIf(String::isNotBlank)
            ?: getString(if (isMentor) R.string.cabinet_mentor_first_name else R.string.chat_student)

        binding.cabinetGreeting.text = getString(R.string.cabinet_greeting, displayName)
        binding.cabinetContactHeading.setText(
            if (isMentor) R.string.cabinet_your_student else R.string.cabinet_your_mentor
        )
        binding.cabinetContactName.setText(chatTitle(isBot = false, isMentor = isMentor))
        binding.cabinetContactAvatar.setText(
            if (isMentor) R.string.chat_student_initials else R.string.chat_mentor_initials
        )
        binding.cabinetGoalsHeading.setText(
            if (isMentor) R.string.cabinet_student_goals else R.string.cabinet_my_goals
        )
        binding.cabinetProgress.text = getString(R.string.cabinet_skills_progress, 40)

        val goals = listOf(
            binding.cabinetPortfolioCheck to binding.cabinetPortfolioLabel,
            binding.cabinetInternshipCheck to binding.cabinetInternshipLabel,
        )
        goals.forEachIndexed { index, (check, label) ->
            val key = "cabinetGoal:$isMentor:$index"
            check.isChecked = state.get<Boolean>(key) ?: (index == 0)
            check.contentDescription = label.text
            check.setOnCheckedChangeListener { _, checked -> state[key] = checked }
            label.setOnClickListener { check.performClick() }
        }

        binding.cabinetWrite.setOnClickListener {
            nav.navigate(R.id.chatsFragment)
            nav.navigate(R.id.action_chatsFragment_to_conversationFragment)
        }
    }
}

internal fun cabinetNameKey(isMentor: Boolean): String = "cabinetName:$isMentor"
