package com.rhythm.rhythm

import android.os.Bundle
import androidx.compose.foundation.layout.WindowInsets
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = AppDatabase.get(this).rhythmRepository()
        val store = ActiveIdStore(this)
        setContent {
            val viewModel: MainViewModel = viewModel(){
                MainViewModel(store)
            }

            val bottomPadding = WindowInsets.systemBars
                .asPaddingValues()
                .calculateBottomPadding()
            val topPadding = WindowInsets.systemBars
                .asPaddingValues()
                .calculateTopPadding()
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier
                    .padding(top = topPadding, bottom = bottomPadding)
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        repo = repo,
                        mainViewModel = viewModel,
                        onSettingJump = {
                            navController.navigate(Routes.LIST)
                        }
                    )
                }

                composable(Routes.DETAIL) {
                    val id = it.arguments?.getString(Routes.PARAMS.ID)?.toLongOrNull()
                    DetailScreen(id, repo, onEditDone = {
                        navController.popBackStack()
                    })
                }

                composable(Routes.LIST) {
                    ListScreen(
                        repo = repo,
                        onSelect = { id ->
                            viewModel.setCurrentId( id)
                            navController.navigate(Routes.HOME) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) {
                                    inclusive = true
                                }
                            }
                        },
                        onEdit = { id ->
                            navController.navigate(Routes.detail(id))
                        },
                        onAdd = {
                            navController.navigate(Routes.detail(0))
                        }
                    )
                }
            }

        }
    }
}
