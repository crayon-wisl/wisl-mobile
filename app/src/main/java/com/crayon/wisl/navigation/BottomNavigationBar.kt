package com.crayon.wisl.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

    NavigationBar(
        containerColor = White
    ) {
        topLevelRoutes.forEach { topLevelRoute ->
            val selected = currentDestination
                ?.hierarchy
                ?.any { destination ->
                    destination.hasRoute(topLevelRoute.route::class)
                } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(topLevelRoute.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = topLevelRoute.icon),
                        contentDescription = topLevelRoute.name,
                        modifier = Modifier.then(
                            if (selected) {
                                Modifier.size(40.dp)
                            } else {
                                Modifier.size(35.dp)
                            }
                        )
                    )
                },
                label = {
                    Text(
                        topLevelRoute.name,
                        fontSize = if (selected) 8.sp else 10.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Dark_Navy_01,      // 선택된 아이콘 색
                    selectedTextColor = Dark_Navy_01,      // 선택된 텍스트 색
                    unselectedIconColor = Navy_02,  // 미선택 아이콘 색
                    unselectedTextColor = Navy_02,  // 미선택 텍스트 색
                    indicatorColor = White               // 선택된 배경 색
                )
            )
        }
    }
}

@Composable
fun shouldShowBottomBar(navController: NavHostController): Boolean {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    return currentDestination?.hierarchy?.any { destination ->
        topLevelRoutes.any { topLevelRoute ->
            destination.hasRoute(topLevelRoute.route::class)
        }
    } == true
}