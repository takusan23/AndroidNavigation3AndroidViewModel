package io.github.takusan23.androidnavigation3androidviewmodel

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.takusan23.androidnavigation3androidviewmodel.ui.theme.AndroidNavigation3AndroidViewModelTheme
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidNavigation3AndroidViewModelTheme {
                MainScreen()
            }
        }
    }
}

class HomeViewModel(application: Application, links: Links) : AndroidViewModel(application) // Android の ViewModel がエラーに...

@Composable
private fun MainScreen() {
    val backStack = rememberNavBackStack(Links.Home)
    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Links.Home> {
                SubScreen(
                    viewModel = viewModel(
                        extras = MutableCreationExtras(
                            (LocalViewModelStoreOwner.current as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras ?: CreationExtras.Empty
                        ).apply {
                            // Application を渡す付け焼き刃
                            set(ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY, LocalActivity.current!!.application)
                        },
                        factory = viewModelFactory {
                            initializer {
                                HomeViewModel(
                                    application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!,
                                    links = it
                                )
                            }
                        }
                    ),
                    title = "ホーム画面"
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubScreen(
    viewModel: HomeViewModel,
    title: String
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }) }
    ) { innerPadding ->
        // do nothing
    }
}

sealed interface Links : NavKey {
    @Serializable
    data object Home : Links
}