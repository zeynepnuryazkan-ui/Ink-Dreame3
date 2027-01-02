package com.example.ui.gl

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class GlbModelEntry(
    val id: String,
    val displayName: String,
    val sourceLabel: String,
    val isBundled: Boolean
)

data class GlbModelRef(
    val isBundled: Boolean,
    val fileName: String
)

object GlbCharacterStorage {
    const val ASSET_DIR = "models"
    const val IMPORTED_DIR = "glb_models"
    const val MAX_GLB_BYTES = 45L * 1024L * 1024L
    const val PREFIX_ASSET = "asset:"
    const val PREFIX_IMPORTED = "imported:"

    // Binary glTF 2.0 magic header bytes: 'g' 'l' 'T' 'F' (0x46546C67 little-endian)
    private const val GLB_MAGIC = 0x46546C67

    fun isValidGlbHeader(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val bb = ByteBuffer.wrap(bytes, 0, 12).order(ByteOrder.LITTLE_ENDIAN)
        val magic = bb.int
        val version = bb.int
        val declaredLen = bb.int.toLong() and 0xFFFFFFFFL
        return magic == GLB_MAGIC && version == 2 && declaredLen >= 12L
    }

    fun sanitizeFileName(raw: String): String {
        val base = raw
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .substringBeforeLast('.')
            .lowercase()
            .replace(Regex("[^a-z0-9_-]"), "_")
            .trim('_')
            .take(40)
        return "${base.ifBlank { "karakter" }}.glb"
    }

    fun formatDisplayName(fileName: String): String {
        return fileName
            .removeSuffix(".glb")
            .removeSuffix(".GLB")
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .replaceFirstChar { it.uppercase() }
            .ifBlank { "3D Karakter" }
    }

    fun parseGlbModelRef(ref: String): GlbModelRef? {
        val trimmed = ref.trim()
        return when {
            trimmed.startsWith(PREFIX_ASSET) -> {
                val name = trimmed.removePrefix(PREFIX_ASSET)
                if (name.isBlank() || name.contains('/') || name.contains("..")) null
                else GlbModelRef(isBundled = true, fileName = name)
            }
            trimmed.startsWith(PREFIX_IMPORTED) -> {
                val name = trimmed.removePrefix(PREFIX_IMPORTED)
                if (name.isBlank() || name.contains('/') || name.contains("..")) null
                else GlbModelRef(isBundled = false, fileName = name)
            }
            else -> null
        }
    }

    fun listBundledGlbModels(context: Context): List<GlbModelEntry> {
        val files = runCatching { context.assets.list(ASSET_DIR).orEmpty() }.getOrDefault(emptyArray())
        return files
            .filter { it.endsWith(".glb", ignoreCase = true) }
            .sorted()
            .map { fileName ->
                GlbModelEntry(
                    id = "$PREFIX_ASSET$fileName",
                    displayName = formatDisplayName(fileName),
                    sourceLabel = "Uygulama İçi",
                    isBundled = true
                )
            }
    }

    fun listImportedGlbModels(context: Context): List<GlbModelEntry> {
        val dir = File(context.filesDir, IMPORTED_DIR)
        if (!dir.exists()) return emptyList()
        return dir.listFiles().orEmpty()
            .filter { it.isFile && it.name.endsWith(".glb", ignoreCase = true) }
            .sortedByDescending { it.lastModified() }
            .map { file ->
                GlbModelEntry(
                    id = "$PREFIX_IMPORTED${file.name}",
                    displayName = formatDisplayName(file.name),
                    sourceLabel = "İçe Aktarıldı",
                    isBundled = false
                )
            }
    }

    fun listAllGlbModels(context: Context): List<GlbModelEntry> {
        return listBundledGlbModels(context) + listImportedGlbModels(context)
    }

    fun importGlbFromUri(context: Context, uri: Uri): Result<GlbModelEntry> = runCatching {
        val rawName = queryDisplayName(context, uri) ?: "karakter_${System.currentTimeMillis() % 10000}.glb"
        val cleanName = sanitizeFileName(rawName)
        val dir = File(context.filesDir, IMPORTED_DIR).apply { mkdirs() }
        val target = uniqueTargetFile(dir, cleanName)
        val temp = File(dir, ".tmp_${System.currentTimeMillis()}.glb")

        try {
            var totalRead = 0L
            val header = ByteArray(12)
            var headerFilled = 0

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(temp).use { output ->
                    val chunk = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(chunk)
                        if (read <= 0) break
                        if (headerFilled < 12) {
                            val need = (12 - headerFilled).coerceAtMost(read)
                            System.arraycopy(chunk, 0, header, headerFilled, need)
                            headerFilled += need
                        }
                        totalRead += read
                        if (totalRead > MAX_GLB_BYTES) {
                            throw IllegalArgumentException("Dosya çok büyük (en fazla 45 MB .glb desteklenir).")
                        }
                        output.write(chunk, 0, read)
                    }
                }
            } ?: throw IllegalStateException("Dosya okunamadı.")

            if (headerFilled < 12 || !isValidGlbHeader(header)) {
                throw IllegalArgumentException("Geçerli bir glTF 2.0 (.glb) 3D model dosyası değil.")
            }

            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
        } catch (e: Throwable) {
            temp.delete()
            throw e
        }

        GlbModelEntry(
            id = "$PREFIX_IMPORTED${target.name}",
            displayName = formatDisplayName(target.name),
            sourceLabel = "İçe Aktarıldı",
            isBundled = false
        )
    }

    fun loadGlbDirectBuffer(context: Context, modelId: String): Result<ByteBuffer> = runCatching {
        val ref = parseGlbModelRef(modelId)
            ?: throw IllegalArgumentException("Geçersiz model referansı.")
        val bytes = if (ref.isBundled) {
            context.assets.open("$ASSET_DIR/${ref.fileName}").use { it.readBytes() }
        } else {
            val file = File(File(context.filesDir, IMPORTED_DIR), ref.fileName)
            if (!file.exists()) throw IllegalStateException("Kayıtlı .glb dosyası bulunamadı.")
            if (file.length() > MAX_GLB_BYTES) throw IllegalArgumentException("Model dosyası boyut sınırını aşıyor.")
            file.readBytes()
        }
        if (!isValidGlbHeader(bytes)) {
            throw IllegalArgumentException("Model başlığı geçersiz (.glb v2 bekleniyor).")
        }
        ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).apply {
            put(bytes)
            flip()
        }
    }

    fun deleteImportedGlb(context: Context, modelId: String): Boolean {
        val ref = parseGlbModelRef(modelId) ?: return false
        if (ref.isBundled) return false
        val file = File(File(context.filesDir, IMPORTED_DIR), ref.fileName)
        return file.exists() && file.delete()
    }

    private fun uniqueTargetFile(dir: File, cleanName: String): File {
        val candidate = File(dir, cleanName)
        if (!candidate.exists()) return candidate
        val stem = cleanName.removeSuffix(".glb")
        for (i in 2..99) {
            val next = File(dir, "${stem}_$i.glb")
            if (!next.exists()) return next
        }
        return File(dir, "${stem}_${System.currentTimeMillis() % 10000}.glb")
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull()
    }
}
