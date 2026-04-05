package com.locallifeadvisor.app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.locallifeadvisor.app.presentation.home.HomeScreen
import com.locallifeadvisor.app.presentation.insight.InsightDetailScreen
import com.locallifeadvisor.app.presentation.onboarding.OnboardingScreen
import com.locallifeadvisor.app.presentation.onboarding.OnboardingViewModel
import com.locallifeadvisor.app.presentation.permissions.PermissionsScreen
import com.locallifeadvisor.app.presentation.privacy.PrivacyScreen
import com.locallifeadvisor.app.presentation.settings.SettingsScreen
import com.locallifeadvisor.app.presentation.startup.StartupViewModel
import com.locallifeadvisor.app.presentation.timeline.TimelineScreen

@Composable
fun AdvisorNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startupViewModel: StartupViewModel = hiltViewModel(),
) {
    val startup by startupViewModel.state.collectAsStateWithLifecycle()

    when (val s = startup) {
        null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        else -> {
            val start = if (s.onboardingCompleted) Routes.Home else Routes.Onboarding
            NavHost(
                navController = navController,
                startDestination = start,
                modifier = modifier,
            ) {
                composable(Routes.Onboarding) {
                    OnboardingScreen(
                        onConfigureAccess = {
                            navController.navigate(Routes.Permissions) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(Routes.Permissions) {
                    val onboardingVm: OnboardingViewModel = hiltViewModel()
                    PermissionsScreen(
                        onPrimary = {
                            onboardingVm.completeOnboarding {
                                val prev = navController.previousBackStackEntry?.destination?.route
                                if (prev == Routes.Onboarding) {
                                    navController.navigate(Routes.Home) {
                                        popUpTo(Routes.Onboarding) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else {
                                    navController.popBackStack()
                                }
                            }
                        },
                    )
                }
                composable(Routes.Home) {
                    HomeScreen(
                        onOpenSettings = { navController.navigate(Routes.Settings) },
                        onOpenTimeline = { navController.navigate(Routes.Timeline) },
                        onOpenInsight = { id -> navController.navigate(Routes.insightDetail(id)) },
                        onOpenPermissions = { navController.navigate(Routes.Permissions) },
                    )
                }
                composable(
                    Routes.InsightDetail,
                    arguments = listOf(
                        navArgument("id") { type = NavType.LongType },
                    ),
                ) {
                    InsightDetailScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.Timeline) {
                    TimelineScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.Settings) {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenPrivacy = { navController.navigate(Routes.Privacy) },
                    )
                }
                composable(Routes.Privacy) {
                    PrivacyScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
