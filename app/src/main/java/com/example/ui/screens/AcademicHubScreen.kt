package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.navigation.AcademicTab
import com.example.ui.navigation.AppRoute
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t

@Composable
fun AcademicHubScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    initialTabKey: String,
    onNavigate: (AppRoute) -> Unit
) {
    var activeTab by rememberSaveable {
        mutableStateOf(
            AcademicTab.entries.firstOrNull { it.key == initialTabKey } ?: AcademicTab.SYLLABUS
        )
    }

    LaunchedEffect(initialTabKey) {
        val target = AcademicTab.entries.firstOrNull { it.key == initialTabKey }
        if (target != null) activeTab = target
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AcademicTab.entries) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(uiState.t(tab.en, tab.bn)) },
                    modifier = Modifier.testTag("academic_tab_${tab.key}")
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        when (activeTab) {
            AcademicTab.SYLLABUS -> SyllabusScreen(uiState = uiState)
            AcademicTab.PLANNER -> PlannerScreen(uiState = uiState, viewModel = viewModel)
            AcademicTab.GPA -> GpaScreen(uiState = uiState, viewModel = viewModel)
            AcademicTab.CALENDAR -> CalendarTabScreen(uiState = uiState)
            AcademicTab.PROGRAM -> ProgramTabScreen(uiState = uiState)
            AcademicTab.EXAM -> ExamTabScreen(uiState = uiState, viewModel = viewModel, onNavigate = onNavigate)
        }
    }
}
