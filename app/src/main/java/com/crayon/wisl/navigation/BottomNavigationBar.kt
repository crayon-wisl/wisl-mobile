package com.crayon.wisl.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Navy_02
import com.crayon.wisl.ui.theme.White

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(containerColor = White) {
        topLevelRoutes.forEach { topLevelRoute ->
            val isProfileEdit = currentDestination?.hasRoute(ProfileEdit::class) == true
            val isPoint = currentDestination?.hasRoute(Point::class) == true
            val isMyPost = currentDestination?.hasRoute(MyPost::class) == true
            val isProfileTab = topLevelRoute.route::class == Profile::class
            val isMyLikesTab = currentDestination?.hasRoute(MyLikes::class) == true
            val isMyCommentsTab = currentDestination?.hasRoute(MyComments::class) == true
            val isMyFundingTab = currentDestination?.hasRoute(MyFunding::class) == true
            val isMyConstractsTab = currentDestination?.hasRoute(MyContracts::class) == true

            val selected = if ((isProfileEdit || isPoint || isMyPost || isMyLikesTab || isMyCommentsTab || isMyFundingTab || isMyConstractsTab) && isProfileTab) {
                true
            } else {
                currentDestination
                    ?.hierarchy
                    ?.any { destination ->
                        destination.hasRoute(topLevelRoute.route::class)
                    } == true
            }

            // ripple 제거한 커스텀 아이템
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        indication = null, // 👈 ripple 제거
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        if (isProfileEdit || isPoint || isMyPost || isMyLikesTab || isMyCommentsTab || isMyFundingTab || isMyConstractsTab) {
                            navController.popBackStack()
                        }
                        navController.navigate(topLevelRoute.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    .padding(vertical = 6.dp)
            ) {
                Icon(
                    painter = painterResource(id = topLevelRoute.icon),
                    contentDescription = topLevelRoute.name,
                    tint = if (selected) Dark_Navy_01 else Navy_02,
                    modifier = Modifier.size(if (selected) 40.dp else 35.dp)
                )
                Text(
                    text = topLevelRoute.name,
                    fontSize = if (selected) 8.sp else 10.sp,
                    color = if (selected) Dark_Navy_01 else Navy_02
                )
            }
        }
    }
}


@Composable
fun shouldShowBottomBar(navController: NavHostController): Boolean {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // ProfileEdit 화면도 포함시키기
    val isProfileEdit = currentDestination?.hasRoute(ProfileEdit::class) == true
    val isPoint = currentDestination?.hasRoute(Point::class) == true
    val isMyPost = currentDestination?.hasRoute(MyPost::class) == true
    val isMyLikes = currentDestination?.hasRoute(MyLikes::class) == true
    val isMyComments = currentDestination?.hasRoute(MyComments::class) == true
    val isMyFunding = currentDestination?.hasRoute(MyFunding::class) == true
    val isMyConstracts = currentDestination?.hasRoute(MyContracts::class) == true

    val isTopLevel = currentDestination?.hierarchy?.any { destination ->
        topLevelRoutes.any { topLevelRoute ->
            destination.hasRoute(topLevelRoute.route::class)
        }
    } == true

    return isTopLevel || isProfileEdit || isPoint || isMyPost || isMyLikes || isMyComments || isMyFunding || isMyConstracts
}