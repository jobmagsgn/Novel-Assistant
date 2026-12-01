package app.novelassistant.ui

import androidx.compose.runtime.Composable
import app.novelassistant.ui.projects.ProjectListScreen
import app.novelassistant.ui.theme.NovelTheme
import org.koin.compose.viewmodel.koinViewModel

/** Root composable shared by every platform shell. */
@Composable
fun NovelAssistantApp() {
    NovelTheme {
        ProjectListScreen(viewModel = koinViewModel())
    }
}
