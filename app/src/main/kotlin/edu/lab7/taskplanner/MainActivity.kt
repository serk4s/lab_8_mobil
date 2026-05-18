package edu.lab7.taskplanner

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.compose.material3.MaterialTheme
import android.widget.EditText
import android.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.messaging.FirebaseMessaging
import edu.lab7.core.navigation.AppRoute
import edu.lab7.core.navigation.Navigator
import edu.lab7.core.remoteconfig.RemoteConfigService
import edu.lab7.core.remoteconfig.RemoteConfigState
import edu.lab7.feature.about.ui.AboutViewModel
import edu.lab7.feature.auth.domain.model.AuthProvider
import edu.lab7.feature.auth.domain.model.AuthResult
import edu.lab7.feature.auth.ui.LoginViewModel
import edu.lab7.feature.profile.ui.ProfileScreen
import edu.lab7.feature.profile.ui.ProfileViewModel
import edu.lab7.feature.tasks.domain.model.Task
import edu.lab7.feature.tasks.ui.TasksViewModel
import edu.lab7.taskplanner.firebase.FirebaseProfileService
import edu.lab7.taskplanner.firebase.FirebaseUserProfile
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MainActivity : AppCompatActivity(), KoinComponent {
    private val tasksScreen: TasksViewModel by viewModel()
    private val profileScreen: ProfileViewModel by viewModel()
    private val loginScreen: LoginViewModel by viewModel()
    private val aboutScreen: AboutViewModel by viewModel()
    private val remoteConfigService: RemoteConfigService by inject()
    private val firebaseProfileService: FirebaseProfileService by inject()

    private lateinit var content: LinearLayout
    private lateinit var mainScrollView: ScrollView
    private var remoteConfigState = RemoteConfigState(
        welcomeBanner = "Welcome to Task Planner Firebase",
        experimentalFeatureEnabled = false,
    )
    private var firebaseProfileText = "Firebase profile\n- waiting for Firestore data"
    private var profileRegistration: ListenerRegistration? = null
    private var pushTarget: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pushTarget = intent.getStringExtra("push_screen")

        if (savedInstanceState == null) {
            tasksScreen.createTask(Task(1, "Prepare architecture draft", "2026-04-21"))
            tasksScreen.createTask(Task(2, "Submit lab report", "2026-04-19"))
            tasksScreen.completeTask(1)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        mainScrollView = ScrollView(this).apply {
            addView(content)
        }

        setContentView(mainScrollView)

        // Observe StateFlow states reactively!
        lifecycleScope.launch {
            loginScreen.sessionState.collect {
                render()
            }
        }
        lifecycleScope.launch {
            tasksScreen.uiState.collect {
                render()
            }
        }
        lifecycleScope.launch {
            profileScreen.profileState.collect {
                render()
            }
        }
        lifecycleScope.launch {
            aboutScreen.infoState.collect {
                render()
            }
        }

        requestNotificationPermission()
        loadRemoteConfig()
        refreshFcmToken()
        observeFirebaseProfile()
        render()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pushTarget = intent.getStringExtra("push_screen")
        render()
    }

    override fun onDestroy() {
        profileRegistration?.remove()
        super.onDestroy()
    }

    private fun render() {
        val navigator: Navigator by inject()

        if (loginScreen.sessionState.value != null && navigator.currentRoute() == AppRoute.PROFILE) {
            val composeView = ComposeView(this).apply {
                setContent {
                    MaterialTheme {
                        ProfileScreen(
                            profile = profileScreen.profileState.collectAsState().value,
                            onBackClick = {
                                profileScreen.openTasks()
                                render()
                            },
                            onLogoutClick = {
                                loginScreen.logout()
                                render()
                            },
                            onEditClick = {
                                showEditProfileDialog()
                            }
                        )
                    }
                }
            }
            setContentView(composeView)
            return
        }

        // Standard ScrollView Dashboard
        setContentView(mainScrollView)

        content.removeAllViews()
        addText(
            buildString {
                appendLine(remoteConfigState.welcomeBanner)
                append("Experimental feature: ${remoteConfigState.experimentalFeatureEnabled}")
            },
        )
        pushTarget?.let { target -> addText("Opened from push\n- target_screen=$target") }
        addText(loginScreen.render())

        if (loginScreen.currentSession() == null) {
            addButton("Войти через Яндекс ID") {
                login(AuthProvider.YANDEX)
            }
            addButton("Войти через VK") {
                login(AuthProvider.VK)
            }
            return
        }

        addText(tasksScreen.render())
        addButton("Открыть профиль (Compose)") {
            navigator.navigate(AppRoute.PROFILE)
            render()
        }
        addText(profileScreen.render())
        addText(firebaseProfileText)
        addText(aboutScreen.render())
        addButton("Открыть офис на карте") {
            openUri(aboutScreen.mapUri())
        }
        addButton("Построить маршрут до офиса") {
            openUri(aboutScreen.routeUri())
        }
        addButton("Выйти") {
            loginScreen.logout()
            render()
        }
    }

    private fun showEditProfileDialog() {
        val currentProfile = profileScreen.profileState.value
        val nameInput = EditText(this).apply {
            setText(currentProfile.userName)
        }
        val emailInput = EditText(this).apply {
            setText(currentProfile.email)
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
            addView(nameInput)
            addView(emailInput)
        }

        AlertDialog.Builder(this)
            .setTitle("Редактировать профиль")
            .setView(container)
            .setPositiveButton("Сохранить") { _, _ ->
                val newName = nameInput.text.toString()
                val newEmail = emailInput.text.toString()
                if (newName.isNotBlank() && newEmail.isNotBlank()) {
                    profileScreen.updateProfile(newName, newEmail)
                } else {
                    Toast.makeText(this, "Поля не должны быть пустыми", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun login(provider: AuthProvider) {
        lifecycleScope.launch {
            val result = loginScreen.login(provider)
            if (result is AuthResult.Success) {
                firebaseProfileService.saveCurrentUser(result.session)
                refreshFcmToken()
                observeFirebaseProfile()
            }
            render()
        }
    }

    private fun loadRemoteConfig() {
        remoteConfigState = remoteConfigService.current()
        remoteConfigService.fetchAndActivate { state ->
            remoteConfigState = state
            runOnUiThread { render() }
        }
    }

    private fun refreshFcmToken() {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                firebaseProfileService.updateFcmToken(token)
                observeFirebaseProfile()
            }
    }

    private fun observeFirebaseProfile() {
        profileRegistration?.remove()
        profileRegistration = firebaseProfileService.observeCurrentUser(
            onChanged = { profile ->
                firebaseProfileText = profile.render()
                runOnUiThread { render() }
            },
            onError = { error ->
                firebaseProfileText = "Firebase profile\n- error=${error.message}"
                runOnUiThread { render() }
            },
        )
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
        }
    }

    private fun addText(value: String) {
        content.addView(
            TextView(this).apply {
                text = value
                textSize = 16f
                typeface = Typeface.MONOSPACE
                movementMethod = ScrollingMovementMethod()
                setPadding(0, 0, 0, 24)
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )
    }

    private fun addButton(label: String, action: () -> Unit) {
        content.addView(
            Button(this).apply {
                text = label
                setOnClickListener { action() }
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )
    }

    private fun openUri(uri: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "Нет приложения для открытия карты", Toast.LENGTH_SHORT).show()
        }
    }

    private fun FirebaseUserProfile.render(): String {
        return buildString {
            appendLine("Firebase profile")
            appendLine("- userId=$userId")
            appendLine("- name=$name")
            appendLine("- email=$email")
            appendLine("- fcmToken=${fcmToken.take(16)}...")
            append("- updatedAtMillis=$updatedAtMillis")
        }
    }

    private companion object {
        const val REQUEST_NOTIFICATIONS = 7001
    }
}
