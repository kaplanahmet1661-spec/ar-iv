package com.kurumsal.arsiv.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.kurumsal.arsiv.data.ArchiveDoc
import com.kurumsal.arsiv.data.CATEGORIES
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

private val fmt = SimpleDateFormat("dd.MM.yyyy", Locale("tr"))
fun fmtDate(ms: Long): String = fmt.format(Date(ms))

// ---------------- LIST ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    docs: List<ArchiveDoc>, total: Int,
    query: String, onQuery: (String) -> Unit,
    category: String, onCategory: (String) -> Unit,
    onOpen: (Long) -> Unit, onAdd: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(Modifier.background(Navy).statusBarsPadding().padding(16.dp)) {
                Text("Kurumsal Arşiv", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("$total kayıt • çevrimdışı", color = Gold, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query, onValueChange = onQuery, singleLine = true,
                    placeholder = { Text("Başlık, evrak no veya açıklama ara") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton({ onQuery("") }) { Icon(Icons.Default.Close, null) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd, containerColor = Gold, contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("Yeni Evrak") }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(category.isEmpty(), { onCategory("") }, label = { Text("Tümü") })
                CATEGORIES.forEach { c ->
                    FilterChip(category == c, { onCategory(if (category == c) "" else c) }, label = { Text(c) })
                }
            }
            if (docs.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FolderOpen, null, Modifier.size(56.dp), tint = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (total == 0) "Henüz evrak yok.\nYeni Evrak ile başlayın." else "Sonuç bulunamadı.",
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(docs, key = { it.id }) { d -> DocCard(d) { onOpen(d.id) } }
                }
            }
        }
    }
}

@Composable
private fun DocCard(d: ArchiveDoc, onClick: () -> Unit) {
    Card(
        onClick = onClick, shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp), modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                Alignment.Center
            ) { Icon(Icons.Default.Description, null, tint = Navy) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(d.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOf(d.refNo.ifBlank { null }, d.category, fmtDate(d.docDate)).filterNotNull().joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium, color = Color.Gray, maxLines = 1
                )
            }
            if (d.filePath != null) Icon(Icons.Default.AttachFile, null, tint = Gold)
        }
    }
}

// ---------------- DETAIL ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(doc: ArchiveDoc?, onBack: () -> Unit, onEdit: () -> Unit, onDelete: (ArchiveDoc) -> Unit) {
    val ctx = LocalContext.current
    var confirm by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Evrak Detayı") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    if (doc != null) {
                        IconButton(onEdit) { Icon(Icons.Default.Edit, null) }
                        IconButton({ confirm = true }) { Icon(Icons.Default.Delete, null) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy, titleContentColor = Color.White,
                    navigationIconContentColor = Color.White, actionIconContentColor = Color.White
                )
            )
        }
    ) { pad ->
        if (doc == null) return@Scaffold
        Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(doc.title, style = MaterialTheme.typography.titleLarge)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field("Evrak No", doc.refNo.ifBlank { "—" })
                    Field("Kategori", doc.category)
                    Field("Tarih", fmtDate(doc.docDate))
                    Field("Açıklama", doc.description.ifBlank { "—" })
                }
            }
            if (doc.filePath != null) {
                Button(
                    onClick = { openFile(ctx, doc) }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) {
                    Icon(Icons.Default.OpenInNew, null); Spacer(Modifier.width(8.dp))
                    Text(doc.fileName ?: "Eki aç", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    if (confirm && doc != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Evrak silinsin mi?") },
            text = { Text("Bu işlem geri alınamaz. Ek dosya da silinir.") },
            confirmButton = { TextButton({ confirm = false; onDelete(doc) }) { Text("Sil", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton({ confirm = false }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun Field(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun openFile(ctx: android.content.Context, d: ArchiveDoc) {
    val f = File(d.filePath ?: return)
    if (!f.exists()) { Toast.makeText(ctx, "Dosya bulunamadı", Toast.LENGTH_SHORT).show(); return }
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)
    val ext = f.extension.lowercase()
    val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    val i = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try { ctx.startActivity(i) } catch (e: ActivityNotFoundException) {
        Toast.makeText(ctx, "Bu dosyayı açacak uygulama yok", Toast.LENGTH_SHORT).show()
    }
}

// ---------------- EDIT ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(initial: ArchiveDoc?, onBack: () -> Unit, onSave: (ArchiveDoc, Uri?, Boolean) -> Unit) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var refNo by remember { mutableStateOf(initial?.refNo ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: CATEGORIES.first()) }
    var date by remember { mutableLongStateOf(initial?.docDate ?: System.currentTimeMillis()) }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var picked by remember { mutableStateOf<Uri?>(null) }
    var pickedName by remember { mutableStateOf<String?>(null) }
    var removeFile by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) { picked = u; pickedName = u.lastPathSegment?.substringAfterLast('/'); removeFile = false }
    }
    val existing = if (removeFile) null else initial?.fileName

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (initial == null) "Yeni Evrak" else "Evrağı Düzenle") },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy, titleContentColor = Color.White, navigationIconContentColor = Color.White
                )
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()).imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                title, { title = it; error = false }, label = { Text("Başlık *") }, isError = error,
                supportingText = { if (error) Text("Başlık zorunlu") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(refNo, { refNo = it }, label = { Text("Evrak No") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Kategori", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.forEach { c -> FilterChip(category == c, { category = c }, label = { Text(c) }) }
            }
            OutlinedButton({ showDate = true }, Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CalendarMonth, null); Spacer(Modifier.width(8.dp)); Text("Tarih: ${fmtDate(date)}")
            }
            OutlinedTextField(desc, { desc = it }, label = { Text("Açıklama") }, minLines = 3, modifier = Modifier.fillMaxWidth())

            OutlinedButton({ launcher.launch(arrayOf("*/*")) }, Modifier.fillMaxWidth()) {
                Icon(Icons.Default.AttachFile, null); Spacer(Modifier.width(8.dp))
                Text(if (picked != null) "Seçildi: ${pickedName ?: "dosya"}" else existing ?: "Dosya ekle (PDF, resim, vb.)",
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (picked != null || existing != null) {
                TextButton({ picked = null; removeFile = true }) { Text("Eki kaldır", color = MaterialTheme.colorScheme.error) }
            }

            Button(
                onClick = {
                    if (title.isBlank()) { error = true; return@Button }
                    val base = initial ?: ArchiveDoc(title = "", refNo = "", category = category, docDate = date, description = "")
                    onSave(base.copy(title = title.trim(), refNo = refNo.trim(), category = category, docDate = date, description = desc.trim()),
                        picked, removeFile)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Kaydet") }
        }
    }

    if (showDate) {
        val st = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = { TextButton({ st.selectedDateMillis?.let { date = it }; showDate = false }) { Text("Tamam") } },
            dismissButton = { TextButton({ showDate = false }) { Text("İptal") } }
        ) { DatePicker(st) }
    }
}
