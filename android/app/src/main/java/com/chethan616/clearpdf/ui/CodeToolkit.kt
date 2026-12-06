package com.chethan616.clearpdf.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.chethan616.clearpdf.R
import com.chethan616.clearpdf.ui.desk.ScreenHeader
import com.chethan616.clearpdf.ui.glass.GlassDialog
import com.chethan616.clearpdf.ui.theme.ClearType
import com.chethan616.clearpdf.ui.theme.clear
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

private fun savedCodes(context: Context): List<String> {
    val entries = JSONArray(context.getSharedPreferences("code_history", 0).getString("items", "[]"))
    return List(entries.length()) { entries.getString(it) }
}

private fun writeCodes(context: Context, values: List<String>) {
    context.getSharedPreferences("code_history", 0).edit().putString("items", JSONArray(values).toString()).apply()
}

@Composable
internal fun rememberCodeScanner(qrOnly: Boolean): () -> Unit {
    val context = LocalContext.current
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    val scanner = rememberLauncherForActivityResult(ScanContract()) { result = it.contents }
    val prompt = stringResource(if (qrOnly) R.string.qr_scan_prompt else R.string.code_scan)
    result?.let { value ->
        val clipboard = LocalClipboardManager.current
        GlassDialog(onDismiss = { result = null }, title = stringResource(R.string.code_result),
            confirm = stringResource(R.string.code_keep), onConfirm = {
                writeCodes(context, listOf(value) + savedCodes(context).filterNot { it == value })
                result = null
            }, dismiss = stringResource(R.string.code_skip)) {
            remember(value) { com.chethan616.clearpdf.ui.home.scannedWebLink(value) }?.let { url ->
                TextButton(onClick = {
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url).normalizeScheme()))
                    } catch (_: android.content.ActivityNotFoundException) {
                        android.widget.Toast.makeText(context, R.string.main_error_not_allowed, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }) { Text(stringResource(R.string.sheet_open_link)) }
            }
            SelectionContainer { Text(value, color = clear.ink, style = ClearType.Body) }
            TextButton(onClick = { clipboard.setText(AnnotatedString(value)) }) { Text(stringResource(R.string.viewer_copy_text)) }
        }
    }
    return {
        val options = ScanOptions().setPrompt(prompt).setBeepEnabled(false).setOrientationLocked(false)
        if (qrOnly) options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        scanner.launch(options)
    }
}

@Composable
private fun Choices(labels: List<String>, selected: Int, onPick: (Int) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEachIndexed { i, label -> FilterChip(selected == i, { onPick(i) }, { Text(label) }) }
    }
}

@Composable
private fun HexField(value: String, label: Int, enabled: Boolean, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(value, { raw ->
        val hex = raw.removePrefix("#").uppercase(java.util.Locale.ROOT)
        if (hex.length <= 6 && hex.all { it in '0'..'9' || it in 'A'..'F' }) onChange(hex)
    }, modifier = modifier, enabled = enabled, singleLine = true,
        prefix = { Text("#") }, label = { Text(stringResource(label)) })
}

