package com.example.tutor.workspace

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.tutor.R
import com.example.tutor.databinding.FragmentChatsBinding
import com.example.tutor.databinding.ItemChatBinding

class ChatsFragment : Fragment(R.layout.fragment_chats) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentChatsBinding.bind(view)
        val nav = findNavController()
        val isMentor = nav.isMentorWorkspace()
        val state = nav.getBackStackEntry(R.id.nav_graph).savedStateHandle
        val chats = listOf(false, true).map { isBot ->
            val row = ItemChatBinding.inflate(layoutInflater, binding.chatList, false)
            val lastMessage = state.get<ArrayList<String>>(conversationKey(isBot, isMentor))?.lastOrNull()
            row.chatName.setText(chatTitle(isBot, isMentor))
            row.chatBotIcon.isVisible = isBot
            row.chatBotIcon.setImageResource(R.drawable.robot_icon)
            if (!isBot) {
                row.chatAvatar.setText(if (isMentor) R.string.chat_student_initials else R.string.chat_mentor_initials)
            }
            row.chatPreview.text = lastMessage?.drop(1) ?: getString(
                if (isBot) R.string.chat_preview_bot else R.string.chat_preview_mentor
            )
            if (lastMessage != null) row.chatTime.setText(R.string.chat_now)
            row.root.setOnClickListener {
                nav.navigate(
                    if (isBot) R.id.action_chatsFragment_to_chatbotFragment
                    else R.id.action_chatsFragment_to_conversationFragment
                )
            }
            row.root
        }
        binding.chatList.showRows(chats)
    }
}

internal fun conversationKey(isBot: Boolean, isMentor: Boolean): String =
    "workspaceMessages:$isBot:$isMentor"

internal fun chatTitle(isBot: Boolean, isMentor: Boolean): Int = when {
    isBot -> R.string.chat_bot
    isMentor -> R.string.chat_student
    else -> R.string.chat_mentor
}
