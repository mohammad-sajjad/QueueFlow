package com.portfolio.queueflow.data.checkin

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

interface BranchQrScanner {
    /** Returns null when the user dismisses the camera scanner. */
    suspend fun scan(): String?
}

class GoogleBranchQrScanner(context: Context) : BranchQrScanner {
    private val scanner by lazy {
        GmsBarcodeScanning.getClient(
            context,
            GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .enableAutoZoom()
                .build(),
        )
    }

    override suspend fun scan(): String? = suspendCancellableCoroutine { continuation ->
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                if (continuation.isActive) continuation.resume(barcode.rawValue)
            }
            .addOnCanceledListener {
                if (continuation.isActive) continuation.resume(null)
            }
            .addOnFailureListener { error ->
                if (continuation.isActive) continuation.resumeWithException(error)
            }
    }
}
