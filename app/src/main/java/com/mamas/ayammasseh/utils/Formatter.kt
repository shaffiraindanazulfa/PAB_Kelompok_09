package com.mamas.ayammasseh.utils

import com.mamas.ayammasseh.R
import java.text.NumberFormat
import java.util.Locale

object Formatter {

    fun rupiah(value: Double): String {
        val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp" + format.format(value)
    }

    fun orderStatus(status: String): String = when (status) {
        "menunggu_pembayaran" -> "Menunggu Pembayaran"
        "menunggu_verifikasi" -> "Menunggu Verifikasi"
        "diproses" -> "Diproses"
        "siap" -> "Siap Diambil/Diantar"
        "selesai" -> "Selesai"
        "dibatalkan" -> "Dibatalkan"
        else -> status
    }

    fun orderStatusColor(status: String): Int = when (status) {
        "menunggu_pembayaran", "menunggu_verifikasi" -> R.color.warning
        "selesai" -> R.color.success
        "dibatalkan" -> R.color.text_secondary
        else -> R.color.primary
    }

    fun paymentStatus(status: String): String = when (status) {
        "menunggu" -> "Menunggu dicek admin"
        "diterima" -> "Diterima"
        "ditolak" -> "Ditolak"
        else -> status
    }

    fun orderType(type: String): String =
        if (type == "antar") "Diantar" else "Ambil di warung"

    fun paymentMethod(method: String): String =
        if (method == "qris") "QRIS" else "Transfer Bank"
}
