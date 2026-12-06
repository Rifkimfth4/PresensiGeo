package com.rifki.presensigeo.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.rifki.presensigeo.data.local.AttendanceEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    fun exportAndShare(context: Context, attendances: List<AttendanceEntity>) {
        if (attendances.isEmpty()) {
            Toast.makeText(context, "Belum ada data presensi untuk diekspor.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val exportDir = File(context.cacheDir, "exports").apply {
                if (!exists()) mkdirs()
            }

            val fileTimestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val csvFile = File(exportDir, "Riwayat_PresensiGeo_$fileTimestamp.csv")

            val rowDateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale("id", "ID"))

            csvFile.bufferedWriter(Charsets.UTF_8).use { writer ->
                // UTF-8 BOM agar Microsoft Excel otomatis mendeteksi encoding UTF-8 dengan rapi
                writer.write("\uFEFF")

                // Header Kolom Excel
                writer.write("No,UUID,Nama Lengkap,Tipe Presensi,Waktu Presensi,Latitude,Longitude,Jarak (Meter),Status Sinkronisasi\n")

                attendances.forEachIndexed { index, item ->
                    val waktu = rowDateFormatter.format(Date(item.recordedAt))
                    val statusSync = if (item.isSynced) "Tersinkron" else "Antrean Offline"
                    val jarak = String.format(Locale.US, "%.1f", item.distanceMeters)

                    val row = listOf(
                        (index + 1).toString(),
                        escapeCsv(item.clientUuid),
                        escapeCsv(item.employeeName),
                        escapeCsv(item.attendanceType),
                        escapeCsv(waktu),
                        item.latitude.toString(),
                        item.longitude.toString(),
                        jarak,
                        escapeCsv(statusSync)
                    ).joinToString(",")

                    writer.write("$row\n")
                }
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Riwayat PresensiGeo")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Buka atau Bagikan Laporan Excel (.csv)")
            context.startActivity(chooser)

        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Gagal mengekspor data: ${e.localizedMessage ?: "Error tidak diketahui"}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}