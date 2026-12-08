package com.daily.planner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.daily.planner.ui.components.LiquidGlassBottomNav
import com.daily.planner.ui.components.NavTabItem
import com.daily.planner.ui.screens.FocusScreen
import com.daily.planner.ui.screens.QuadrantScreen
import com.daily.planner.ui.screens.StatsScreen
import com.daily.planner.ui.screens.TodoScreen
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: PlannerViewModel = viewModel()

            val navItems = remember {
                listOf(
                    NavTabItem("待办", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
                    NavTabItem("四象限", Icons.Rounded.GridView, Icons.Outlined.GridView),
                    NavTabItem("专注", Icons.Rounded.Timer, Icons.Outlined.Timer),
                    NavTabItem("统计", Icons.Rounded.BarChart, Icons.Outlined.BarChart)
                )
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = DesignTokens.ColorBackground,
                bottomBar = {
                    LiquidGlassBottomNav(
                        items = navItems,
                        selectedIndex = viewModel.selectedTab,
                        onItemSelected = { viewModel.selectedTab = it }
                    )
                }
            ) { innerPadding ->
                when (viewModel.selectedTab) {
                    0 -> TodoScreen(viewModel = viewModel, bottomPadding = innerPadding)
                    1 -> QuadrantScreen(viewModel = viewModel, bottomPadding = innerPadding)
                    2 -> FocusScreen(viewModel = viewModel, bottomPadding = innerPadding)
                    3 -> StatsScreen(viewModel = viewModel, bottomPadding = innerPadding)
                }
            }
        }
    }
}
