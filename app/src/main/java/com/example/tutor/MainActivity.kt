package com.example.tutor


import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tutor.databinding.ActivityMainBinding
import com.example.tutor.workspace.isMentorWorkspace

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nav = setupWorkspaceNavigation()

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val isConversation = nav.currentDestination?.id.isConversation()
            if (isConversation) {
                binding.workspaceNavigation.isVisible =
                    !insets.isVisible(WindowInsetsCompat.Type.ime())
            }
            val bottom = maxOf(bars.bottom, ime.bottom)
            v.setPadding(bars.left, bars.top, bars.right, bottom)
            insets
        }
    }

    private fun setupWorkspaceNavigation(): NavController {
        val host = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as NavHostFragment
        val nav = host.navController
        val bottom = binding.workspaceNavigation

        fun homeDestination(): Int =
            if (nav.isMentorWorkspace()) {
                R.id.mentorQuestionnaireSuccessFragment
            } else {
                R.id.recommendationsFragment
            }

        bottom.setOnItemSelectedListener { item ->
            val home = homeDestination()
            when (item.itemId) {
                R.id.workspaceHome -> nav.popBackStack(home, false)
                R.id.calendarFragment, R.id.chatsFragment, R.id.workspaceProfile -> {
                    nav.navigate(item.itemId, null, navOptions {
                        popUpTo(home)
                        launchSingleTop = true
                    })
                    true
                }
                else -> false
            }
        }
        bottom.setOnItemReselectedListener { item ->
            if (item.itemId == R.id.chatsFragment &&
                nav.currentDestination?.id.isConversation()
            ) {
                nav.popBackStack(R.id.chatsFragment, false)
            }
        }

        nav.addOnDestinationChangedListener { _, destination, _ ->
            val selected = when (destination.id) {
                R.id.recommendationsFragment -> R.id.workspaceHome
                R.id.calendarFragment -> R.id.calendarFragment
                R.id.workspaceProfile -> R.id.workspaceProfile
                R.id.chatsFragment, R.id.conversationFragment, R.id.chatbotFragment -> R.id.chatsFragment
                else -> null
            }
            bottom.isVisible = selected != null
            selected?.let { bottom.menu.findItem(it).isChecked = true }
            ViewCompat.requestApplyInsets(binding.main)
        }
        return nav
    }
}

private fun Int?.isConversation(): Boolean =
    this == R.id.conversationFragment || this == R.id.chatbotFragment
