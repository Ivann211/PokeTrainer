package com.example.poketrainer.ui.navigation

import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.R
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.components.PokeTrainerNavigationBar
import com.example.poketrainer.ui.screens.auth.LoginRoute
import com.example.poketrainer.ui.screens.auth.LoginViewModel
import com.example.poketrainer.ui.screens.auth.RegisterRoute
import com.example.poketrainer.ui.screens.auth.RegisterViewModel
import com.example.poketrainer.ui.screens.pokemon.CreatePokemonScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonCreateViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonListScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonListViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonUpdateScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonUpdateViewModel
import com.example.poketrainer.ui.screens.profile.ProfileScreen
import com.example.poketrainer.ui.screens.profile.ProfileViewModel
import com.example.poketrainer.ui.screens.splash.SplashRoute
import com.example.poketrainer.ui.screens.splash.SplashViewModel
import com.example.poketrainer.ui.screens.trainers.TrainerDetailViewModel
import com.example.poketrainer.ui.screens.trainers.TrainersScreen
import com.example.poketrainer.ui.screens.trainers.TrainersViewModel
import com.example.poketrainer.ui.screens.trainers.TrainerDetailScreen

@Composable
fun PokeTrainerNavigation(appContainer: AppContainer) {
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val loggedIn by appContainer.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)
    val current = backStack.lastOrNull()

    LaunchedEffect(loggedIn, current) {
        if (!loggedIn && current !in setOf(Splash, Login, Register)) navigator.replaceAll(Login)
    }

    val selectedTab = when (current) {
        Trainers -> TopLevelDestination.TRAINERS
        Profile -> TopLevelDestination.PROFILE
        MyPokemon -> TopLevelDestination.TEAM
        else -> null
    }

    Scaffold(
        bottomBar = {
            if (loggedIn && selectedTab != null) {
                PokeTrainerNavigationBar(selected = selectedTab) { navigator.switchTab(it) }
            }
        }
    ) { contentPadding ->
        NavDisplay(
            backStack = backStack,
            onBack = { navigator.goBack() },
            entryDecorators = listOf(rememberViewModelStoreNavEntryDecorator()),
            modifier = androidx.compose.ui.Modifier.padding(contentPadding),
            entryProvider = entryProvider {
                entry<Splash> {
                    val vm: SplashViewModel = viewModel(factory = SplashViewModel.factory(appContainer.authRepository))
                    SplashRoute(vm, onLogin = { navigator.replaceAll(Login) }, onMyPokemon = { navigator.replaceAll(MyPokemon) })
                }
                entry<Login> {
                    val vm: LoginViewModel = viewModel(factory = LoginViewModel.factory(appContainer.authRepository))
                    LoginRoute(vm, onRegisterClick = { navigator.navigate(Register) }, onLoginSuccess = { navigator.replaceAll(MyPokemon) })
                }
                entry<Register> {
                    val vm: RegisterViewModel = viewModel(factory = RegisterViewModel.factory(appContainer.authRepository))
                    RegisterRoute(vm, onLoginClick = { navigator.goBack() }, onRegisterSuccess = { navigator.replaceAll(MyPokemon) })
                }
                entry<MyPokemon> {
                    val vm: PokemonListViewModel = viewModel(factory = PokemonListViewModel.factory(appContainer.pokemonRepository))
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    val isLoadingMore by vm.isLoadingMore.collectAsStateWithLifecycle()
                    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
                    val sortOption by vm.sortOption.collectAsStateWithLifecycle()
                    PokemonListScreen(
                        state = state,
                        messages = vm.messages,
                        onPokemonClick = { navigator.navigate(PokemonDetail(it)) },
                        onAddClick = { navigator.navigate(CreatePokemon) },
                        onRefresh = vm::load,
                        onRelease = vm::release,
                        hasMore = vm.hasMore,
                        isLoadingMore = isLoadingMore,
                        onLoadMore = vm::loadNextPage,
                        searchQuery = searchQuery,
                        sortOption = sortOption,
                        onSearchQueryChange = vm::onSearchQueryChange,
                        onClearSearch = vm::clearSearch,
                        onSortOptionChange = vm::onSortOptionChange
                    )
                }
                entry<CreatePokemon> {
                    val vm: PokemonCreateViewModel = viewModel(factory = PokemonCreateViewModel.factory(appContainer.pokemonRepository))
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val captureNotice = stringResource(
                        if (state.typeUpdated) {
                            R.string.pokemon_capture_type_updated
                        } else {
                            R.string.pokemon_capture_success
                        },
                        state.savedPokemonName
                    )
                    CreatePokemonScreen(
                        state = state,
                        onNombreChange = vm::onNombreChange,
                        onTipoChange = vm::onTipoChange,
                        onNivelChange = vm::onNivelChange,
                        onCreate = vm::create,
                        onBack = { navigator.goBack() },
                        onCreated = { id ->
                            navigator.replaceAll(MyPokemon)
                            navigator.navigate(PokemonDetail(id, captureNotice))
                        }
                    )
                }
                entry<PokemonDetail> { key ->
                    val vm: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.factory(key.id, appContainer.pokemonRepository, appContainer.tokenManager))
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    val messages = vm.messages
                    LaunchedEffect(vm) {
                        vm.released.collect { navigator.replaceAll(MyPokemon) }
                    }
                    PokemonDetailScreen(
                        state = state,
                        onBack = { navigator.goBack() },
                        onRetry = vm::loadPokemon,
                        onEdit = { navigator.navigate(EditPokemon(it)) },
                        onRelease = vm::releasePokemon,
                        onTrainerClick = { navigator.navigate(TrainerDetail(it)) },
                        messages = messages,
                        initialMessage = key.notice
                    )
                }
                entry<EditPokemon> { key ->
                    val vm: PokemonUpdateViewModel = viewModel(factory = PokemonUpdateViewModel.factory(key.id, appContainer.pokemonRepository))
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(state.savedPokemonId) { if (state.savedPokemonId != null) navigator.goBack() }
                    PokemonUpdateScreen(state, vm::onNombreChange, vm::onTipoChange, vm::onNivelChange, vm::saveChanges, { navigator.goBack() })
                }
                entry<Trainers> {
                    val vm: TrainersViewModel = viewModel(factory = TrainersViewModel.factory(appContainer.trainerRepository))
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    val trainerId by appContainer.tokenManager.trainerId.collectAsStateWithLifecycle(initialValue = null)
                    TrainersScreen(state, vm::onQueryChange, vm::refresh, { navigator.navigate(TrainerDetail(it)) }, trainerId, vm::loadNextPage)
                }
                entry<TrainerDetail> { key ->
                    val vm: TrainerDetailViewModel = viewModel(factory = TrainerDetailViewModel.factory(key.id, appContainer.trainerRepository, appContainer.tokenManager))
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    TrainerDetailScreen(state, { navigator.goBack() }, vm::loadTrainer, { navigator.switchTab(TopLevelDestination.PROFILE) }, { navigator.navigate(PokemonDetail(it)) })
                }
                entry<Profile> {
                    val vm: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(appContainer.trainerRepository, appContainer.tokenManager, appContainer.authRepository))
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    LaunchedEffect(state.sessionClosed) { if (state.sessionClosed) navigator.replaceAll(Login) }
                    ProfileScreen(state, vm::onNameChange, vm::onEmailChange, vm::onRegionChange, vm::saveChanges, vm::logout, vm::deleteAccount)
                }
            }
        )
    }
}
