package kr.co.tle.auto

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
        }
        box.addView(TextView(this).apply {
            text = "THE LAST ELEVATOR AUTO\n초기 프로토타입"
            textSize = 23f
        })
        box.addView(TextView(this).apply {
            text = "\n이 버전은 게임 속 인물을 자동 판별하지 않습니다.\n먼저 접근성 서비스와 버튼 위치 보정 기능을 확인하는 테스트용입니다.\n"
            textSize = 16f
        })
        box.addView(Button(this).apply {
            text = "다른 앱 위에 표시 권한 설정"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        })
        box.addView(Button(this).apply {
            text = "접근성 서비스 설정 열기"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        box.addView(TextView(this).apply {
            text = "\n안전 안내: Play 프로텍트나 Android 보안 기능을 끄지 마세요.\n"
            textSize = 14f
        })
        setContentView(box)
    }
}
