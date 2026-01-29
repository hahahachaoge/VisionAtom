package com.visionatom

import org.junit.Test
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc
import com.visionatom.utils.OpenCVUtils
import com.visionatom.activity.PathTrackingActivity
import org.junit.Assert.assertTrue

class VisionTest {
    // 测试OpenCV格式转换
    @Test
    fun testBitmapMatConversion() {
        val bitmap = android.graphics.Bitmap.createBitmap(100, 100, android.graphics.Bitmap.Config.ARGB_8888)
        val mat = OpenCVUtils.bitmapToMat(bitmap)
        assertTrue(mat.width() == 100 && mat.height() == 100)
        OpenCVUtils.releaseMat(mat)
    }

    // 测试路径追踪算法（模拟路径Mat）
    @Test
    fun testTrackPath() {
        // 生成100x100的白色路径（黑色背景）
        val mat = Mat.ones(100, 100, CvType.CV_8UC1) * 0 // 黑色背景
        Imgproc.line(mat, org.opencv.core.Point(10.0, 10.0), org.opencv.core.Point(90.0, 90.0), org.opencv.core.Scalar(255.0), 3) // 白色路径

        val activity = PathTrackingActivity()
        activity.trackPath(android.graphics.Bitmap.createBitmap(100, 100, android.graphics.Bitmap.Config.ARGB_8888))
        assertTrue(activity.pathPoints.size > 0) // 路径点数量应大于0
    }

    // 测试图形边数计算
    @Test
    fun testShapeSides() {
        // 生成正方形轮廓
        val contour = org.opencv.core.MatOfPoint(
            org.opencv.core.Point(10.0, 10.0),
            org.opencv.core.Point(10.0, 90.0),
            org.opencv.core.Point(90.0, 90.0),
            org.opencv.core.Point(90.0, 10.0)
        )
        val activity = PatternRecognitionActivity()
        val sides = activity.getShapeSides(contour)
        assertTrue(sides == 4) // 正方形应识别为4边
    }
}