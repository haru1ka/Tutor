package com.example.tutor.workspace

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.tutor.R
import com.example.tutor.databinding.FragmentConversationBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ConversationFragment : Fragment(R.layout.fragment_conversation) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentConversationBinding.bind(view)
        val nav = findNavController()
        val isBot = requireArguments().getBoolean("isBot")
        val isMentor = nav.isMentorWorkspace()
        val key = conversationKey(isBot, isMentor)
        val state = nav.getBackStackEntry(R.id.nav_graph).savedStateHandle
        val messages = state.get<ArrayList<String>>(key)?.toMutableList() ?: mutableListOf()
        val topics = mapOf(
            getString(R.string.chat_bot_choose) to R.string.chat_bot_choose_answer,
            getString(R.string.chat_preview_bot) to R.string.chat_bot_reschedule_answer,
            getString(R.string.chat_bot_payments) to R.string.chat_bot_payments_answer
        )

        binding.conversationTitle.setText(chatTitle(isBot, isMentor))
        binding.contactCurator.isVisible = isBot
        binding.contactCurator.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.chat_contact_curator)
                .setMessage(R.string.chat_curator_unavailable)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        binding.chatBack.setOnClickListener { nav.popBackStack() }

        fun render(scrollToEnd: Boolean) {
            val opening = getString(if (isBot) R.string.chat_bot_greeting else R.string.chat_preview_mentor)
            val rows = mutableListOf<View>(bubble(opening, outgoing = false))
            if (isBot) {
                topics.keys.forEach { topic ->
                    rows.add(MaterialButton(requireContext()).apply {
                        text = topic
                        isAllCaps = false
                        backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.blue))
                        setTextColor(ContextCompat.getColor(context, R.color.dark_blue))
                        layoutParams = ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT)
                        setOnClickListener {
                            messages.add(">$topic")
                            messages.add("<" + getString(topics.getValue(topic)))
                            state[key] = ArrayList(messages)
                            render(scrollToEnd = true)
                        }
                    })
                }
            }
            rows += messages.map { bubble(it.drop(1), outgoing = it.startsWith(">")) }
            binding.messageList.showRows(rows, spacing = 8)
            val constraints = ConstraintSet()
            constraints.clone(binding.messageList)
            rows.filterIsInstance<TextView>().filterNot { it is MaterialButton }.forEach { row ->
                val outgoing = row.tag == true
                constraints.setHorizontalBias(row.id, if (outgoing) 1f else 0f)
                constraints.setMargin(row.id, if (outgoing) ConstraintSet.START else ConstraintSet.END, row.dp(54))
            }
            constraints.applyTo(binding.messageList)
            if (scrollToEnd) {
                binding.messageScroll.post {
                    binding.messageScroll.scrollTo(0, binding.messageList.bottom)
                }
            }
        }

        binding.sendMessage.setOnClickListener {
            val message = binding.messageInput.text.toString().trim()
            if (message.isEmpty()) return@setOnClickListener
            messages.add(">$message")
            if (isBot) messages.add("<" + getString(topics[message] ?: R.string.chat_bot_fallback))
            state[key] = ArrayList(messages)
            binding.messageInput.text.clear()
            render(scrollToEnd = true)
        }
        render(scrollToEnd = messages.isNotEmpty())
    }

    private fun bubble(message: String, outgoing: Boolean): TextView =
        TextView(requireContext()).apply {
            tag = outgoing
            text = message
            textSize = 16f
            typeface = ResourcesCompat.getFont(context, R.font.inter)
            setTextColor(ContextCompat.getColor(context, R.color.dark_blue))
            setBackgroundResource(
                if (outgoing) R.drawable.bg_message_outgoing else R.drawable.bg_message_incoming
            )
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            ).apply { constrainedWidth = true }
        }
}
