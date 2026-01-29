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
import kotlinx.android.synthetic.main.activity_pattern_recognition.*
import org.opencv.android.OpenCVLoader
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Scalar
import org.opencv.imgproc.Imgproc

class PatternRecognitionActivity : AppCompatActivity() {
    private val REQUEST_PERMISSION = 1003
    private val REQUEST_SELECT_IMAGE = 402
    private val permissions = arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pattern_recognition)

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
            ivResult.setImageBitmap(bitmap)

            // 分析图形规律
            val patternResult = analyzePattern(bitmap)
            tvResult.text = "图形规律分析结果：\n$patternResult"
        }
    }

    // 核心：图形规律分析（缩放、位置、形状）
    private fun analyzePattern(bitmap: android.graphics.Bitmap): String {
        val mat = OpenCVUtils.bitmapToMat(bitmap)
        val grayMat = OpenCVUtils.toGrayMat(mat)
        val binaryMat = Mat()
        Imgproc.threshold(grayMat, binaryMat, 127.0, 255.0, Imgproc.THRESH_BINARY_INV)

        // 提取图形轮廓
        val contours = mutableListOf<MatOfPoint>()
        val hierarchy = Mat()
        Imgproc.findContours(binaryMat, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)

        val result = StringBuilder()
        if (contours.size >= 2) {
            // 分析前两个图形的规律
            val contour1 = contours[0]
            val contour2 = contours[1]

            // 1. 缩放规律（面积比）
            val area1 = Imgproc.contourArea(contour1)
            val area2 = Imgproc.contourArea(contour2)
            val scaleRatio = area2 / area1
            result.append("1. 缩放规律：图形缩放比例为${String.format("%.2f", scaleRatio)}倍\n")

            // 2. 位置规律（ boundingRect 偏移）
            val rect1 = Imgproc.boundingRect(contour1)
            val rect2 = Imgproc.boundingRect(contour2)
            val dx = rect2.x - rect1.x
            val dy = rect2.y - rect1.y
            result.append("2. 位置规律：图形向右移动$dx 像素，向下移动$dy 像素\n")

            // 3. 形状规律（边数）
            val sides1 = getShapeSides(contour1)
            val sides2 = getShapeSides(contour2)
            if (sides1 == sides2) {
                result.append("3. 形状规律：图形边数一致（$sides1 边），形状未变化\n")
            } else {
                result.append("3. 形状规律：图形边数从$sides1 变为$sides2，形状发生变化\n")
            }

            // 绘制轮廓（区分两个图形）
            Imgproc.drawContours(mat, listOf(contour1), -1, Scalar(255.0, 0.0, 0.0), 3) // 蓝色
            Imgproc.drawContours(mat, listOf(contour2), -1, Scalar(0.0, 255.0, 0.0), 3) // 绿色
            ivResult.setImageBitmap(OpenCVUtils.matToBitmap(mat))
        } else {
            result.append("图片中图形数量不足（需至少2个），无法分析规律")
        }

        OpenCVUtils.releaseMat(mat, grayMat, binaryMat, hierarchy)
        return result.toString()
    }

    // 辅助：计算图形边数（判断形状）
    private fun getShapeSides(contour: MatOfPoint): Int {
        val contour2f = MatOfPoint2f(*contour.toArray())
        val approx = MatOfPoint2f()
        // 多边形逼近（精度：轮廓周长的2%）
        Imgproc.approxPolyDP(contour2f, approx, 0.02 * Imgproc.arcLength(contour2f, true), true)
        return approx.toList().size
    }
}