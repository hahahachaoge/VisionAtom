package com.visionatom.utils

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc

object OpenCVUtils {
    // Bitmap转Mat
    fun bitmapToMat(bitmap: Bitmap): Mat {
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)
        return mat
    }

    // Mat转Bitmap
    fun matToBitmap(mat: Mat): Bitmap {
        val bitmap = Bitmap.createBitmap(mat.width(), mat.height(), Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(mat, bitmap)
        return bitmap
    }

    // 灰度化处理
    fun toGrayMat(mat: Mat): Mat {
        val grayMat = Mat()
        Imgproc.cvtColor(mat, grayMat, Imgproc.COLOR_BGRA2GRAY)
        return grayMat
    }

    // 释放Mat资源（避免内存泄漏）
    fun releaseMat(vararg mats: Mat) {
        mats.forEach { if (!it.isReleased) it.release() }
    }

    // 新增：图片压缩（限制最大尺寸为1080px，避免OOM）
    fun compressBitmap(bitmap: Bitmap, maxSize: Int = 1080): Bitmap {
        var width = bitmap.width
        var height = bitmap.height
        val scale = if (width > height) maxSize.toFloat() / width else maxSize.toFloat() / height
        if (scale < 1) {
            width = (width * scale).toInt()
            height = (height * scale).toInt()
            return Bitmap.createScaledBitmap(bitmap, width, height, true)
        }
        return bitmap
    }
}