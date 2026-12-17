package com.example.ocr

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object OcrProcessor {

    private val latinRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val devanagariRecognizer by lazy {
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    }

    suspend fun extractTextFromUri(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val image = InputImage.fromFilePath(context, uri)
        extractFromInputImage(image)
    }

    suspend fun extractTextFromBitmap(bitmap: Bitmap): String = withContext(Dispatchers.Default) {
        val image = InputImage.fromBitmap(bitmap, 0)
        extractFromInputImage(image)
    }

    private suspend fun extractFromInputImage(image: InputImage): String {
        val latinText = runCatching { latinRecognizer.process(image).awaitResult().text.trim() }
            .getOrDefault("")
        val devanagariText = runCatching { devanagariRecognizer.process(image).awaitResult().text.trim() }
            .getOrDefault("")

        val hasDevanagariChars = devanagariText.any { it in '\u0900'..'\u097F' }
        return when {
            hasDevanagariChars && latinText.isNotBlank() -> {
                val devLines = devanagariText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val latinLines = latinText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                (devLines + latinLines).distinct().joinToString("\n")
            }
            hasDevanagariChars -> devanagariText
            latinText.isNotBlank() -> latinText
            else -> devanagariText
        }
    }

    private suspend fun Task<Text>.awaitResult(): Text = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exception ->
            if (cont.isActive) cont.resumeWithException(exception)
        }
    }
}
