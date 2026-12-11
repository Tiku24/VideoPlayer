package com.example.videoplayer.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier,navController: NavController) {

    val tabs = listOf(
        TabItem(
            name = "Folders",
            icon = Icons.Outlined.FolderSpecial,
        ),
        TabItem(
            name = "Videos",
            icon = Icons.Outlined.Videocam,
        )
    )
    val scope = rememberCoroutineScope()
    var pagerState = rememberPagerState(pageCount = { tabs.size })
    val selectedTabIndex = remember { derivedStateOf { pagerState.currentPage } }
    Column(modifier) {
        TabRow(
            selectedTabIndex = selectedTabIndex.value
        ) {
            tabs.forEachIndexed { index, tabItem ->
                Tab(
                    selected = selectedTabIndex.value == index,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                ) {
                    Row(modifier = Modifier.padding(bottom = 10.dp)) {
                        Icon(
                            imageVector = tabItem.icon,
                            contentDescription = null
                        )
                        Text(text = tabItem.name)
                    }
                }
            }
        }
        HorizontalPager(state = pagerState) {
            when (it) {
                0 -> FolderScreen(navController)
                1 -> VideoScreen(navController = navController)
            }
        }
    }
}

data class TabItem(val name: String, val icon: ImageVector)