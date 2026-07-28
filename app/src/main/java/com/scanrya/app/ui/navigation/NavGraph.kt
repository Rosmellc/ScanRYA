package com.scannya.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scannya.app.ui.screens.document.DocumentDetailScreen
import com.scannya.app.ui.screens.filter.FilterScreen
import com.scannya.app.ui.screens.home.HomeScreen
import com.scannya.app.ui.screens.ocr.OcrScreen
import com.scannya.app.ui.screens.pdf.PdfViewerScreen
import com.scannya.app.ui.screens.scanner.ScannerScreen
import com.scannya.app.ui.screens.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val SCANNER = "scanner"
    const val FILTER = "filter/{imagePath}"
    const val DOCUMENT_DETAIL = "document/{documentId}"
    const val OCR = "ocr/{pageId}"
    const val PDF_VIEWER = "pdf/{documentId}"
    const val SETTINGS = "settings"

    fun filter(imagePath: String) = "filter/$imagePath"
    fun documentDetail(documentId: Long) = "document/$documentId"
    fun ocr(pageId: Long) = "ocr/$pageId"
    fun pdfViewer(documentId: Long) = "pdf/$documentId"
}

@Composable
fun ScanRYANavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onScanClick = { navController.navigate(Routes.SCANNER) },
                onDocumentClick = { documentId ->
                    navController.navigate(Routes.documentDetail(documentId))
                },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.SCANNER) {
            ScannerScreen(
                onImageCaptured = { imagePath ->
                    navController.navigate(Routes.filter(imagePath)) {
                        popUpTo(Routes.SCANNER) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FILTER,
            arguments = listOf(
                navArgument("imagePath") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val imagePath = backStackEntry.arguments?.getString("imagePath") ?: return@composable
            FilterScreen(
                imagePath = imagePath,
                onFilterApplied = { processedPath ->
                    navController.navigate(Routes.documentDetail(0)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DOCUMENT_DETAIL,
            arguments = listOf(
                navArgument("documentId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getLong("documentId") ?: return@composable
            DocumentDetailScreen(
                documentId = documentId,
                onOcrClick = { pageId ->
                    navController.navigate(Routes.ocr(pageId))
                },
                onPdfClick = {
                    navController.navigate(Routes.pdfViewer(documentId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.OCR,
            arguments = listOf(
                navArgument("pageId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val pageId = backStackEntry.arguments?.getLong("pageId") ?: return@composable
            OcrScreen(
                pageId = pageId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.PDF_VIEWER,
            arguments = listOf(
                navArgument("documentId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getLong("documentId") ?: return@composable
            PdfViewerScreen(
                documentId = documentId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
