package edu.lab7.taskplanner

import android.app.Application
import android.util.Log
import edu.lab7.core.analytics.AnalyticsService
import edu.lab7.core.analytics.FakeAnalyticsService
import edu.lab7.core.navigation.AppRoute
import edu.lab7.core.navigation.InMemoryNavigator
import edu.lab7.core.navigation.Navigator
import edu.lab7.core.remoteconfig.RemoteConfigService
import edu.lab7.feature.about.data.InMemoryAboutRepository
import edu.lab7.feature.about.domain.repository.AboutRepository
import edu.lab7.feature.about.domain.usecase.GetCompanyInfoUseCase
import edu.lab7.feature.about.ui.AboutViewModel
import edu.lab7.feature.auth.data.AuthSdkConfig
import edu.lab7.feature.auth.data.EncryptedAuthSessionStore
import edu.lab7.feature.auth.data.YandexVkAuthService
import edu.lab7.feature.auth.domain.repository.AuthSessionStore
import edu.lab7.feature.auth.domain.service.AuthService
import edu.lab7.feature.auth.ui.LoginViewModel
import edu.lab7.feature.profile.data.RoomProfileRepository
import edu.lab7.feature.profile.domain.repository.ProfileRepository
import edu.lab7.feature.profile.domain.usecase.UpdateProfileUseCase
import edu.lab7.feature.profile.ui.ProfileViewModel
import edu.lab7.feature.tasks.data.InMemoryTaskRepository
import edu.lab7.feature.tasks.domain.repository.TaskRepository
import edu.lab7.feature.tasks.domain.usecase.AddTaskUseCase
import edu.lab7.feature.tasks.domain.usecase.CompleteTaskUseCase
import edu.lab7.feature.tasks.domain.usecase.ListTasksUseCase
import edu.lab7.feature.tasks.ui.TasksViewModel
import edu.lab7.feature.profile.domain.usecase.GetProfileUseCase
import org.koin.androidx.viewmodel.dsl.viewModel
import edu.lab7.taskplanner.analytics.AppMetricaAnalyticsService
import edu.lab7.taskplanner.firebase.FirebaseProfileService
import edu.lab7.taskplanner.firebase.FirebaseRemoteConfigService
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig
import org.koin.core.context.startKoin
import org.koin.dsl.module

class TaskPlannerApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val analyticsService = createAnalyticsService()

        startKoin {
            modules(
                module {
                    single<AnalyticsService> { analyticsService }
                    single<Navigator> { InMemoryNavigator(AppRoute.TASKS) }

                    single<TaskRepository> { InMemoryTaskRepository() }
                    single { AddTaskUseCase(get()) }
                    single { ListTasksUseCase(get()) }
                    single { CompleteTaskUseCase(get()) }
                    viewModel { TasksViewModel(get(), get(), get(), get(), get()) }

                    single<ProfileRepository> { RoomProfileRepository.create(this@TaskPlannerApp) }
                    single { GetProfileUseCase(get()) }
                    single { UpdateProfileUseCase(get()) }
                    viewModel { ProfileViewModel(get(), get(), get()) }

                    single<AuthSessionStore> { EncryptedAuthSessionStore(this@TaskPlannerApp) }
                    single { FirebaseProfileService(this@TaskPlannerApp, get()) }
                    single<AuthService> {
                        YandexVkAuthService(
                            sessionStore = get(),
                            config = AuthSdkConfig(
                                yandexClientId = BuildConfig.YANDEX_CLIENT_ID,
                                vkAppId = BuildConfig.VK_APP_ID,
                            ),
                        )
                    }
                    viewModel { LoginViewModel(get(), get()) }

                    single<AboutRepository> { InMemoryAboutRepository() }
                    single { GetCompanyInfoUseCase(get()) }
                    viewModel { AboutViewModel(get()) }

                    single<RemoteConfigService> { FirebaseRemoteConfigService(this@TaskPlannerApp) }
                },
            )
        }
    }

    private fun createAnalyticsService(): AnalyticsService {
        val key = BuildConfig.APPMETRICA_API_KEY
        return if (key.isBlank()) {
            FakeAnalyticsService { message -> Log.d("FakeAnalyticsService", message) }
        } else {
            val config = AppMetricaConfig.newConfigBuilder(key).build()
            AppMetrica.activate(this, config)
            AppMetricaAnalyticsService()
        }
    }
}
