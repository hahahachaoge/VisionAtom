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
import kotlinx.android.synthetic.main.activity_path_tracking.*
import org.opencv.android.OpenCVLoader
import org.opencv.core.*
import org.opencv.imgproc.Imgproc

class PathTrackingActivity : AppCompatActivity() {
    private val REQUEST_PERMISSION = 1002
    private val REQUEST_SELECT_IMAGE = 401
    private val permissions = arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
    private val pathPoints = mutableListOf<Point>() // 路径点集合

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_path_tracking)

        if (!OpenCVLoader.initDebug()) {
            Toast.makeText(this, "OpenCV初始化失败", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (!PermissionUtils.checkPermission(this, permissions[0])) {
            PermissionUtils.requestPermissions(this, permissions, REQUEST_PERMISSION)
        }

        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, REQUEST_SELECT_IMAGE)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "需要存储权限", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SELECT_IMAGE && resultCode == RESULT_OK && data != null) {
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, data.data)
            val trackedBitmap = trackPath(bitmap)
            ivResult.setImageBitmap(trackedBitmap)
            tvResult.text = "路径追踪结果：\n路径点数量：${pathPoints.size}\n已识别交叉线路径"
        }
    }

    // 优化：基于轮廓检测的路径追踪
    private fun trackPath(bitmap: android.graphics.Bitmap): android.graphics.Bitmap {
        pathPoints.clear()
        val mat = OpenCVUtils.bitmapToMat(bitmap)
        val grayMat = OpenCVUtils.toGrayMat(mat)
        val binaryMat = Mat()

        // 二值化（突出路径）
        Imgproc.threshold(grayMat, binaryMat, 127.0, 255.0, Imgproc.THRESH_BINARY_INV)

        // 轮廓检测（提取主路径）
        val contours = mutableListOf<MatOfPoint>()
        val hierarchy = Mat()
        Imgproc.findContours(binaryMat, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)

        // 取面积最大的轮廓（主路径）
        if (contours.isNotEmpty()) {
            val maxContour = contours.maxByOrNull { Imgproc.contourArea(it) } ?: return bitmap
            val contourPoints = maxContour.toList()
            pathPoints.addAll(contourPoints.map { Point(it.x.toDouble(), it.y.toDouble()) })

            // 绘制追踪路径（红色）
            Imgproc.drawContours(mat, listOf(maxContour), -1, Scalar(255.0, 0.0, 0.0), 3)
        }

        val resultBitmap = OpenCVUtils.matToBitmap(mat)
        OpenCVUtils.releaseMat(mat, grayMat, binaryMat, hierarchy)
        return resultBitmap
    }
}