package com.kurumsal.arsiv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kurumsal.arsiv.ui.*

sealed interface Screen {
    data object Home : Screen
    data object New : Screen
    data class Detail(val id: Long) : Screen
    data class Edit(val id: Long) : Screen
}

class MainActivity : ComponentActivity() {
    private val vm: ArchiveViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArsivTheme {
                var screen by remember { mutableStateOf<Screen>(Screen.Home) }
                val docs by vm.docs.collectAsStateWithLifecycle()
                val total by vm.total.collectAsStateWithLifecycle()
                val q by vm.query.collectAsStateWithLifecycle()
                val cat by vm.category.collectAsStateWithLifecycle()

                BackHandler(screen != Screen.Home) {
                    screen = when (val s = screen) {
                        is Screen.Edit -> Screen.Detail(s.id)
                        else -> Screen.Home
                    }
                }

                when (val s = screen) {
                    Screen.Home -> ListScreen(
                        docs, total, q, { vm.query.value = it }, cat, { vm.category.value = it },
                        onOpen = { screen = Screen.Detail(it) }, onAdd = { screen = Screen.New }
                    )
                    Screen.New -> EditScreen(null, onBack = { screen = Screen.Home }) { d, uri, rm ->
                        vm.save(d, uri, rm) { screen = Screen.Home }
                    }
                    is Screen.Detail -> {
                        val doc by remember(s.id) { vm.one(s.id) }.collectAsStateWithLifecycle(null)
                        DetailScreen(doc, onBack = { screen = Screen.Home }, onEdit = { screen = Screen.Edit(s.id) },
                            onDelete = { d -> vm.delete(d) { screen = Screen.Home } })
                    }
                    is Screen.Edit -> {
                        val doc by remember(s.id) { vm.one(s.id) }.collectAsStateWithLifecycle(null)
                        doc?.let { d ->
                            EditScreen(d, onBack = { screen = Screen.Detail(s.id) }) { nd, uri, rm ->
                                vm.save(nd, uri, rm) { screen = Screen.Detail(s.id) }
                            }
                        }
                    }
                }
            }
        }
    }
}
