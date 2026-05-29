package com.example.sk.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.sk.R
import com.example.sk.data.local.AppPreferences
import com.example.sk.ui.navigation.AppointmentsRoute
import com.example.sk.ui.navigation.BookingRoute
import com.example.sk.ui.navigation.LoginRoute
import com.example.sk.ui.navigation.MastersRoute
import com.example.sk.ui.navigation.NavigationState
import com.example.sk.ui.navigation.RegisterRoute
import com.example.sk.ui.navigation.ServicesRoute
import com.example.sk.ui.screens.AppointmentsScreen
import com.example.sk.ui.screens.BookingScreen
import com.example.sk.ui.screens.LoginScreen
import com.example.sk.ui.screens.MastersScreen
import com.example.sk.ui.screens.RegisterScreen
import com.example.sk.ui.screens.ServicesScreen
import kotlinx.coroutines.launch

@Composable
fun SalonApp(
    preferences: AppPreferences,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
) {
    var isLoggedIn by remember { mutableStateOf(preferences.isLoggedIn) }

    androidx.compose.runtime.CompositionLocalProvider(LocalAppPreferences provides preferences) {
        if (!isLoggedIn) {
            AuthNavHost(
                onAuthenticated = { isLoggedIn = true },
            )
        } else {
            MainNavHost(
                preferences = preferences,
                darkTheme = darkTheme,
                onDarkThemeChange = onDarkThemeChange,
                onLogout = {
                    preferences.logout()
                    isLoggedIn = false
                },
            )
        }
    }
}

@Composable
private fun AuthNavHost(onAuthenticated: () -> Unit) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = LoginRoute) {
        composable<LoginRoute> {
            LoginScreen(
                onLoginSuccess = onAuthenticated,
                onNavigateToRegister = { navController.navigate(RegisterRoute) },
            )
        }
        composable<RegisterRoute> {
            RegisterScreen(
                onRegisterSuccess = onAuthenticated,
                onNavigateToLogin = { navController.popBackStack() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainNavHost(
    preferences: AppPreferences,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val navState = remember { NavigationState() }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("?") ?: ""

    val showBottomBar = currentRoute.contains("ServicesRoute") || currentRoute.contains("AppointmentsRoute")
    val showBackButton = !showBottomBar

    val title = when {
        currentRoute.contains("BookingRoute") -> stringResource(R.string.booking_title)
        currentRoute.contains("MastersRoute") -> stringResource(R.string.masters_title)
        currentRoute.contains("AppointmentsRoute") -> stringResource(R.string.my_appointments)
        else -> stringResource(R.string.services_title)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    }
                },
                actions = {
                    if (showBottomBar) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = stringResource(R.string.dark_theme),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                        Switch(
                            checked = darkTheme,
                            onCheckedChange = onDarkThemeChange,
                        )
                        IconButton(onClick = onLogout) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.logout),
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute.contains("ServicesRoute"),
                        onClick = {
                            navController.navigate(ServicesRoute) {
                                popUpTo(ServicesRoute) { inclusive = true }
                            }
                        },
                        icon = { Icon(Icons.Default.ContentCut, contentDescription = null) },
                        label = { Text(stringResource(R.string.services_title)) },
                    )
                    NavigationBarItem(
                        selected = currentRoute.contains("AppointmentsRoute"),
                        onClick = {
                            navController.navigate(AppointmentsRoute) {
                                popUpTo(ServicesRoute)
                            }
                        },
                        icon = { Icon(Icons.Default.Event, contentDescription = null) },
                        label = { Text(stringResource(R.string.my_appointments)) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ServicesRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<ServicesRoute> {
                ServicesScreen(
                    onServiceClick = { service ->
                        navState.selectService(service)
                        navController.navigate(MastersRoute(service.id))
                    },
                )
            }

            composable<MastersRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<MastersRoute>()
                MastersScreen(
                    serviceId = route.serviceId,
                    onMasterClick = { master ->
                        navState.selectMaster(master)
                        navController.navigate(BookingRoute(route.serviceId, master.id))
                    },
                )
            }

            composable<BookingRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<BookingRoute>()
                val service = navState.serviceFor(route.serviceId)
                val master = navState.masterFor(route.masterId)
                BookingScreen(
                    service = service,
                    master = master,
                    initialName = preferences.clientName,
                    initialPhone = preferences.clientPhone,
                    snackbarHostState = snackbarHostState,
                    onBookingSuccess = { name, phone ->
                        preferences.clientName = name
                        preferences.clientPhone = phone
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.booking_success),
                            )
                        }
                        navController.navigate(AppointmentsRoute) {
                            popUpTo(ServicesRoute)
                        }
                    },
                )
            }

            composable<AppointmentsRoute> {
                AppointmentsScreen(phone = preferences.clientPhone)
            }
        }
    }
}
