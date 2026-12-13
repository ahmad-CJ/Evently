package com.example.pdfstudio.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pdfstudio.ui.home.HomeScreen
import com.example.pdfstudio.ui.tools.ToolsScreen
import com.example.pdfstudio.ui.viewer.ViewerScreen

private const val HOME = "home"
private const val TOOLS = "tools"
private const val VIEWER = "viewer/{uri}"
private fun viewerRoute(uri: Uri) = "viewer/${Uri.encode(uri.toString())}"

@Composable
fun AppNav(incomingUri: Uri?, onIncomingConsumed: () -> Unit) {
    val nav = rememberNavController()

    LaunchedEffect(incomingUri) {
        incomingUri?.let {
            nav.navigate(viewerRoute(it))
            onIncomingConsumed()
        }
    }

    NavHost(navController = nav, startDestination = HOME) {
        composable(HOME) {
            HomeScreen(
                onOpen = { nav.navigate(viewerRoute(it)) },
                onTools = { nav.navigate(TOOLS) }
            )
        }
        composable(TOOLS) { ToolsScreen(onBack = { nav.popBackStack() }) }
        composable(VIEWER, arguments = listOf(navArgument("uri") { type = NavType.StringType })) { entry ->
            val uri = Uri.parse(entry.arguments?.getString("uri").orEmpty())
            ViewerScreen(uri = uri, onBack = { nav.popBackStack() })
        }
    }
}
