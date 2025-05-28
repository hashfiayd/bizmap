package com.example.se.util

import android.view.View
import android.widget.ProgressBar
import androidx.core.view.isVisible
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Utility class untuk menangani loading state saat menjalankan operasi asinkron
 */
object LoadingUtil {

    /**
     * Menjalankan operasi dengan menampilkan loading
     *
     * @param progressBar ProgressBar yang akan ditampilkan selama loading
     * @param contentView View yang akan disembunyikan selama loading (opsional)
     * @param block Lambda yang berisi operasi yang akan dijalankan
     * @param onSuccess Lambda yang dijalankan jika operasi berhasil (opsional)
     * @param onError Lambda yang dijalankan jika operasi gagal (opsional)
     */
    fun <T> executeWithLoading(
        progressBar: ProgressBar,
        contentView: View? = null,
        scope: CoroutineScope,
        block: suspend () -> T,
        onSuccess: ((T) -> Unit)? = null,
        onError: ((Exception) -> Unit)? = null
    ) {
        // Tampilkan loading dan sembunyikan konten
        showLoading(progressBar, contentView)

        // Jalankan operasi di background
        scope.launch(Dispatchers.IO) {
            try {
                val result = block()

                // Pindah ke main thread untuk update UI
                withContext(Dispatchers.Main) {
                    // Sembunyikan loading dan tampilkan kembali konten
                    hideLoading(progressBar, contentView)
                    onSuccess?.invoke(result)
                }
            } catch (e: Exception) {
                // Pindah ke main thread untuk update UI
                withContext(Dispatchers.Main) {
                    // Sembunyikan loading dan tampilkan kembali konten
                    hideLoading(progressBar, contentView)
                    onError?.invoke(e)
                }
            }
        }
    }

    /**
     * Menampilkan loading dan menyembunyikan konten
     */
    fun showLoading(progressBar: ProgressBar, contentView: View? = null) {
        progressBar.visibility = View.VISIBLE
        contentView?.visibility = View.INVISIBLE
    }

    /**
     * Menyembunyikan loading dan menampilkan konten
     */
    fun hideLoading(progressBar: ProgressBar, contentView: View? = null) {
        progressBar.visibility = View.GONE
        contentView?.visibility = View.VISIBLE
    }

    /**
     * Toggle loading state dengan animasi fade
     */
    fun toggleLoading(progressBar: View, contentView: View, isLoading: Boolean) {
        if (isLoading) {
            if (!progressBar.isVisible) {
                progressBar.alpha = 0f
                progressBar.visibility = View.VISIBLE
                progressBar.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start()
            }

            if (contentView.isVisible) {
                contentView.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction {
                        contentView.visibility = View.INVISIBLE
                    }
                    .start()
            }
        } else {
            if (progressBar.isVisible) {
                progressBar.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction {
                        progressBar.visibility = View.GONE
                    }
                    .start()
            }

            if (!contentView.isVisible) {
                contentView.alpha = 0f
                contentView.visibility = View.VISIBLE
                contentView.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start()
            }
        }
    }
}