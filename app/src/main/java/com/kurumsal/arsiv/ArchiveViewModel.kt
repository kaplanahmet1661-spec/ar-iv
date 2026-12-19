package com.kurumsal.arsiv

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kurumsal.arsiv.data.AppDb
import com.kurumsal.arsiv.data.ArchiveDoc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ArchiveViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDb.get(app).dao()
    private val dir = File(app.filesDir, "docs").apply { mkdirs() }

    val query = MutableStateFlow("")
    val category = MutableStateFlow("")

    val docs: StateFlow<List<ArchiveDoc>> =
        combine(query, category) { q, c -> q.trim() to c }
            .flatMapLatest { (q, c) -> dao.observe(q, c) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val total: StateFlow<Int> = dao.count()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun one(id: Long): Flow<ArchiveDoc?> = dao.observeOne(id)

    fun save(doc: ArchiveDoc, picked: Uri?, removeFile: Boolean, done: () -> Unit) {
        viewModelScope.launch {
            var d = doc
            if (picked != null) {
                val name = displayName(picked)
                val safe = name.replace(Regex("[^\\p{L}\\p{N}._-]"), "_")
                val dest = File(dir, "${System.currentTimeMillis()}_$safe")
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(picked)?.use { i ->
                        dest.outputStream().use { o -> i.copyTo(o) }
                    }
                    doc.filePath?.let { File(it).delete() }
                }
                d = d.copy(fileName = name, filePath = dest.absolutePath)
            } else if (removeFile) {
                withContext(Dispatchers.IO) { doc.filePath?.let { File(it).delete() } }
                d = d.copy(fileName = null, filePath = null)
            }
            dao.upsert(d)
            done()
        }
    }

    fun delete(doc: ArchiveDoc, done: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { doc.filePath?.let { File(it).delete() } }
            dao.delete(doc)
            done()
        }
    }

    private fun displayName(uri: Uri): String =
        getApplication<Application>().contentResolver
            .query(uri, null, null, null, null)?.use { c ->
                val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (c.moveToFirst() && i >= 0) c.getString(i) else null
            } ?: "dosya"
}