@Composable
internal fun CodeToolkit(vm: AppViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var kind by rememberSaveable { mutableStateOf(CodeKind.QR) }
    var value by rememberSaveable { mutableStateOf("") }
    var foreground by rememberSaveable { mutableStateOf("151515") }
    var background by rememberSaveable { mutableStateOf("FFFFFF") }
    var size by rememberSaveable { mutableIntStateOf(1) }
    var logo by rememberSaveable { mutableStateOf<String?>(null) }
    var page by rememberSaveable { mutableStateOf("1") }
    var output by rememberSaveable { mutableStateOf<String?>(null) }
    var working by remember { mutableStateOf(false) }
    var art by remember(value, kind, foreground, background, size, logo) { mutableStateOf<Bitmap?>(null) }
    var invalid by remember(value, kind, foreground, background, size, logo) { mutableStateOf(false) }
    val sizes = listOf(512, 1024, 1536)
    val inks = listOf("151515", "173E80", "12583D")
    val scan = rememberCodeScanner(false)
    val pickLogo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { if (it != null) logo = it.toString() }

    fun task(block: suspend () -> Unit) {
        working = true
        scope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { vm.tell(e.localizedMessage ?: context.getString(R.string.files_error_generic)) }
            finally { working = false }
        }
    }
    fun save(uri: Uri?) {
        val file = output?.let(::File) ?: return
        output = null
        if (uri == null) { file.delete(); return }
        task {
            try {
                withContext(Dispatchers.IO) {
                    requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { dest ->
                        file.inputStream().use { it.copyTo(dest) }
                    }
                }
                vm.tell(context.getString(R.string.code_saved))
            } finally { file.delete() }
        }
    }
    val png = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png"), ::save)
    val pdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf"), ::save)
    var pdfStamp by rememberSaveable { mutableStateOf<String?>(null) }
    val sourcePdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val stamp = pdfStamp?.let(::File)
        pdfStamp = null
        if (stamp != null && uri != null) task {
            try {
                val bitmap = withContext(Dispatchers.IO) { requireNotNull(android.graphics.BitmapFactory.decodeFile(stamp.path)) }
                output = vm.codePdf(uri, page.toInt(), bitmap).path
                pdf.launch("kyube-code.pdf")
            } finally { stamp.delete() }
        } else stamp?.delete()
    }
    suspend fun stage(bitmap: Bitmap): File = withContext(Dispatchers.IO) {
        val file = File.createTempFile("code-", ".png", context.cacheDir)
        try {
            file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            file
        } catch (e: Exception) { file.delete(); throw e }
    }
    val close = { vm.toolScreen = null }
    BackHandler { if (!working) close() }
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState())
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader(null, stringResource(R.string.code_title), onBack = { if (!working) close() })
        Choices(listOf(stringResource(R.string.common_create), stringResource(R.string.common_tool_scan),
            stringResource(R.string.code_history)), tab) { if (!working) tab = it }
        when (tab) {
            1 -> Button(onClick = scan) { Text(stringResource(R.string.code_scan)) }
            2 -> {
                var history by remember { mutableStateOf(savedCodes(context)) }
                if (history.isEmpty()) Text(stringResource(R.string.code_empty), color = clear.inkSoft)
                for (entry in history) {
                    SelectionContainer { Text(entry, color = clear.ink) }
                    TextButton(onClick = { history = history - entry; writeCodes(context, history) }) {
                        Text(stringResource(R.string.common_delete))
                    }
                }
            }
            else -> {
                Choices(CodeKind.entries.map { it.label }, kind.ordinal) { if (!working) kind = CodeKind.entries[it] }
                OutlinedTextField(value, { if (it.length <= 4096) value = it }, Modifier.fillMaxWidth(), enabled = !working,
                    label = { Text(if (kind == CodeKind.Ean13) "EAN-13" else stringResource(R.string.code_content)) })
                Text(stringResource(R.string.viewer_colour), color = clear.ink, style = ClearType.BodyStrong)
                Choices(listOf(stringResource(R.string.prefs_color_black), stringResource(R.string.prefs_color_blue),
                    stringResource(R.string.prefs_color_green)), inks.indexOf(foreground)) { if (!working) foreground = inks[it] }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HexField(foreground, R.string.code_ink, !working, Modifier.weight(1f)) { foreground = it }
                    HexField(background, R.string.code_paper, !working, Modifier.weight(1f)) { background = it }
                }
                Text(stringResource(R.string.info_size), color = clear.ink, style = ClearType.BodyStrong)
                Choices(sizes.map { "$it px" }, size) { if (!working) size = it }
                Row {
                    TextButton({ pickLogo.launch(arrayOf("image/*")) }, enabled = !working) { Text(stringResource(R.string.code_logo)) }
                    if (logo != null) TextButton({ logo = null }, enabled = !working) { Text(stringResource(R.string.sign_remove)) }
                }
                Button(onClick = {
                    task {
                        val selectedLogo = logo
                        art = withContext(Dispatchers.Default) {
                            val mark = selectedLogo?.let {
                                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, Uri.parse(it))) { decoder, info, _ ->
                                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                                    decoder.setTargetSampleSize(maxOf(1, maxOf(info.size.width, info.size.height) / 256))
                                }
                            }
                            try { codeArtwork(value, kind, android.graphics.Color.parseColor("#$foreground"), android.graphics.Color.parseColor("#$background"), sizes[size], mark) }
                            catch (_: IllegalArgumentException) { null }
                            catch (_: com.google.zxing.ReaderException) { null }
                            catch (_: com.google.zxing.WriterException) { null }
                        }
                        invalid = art == null
                    }
                }, enabled = !working && value.isNotBlank() && foreground.length == 6 && background.length == 6) { Text(stringResource(R.string.common_create)) }
                if (invalid) Text(stringResource(R.string.code_invalid), color = clear.ink)
                art?.let { bitmap ->
                    Image(bitmap.asImageBitmap(), stringResource(R.string.code_title),
                        Modifier.fillMaxWidth().heightIn(max = 260.dp).aspectRatio(bitmap.width.toFloat() / bitmap.height))
                    Button(onClick = { task { output = stage(bitmap).path; png.launch("kyube-code.png") } }, enabled = !working) {
                        Text(stringResource(R.string.code_png))
                    }
                    OutlinedTextField(page, { page = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.viewer_enter_page_number)) },
                        singleLine = true, enabled = !working, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                    Text(stringResource(R.string.code_pdf_hint), color = clear.inkSoft)
                    OutlinedButton(onClick = { task { pdfStamp = stage(bitmap).path; sourcePdf.launch(arrayOf("application/pdf")) } },
                        enabled = !working && (page.toIntOrNull() ?: 0) > 0) { Text(stringResource(R.string.code_pdf)) }
                }
            }
        }
        if (working) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}
