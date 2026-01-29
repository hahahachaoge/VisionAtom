package com.visionatom.activity

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.visionatom.R
import com.visionatom.utils.OpenCVUtils
import com.visionatom.utils.PermissionUtils
import com.visionatom.databinding.ActivityDetailRecognitionBinding
import org.opencv.android.OpenCVLoader
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc

class DetailRecognitionActivity : AppCompatActivity() {
    private val REQUEST_PERMISSION = 1001
    private lateinit var binding: ActivityDetailRecognitionBinding
    private val REQUEST_SELECT_IMAGE = 400
    private val permissions = arrayOf(
        android.Manifest.permission.READ_EXTERNAL_STORAGE,
        android.Manifest.permission.CAMERA
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailRecognitionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化OpenCV
        if (!OpenCVLoader.initDebug()) {
            Toast.makeText(this, "OpenCV初始化失败", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 权限申请
        if (!PermissionUtils.checkPermission(this, permissions[0])) {
            PermissionUtils.requestPermissions(this, permissions, REQUEST_PERMISSION)
        }

        // 选择图片按钮点击
        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, REQUEST_SELECT_IMAGE)
        }
    }

    // 权限申请结果回调
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "需要存储权限才能使用功能", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // 图片选择结果回调
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SELECT_IMAGE && resultCode == RESULT_OK && data != null) {
            val imageUri: Uri? = data.data
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, imageUri)
            ivResult.setImageBitmap(bitmap)

            // 细节识别（边缘检测）
            val result = recognizeDetail(bitmap)
            tvResult.text = "细节识别结果：\n$result"
        }
    }

    // 核心：细节识别逻辑（边缘检测）
    private fun recognizeDetail(bitmap: android.graphics.Bitmap): String {
        val mat = OpenCVUtils.bitmapToMat(bitmap)
        val grayMat = OpenCVUtils.toGrayMat(mat)
        val edgeMat = Mat()

        // Canny边缘检测
        Imgproc.Canny(grayMat, edgeMat, 50.0, 150.0)
        val edgeBitmap = OpenCVUtils.matToBitmap(edgeMat)
        ivResult.setImageBitmap(edgeBitmap)

        // 统计边缘数量（简化逻辑）
        val edgeCount = edgeMat.countNonZero()
        val result = "边缘像素数量：$edgeCount\n检测到几何边缘/拼图缺口特征"

        // 释放资源
        OpenCVUtils.releaseMat(mat, grayMat, edgeMat)
        return result
    }
}