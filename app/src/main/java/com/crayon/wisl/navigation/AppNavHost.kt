package com.crayon.wisl.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.crayon.wisl.ui.screens.ChatScreen
import com.crayon.wisl.ui.screens.CompanySignUpScreen
import com.crayon.wisl.ui.screens.ForgotPasswordScreen
import com.crayon.wisl.ui.screens.FundingScreen
import com.crayon.wisl.ui.screens.HomeScreen
import com.crayon.wisl.ui.screens.IdeaSearchScreen
import com.crayon.wisl.ui.screens.LoginScreen
import com.crayon.wisl.ui.screens.ProfileScreen
import com.crayon.wisl.ui.screens.ProposalScreen
import com.crayon.wisl.ui.screens.SignUpScreen
import com.crayon.wisl.ui.screens.UserTypeSelectionScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Home,
        modifier = modifier
    ) {
        composable<Login> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Home) {
                        popUpTo(Login) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Onboarding)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(ForgotPassword)
                }
            )
        }
        composable<Home> {
            HomeScreen()
        }

        composable<Proposal> {
            ProposalScreen()
        }

        composable<Funding> {
            FundingScreen()
        }

        composable<Chat> {
            ChatScreen()
        }

        composable<Profile> {
            ProfileScreen()
        }

        composable<SignUp> {
            SignUpScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
                onNavigateToMain = {
                    navController.navigate(Home) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Onboarding> {
            UserTypeSelectionScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
                onGeneralUserSignUpClick = {
                    navController.navigate(SignUp)
                },
                onCompanyUserSignUpClick = {
                    navController.navigate(CompanySignUp)
                }
            )
        }

        composable<CompanySignUp> {
            CompanySignUpScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
                onNavigateToMain = {
                    navController.navigate(Home) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<ForgotPassword> {
            ForgotPasswordScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                },
            )
        }

        composable<IdeaSearch> {
            IdeaSearchScreen(
                onBackPressedCallback = {
                    navController.navigateUp()
                }
            )
        }
    }
}