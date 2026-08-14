package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.db.AviatorRoundDao
import com.example.data.model.AviatorRound
import com.example.data.model.MultiplierCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class AviatorRepository(
    private val aviatorRoundDao: AviatorRoundDao,
    private val context: Context
) {
    val allRounds: Flow<List<AviatorRound>> = aviatorRoundDao.getAllRounds()
    val recentRounds: Flow<List<AviatorRound>> = aviatorRoundDao.getRecentRounds(100)
    val roundCount: Flow<Int> = aviatorRoundDao.getCount()

    suspend fun insertRound(round: AviatorRound): Long = withContext(Dispatchers.IO) {
        aviatorRoundDao.insertRound(round)
    }

    suspend fun insertRounds(rounds: List<AviatorRound>) = withContext(Dispatchers.IO) {
        aviatorRoundDao.insertRounds(rounds)
    }

    suspend fun deleteRound(id: Long) = withContext(Dispatchers.IO) {
        aviatorRoundDao.deleteRoundById(id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        aviatorRoundDao.clearAllRounds()
    }

    /**
     * Export all database rounds to a CSV file compatible with Microsoft Excel,
     * Google Sheets, and LibreOffice with UTF-8 BOM.
     */
    suspend fun exportToExcelCsv(rounds: List<AviatorRound>): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) {
            exportDir.mkdirs()
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val csvFile = File(exportDir, "RaviPredict_Aviator_History_$timestamp.csv")

        FileOutputStream(csvFile).use { fos ->
            // Write UTF-8 BOM so Excel opens with proper character encoding
            fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))

            OutputStreamWriter(fos, StandardCharsets.UTF_8).buffered().use { writer ->
                // Header row
                writer.append("ID;Tour_Nimero;Multiplier;Sokajy_Loko;Ora_Madagasikara;Daty_Madagasikara;Server_Seed;Client_Seed;SHA256_Hash;Latency_ms;Server_Node\n")

                // Rows
                for (round in rounds) {
                    val categoryColorDesc = when (round.category) {
                        MultiplierCategory.BLEU -> "Bleu (1.00x - 1.99x)"
                        MultiplierCategory.VIOLET -> "Violet (2.00x - 4.99x)"
                        MultiplierCategory.ROSE -> "Rose (5.00x - 49.99x)"
                        MultiplierCategory.VERT -> "Vert (50.00x+)"
                    }

                    val row = listOf(
                        round.id.toString(),
                        round.roundNumber.toString(),
                        String.format(Locale.US, "%.2fx", round.multiplier),
                        categoryColorDesc,
                        round.madagascarTime,
                        round.madagascarDate,
                        round.serverSeed,
                        round.clientSeed,
                        round.sha256Hash,
                        "${round.serverPingMs}ms",
                        round.serverCluster
                    ).joinToString(";") { "\"${it.replace("\"", "\"\"")}\"" }

                    writer.append(row).append("\n")
                }
                writer.flush()
            }
        }
        csvFile
    }

    /**
     * Create an Android sharing Intent to open/export the CSV in Excel or send via apps.
     */
    fun createShareIntent(csvFile: File): Intent {
        val authority = "${context.packageName}.fileprovider"
        val contentUri: Uri = FileProvider.getUriForFile(context, authority, csvFile)

        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, "RaviPredict Aviator Data Export (${csvFile.name})")
            putExtra(Intent.EXTRA_TEXT, "Eto ny antontan'isa sy tantaran'ny lalao Aviator avy amin'ny RaviPredict ho an'ny Excel/Sheets.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    companion object {
        private val madagascarTimeZone = TimeZone.getTimeZone("Indian/Antananarivo")

        fun getMadagascarTimeNow(): String {
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            sdf.timeZone = madagascarTimeZone
            return sdf.format(Date())
        }

        fun getMadagascarDateNow(): String {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.timeZone = madagascarTimeZone
            return sdf.format(Date())
        }

        fun getMadagascarFullDateTimeNow(): String {
            val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm:ss 'EAT'", Locale.FRENCH)
            sdf.timeZone = madagascarTimeZone
            return sdf.format(Date())
        }

        fun computeSha256(input: String): String {
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(input.toByteArray(StandardCharsets.UTF_8))
            return digest.fold("") { str, it -> str + "%02x".format(it) }
        }
    }
}
