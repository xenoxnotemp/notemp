package io.nekohasekai.sfa.compose.screen.profile

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.nekohasekai.sfa.compose.util.UiMotion

@Composable
fun EditProfileRoute(profileId: Long, onNavigateBack: () -> Unit, modifier: Modifier = Modifier) {
    if (profileId == -1L) {
        LaunchedEffect(Unit) {
            onNavigateBack()
        }
        return
    }

    val navController = rememberNavController()
    val sharedViewModel: EditProfileViewModel = viewModel()

    LaunchedEffect(profileId) {
        sharedViewModel.loadProfile(profileId)
    }

    NavHost(
        navController = navController,
        startDestination = "edit_profile",
        modifier = modifier,
    ) {
        composable(
            route = "edit_profile",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
        ) {
            EditProfileScreen(
                profileId = profileId,
                onNavigateBack = onNavigateBack,
                onNavigateToIconSelection = { currentIconId ->
                    navController.navigate("icon_selection/${Uri.encode(currentIconId ?: "null")}") {
                        launchSingleTop = true
                    }
                },
                onNavigateToEditContent = { isReadOnly ->
                    navController.navigate("edit_content/$isReadOnly") {
                        launchSingleTop = true
                    }
                },
                viewModel = sharedViewModel,
            )
        }

        composable(
            route = "icon_selection/{currentIconId}",
            arguments =
            listOf(
                navArgument("currentIconId") {
                    type = NavType.StringType
                    nullable = true
                },
            ),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
        ) { backStackEntry ->
            val currentIconId =
                backStackEntry.arguments?.getString("currentIconId")
                    ?.takeIf { it != "null" }

            IconSelectionScreen(
                currentIconId = currentIconId,
                onIconSelected = { iconId ->
                    sharedViewModel.updateIcon(iconId)
                    navController.popBackStack("edit_profile", inclusive = false)
                },
                onNavigateBack = {
                    navController.popBackStack("edit_profile", inclusive = false)
                },
            )
        }

        composable(
            route = "edit_content/{isReadOnly}",
            arguments =
            listOf(
                navArgument("isReadOnly") {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(UiMotion.DURATION_NORMAL),
                )
            },
        ) { backStackEntry ->
            val isReadOnly = backStackEntry.arguments?.getBoolean("isReadOnly") ?: false

            EditProfileContentScreen(
                profileId = profileId,
                onNavigateBack = {
                    navController.popBackStack("edit_profile", inclusive = false)
                },
                isReadOnly = isReadOnly,
            )
        }
    }
}
