package com.visionatom.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.visionatom.R

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 细节识别页面跳转
        findViewById<Button>(R.id.btnDetailRecognition).setOnClickListener {
            startActivity(Intent(this, DetailRecognitionActivity::class.java))
        }

        // 路径追踪页面跳转
        findViewById<Button>(R.id.btnPathTracking).setOnClickListener {
            startActivity(Intent(this, PathTrackingActivity::class.java))
        }

        // 图形规律归纳页面跳转
        findViewById<Button>(R.id.btnPatternRecognition).setOnClickListener {
            startActivity(Intent(this, PatternRecognitionActivity::class.java))
        }

        // 其他按钮跳转（暂留空，由角色B补充3D重构、自然交互页面）
    }
}