package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import lt.vilniustech.gsk.mkdfs_23.rusne.MainViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.data.CvSection

private object Routes {
    const val HOME = "home"
    const val CV = "cv"
    const val CV_EDIT = "cv_edit/{id}?section={section}"
    const val PORTFOLIO = "portfolio"
    const val PROJECT = "project/{id}"
    const val PROJECT_EDIT = "project_edit/{id}"
    const val CONTACT = "contact"

    fun cvEdit(id: String = "new", section: CvSection? = null) =
        "cv_edit/$id" + (section?.let { "?section=${it.name}" } ?: "")
    fun projectEdit(id: String = "new") = "project_edit/$id"
}

@Composable
fun VizitineApp(widthClass: WindowWidthSizeClass, vm: MainViewModel = viewModel()) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    val wide = widthClass != WindowWidthSizeClass.Compact

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                wide = wide,
                onCv = { nav.navigate(Routes.CV) },
                onPortfolio = { nav.navigate(Routes.PORTFOLIO) },
                onContact = { nav.navigate(Routes.CONTACT) },
            )
        }
        composable(Routes.CV) {
            CvScreen(
                vm = vm,
                wide = wide,
                onBack = back,
                onAdd = { section -> nav.navigate(Routes.cvEdit(section = section)) },
                onEdit = { id -> nav.navigate(Routes.cvEdit(id)) },
            )
        }
        composable(
            Routes.CV_EDIT,
            arguments = listOf(navArgument("section") { nullable = true; defaultValue = null }),
        ) {
            CvEditScreen(onBack = back)
        }
        composable(Routes.PORTFOLIO) {
            PortfolioScreen(
                vm = vm,
                wide = wide,
                onBack = back,
                onOpen = { id -> nav.navigate("project/$id") },
                onAdd = { nav.navigate(Routes.projectEdit()) },
            )
        }
        composable(Routes.PROJECT) { entry ->
            ProjectScreen(
                vm = vm,
                projectId = entry.arguments?.getString("id").orEmpty(),
                wide = wide,
                onBack = back,
                onEdit = { id -> nav.navigate(Routes.projectEdit(id)) },
            )
        }
        composable(Routes.PROJECT_EDIT) {
            ProjectEditScreen(onBack = back)
        }
        composable(Routes.CONTACT) {
            ContactScreen(vm = vm, wide = wide, onBack = back)
        }
    }
}
