package com.myhome.aidesign.navigation

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.myhome.aidesign.components.PremiumBottomBar
import com.myhome.aidesign.data.PreferencesManager
import com.myhome.aidesign.ui.ai.AiDesignScreen
import com.myhome.aidesign.ui.ai.AiDesignViewModel
import com.myhome.aidesign.ui.ai.AiResultScreen
import com.myhome.aidesign.ui.home.HomeScreen
import com.myhome.aidesign.ui.language.LanguageScreen
import com.myhome.aidesign.ui.settings.LegalDocumentScreen
import com.myhome.aidesign.ui.settings.SettingsScreen
import com.myhome.aidesign.ui.splash.SplashScreen
import kotlinx.coroutines.launch

@Composable
fun MyHomeAppNavigation() {
    val context = LocalContext.current
    val prefs = remember(context) { PreferencesManager(context) }
    val scope = rememberCoroutineScope()

    val isLanguageSelected by prefs.isLanguageSelected.collectAsState(initial = null)
    val selectedLanguageCode by prefs.selectedLanguageCode.collectAsState(initial = "en")

    val navController = rememberNavController()
    val aiViewModel: AiDesignViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"

    val mainTabs = setOf("home", "settings")

    Scaffold(
        bottomBar = {
            if (currentRoute in mainTabs) {
                PremiumBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { target ->
                        if (target == "ai_design") {
                            navController.navigate("ai_design")
                        } else if (target != currentRoute) {
                            navController.navigate(target) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable("splash") {
                SplashScreen(
                    isLanguageSelected = isLanguageSelected,
                    onFinished = { goToLanguage ->
                        val next = if (goToLanguage) "language" else "home"
                        navController.navigate(next) {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            composable("language") {
                LanguageScreen(
                    initialCode = selectedLanguageCode,
                    onContinue = { code ->
                        scope.launch {
                            prefs.saveLanguage(code)
                            AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags(code)
                            )
                            navController.navigate("home") {
                                popUpTo("language") { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable("home") {
                HomeScreen(
                    onOpenAiMode = { mode ->
                        aiViewModel.setMode(mode)
                        navController.navigate("ai_design")
                    },
                    onOpenSettings = {
                        navController.navigate("settings") {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("settings") {
                SettingsScreen(
                    onOpenLanguage = { navController.navigate("language") },
                    onOpenLegalDoc = { docType -> navController.navigate("legal/$docType") }
                )
            }

            composable("ai_design") {
                AiDesignScreen(
                    viewModel = aiViewModel,
                    onNavigateToResult = { navController.navigate("ai_result") },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("ai_result") {
                AiResultScreen(
                    viewModel = aiViewModel,
                    onGenerateAgain = { navController.popBackStack() },
                    onBackHome = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = "legal/{docType}",
                arguments = listOf(navArgument("docType") { type = NavType.StringType })
            ) { entry ->
                val docType = entry.arguments?.getString("docType") ?: "privacy"
                LegalDocumentScreen(
                    docType = docType,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}