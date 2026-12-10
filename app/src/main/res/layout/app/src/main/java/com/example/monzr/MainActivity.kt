package com.example.monzr

import android.os.Bundle
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import com.example.monzr.databinding.ActivityMainBinding
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnScan.setOnClickListener {
            scanStorage()
        }
    }

    private fun scanStorage() {
        val rootDir: File = Environment.getExternalStorageDirectory()
        if (!rootDir.exists()) {
            binding.tvStatus.text = "تعذر الوصول إلى مساحة التخزين"
            return
        }

        val largeFilesCount = countLargeFiles(rootDir, thresholdBytes = 50L * 1024 * 1024)
        binding.tvStatus.text = "تم الفحص: وُجد $largeFilesCount ملف كبير (أكبر من 50 ميجابايت)"
    }

    private fun countLargeFiles(dir: File, thresholdBytes: Long): Int {
        var count = 0
        val files = dir.listFiles() ?: return 0
        for (file in files) {
            if (file.isDirectory) {
                count += countLargeFiles(file, thresholdBytes)
            } else if (file.length() >= thresholdBytes) {
                count++
            }
        }
        return count
    }
}
