package kr.co.tle.auto

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 36)
            setBackgroundColor(Color.rgb(246, 248, 252))
        }
        content.addView(TextView(this).apply {
            text = "THE LAST ELEVATOR"
            textSize = 25f
            setTextColor(Color.rgb(24, 38, 60))
            gravity = Gravity.CENTER
        })
        content.addView(TextView(this).apply {
            text = "안전 모드"
            textSize = 21f
            setTextColor(Color.rgb(30, 110, 70))
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 22)
        })
        content.addView(TextView(this).apply {
            text = "이 버전은 권한을 요청하지 않는 안내용 앱입니다.\n\n• 화면 캡처를 하지 않습니다.\n• 접근성 서비스를 사용하지 않습니다.\n• 다른 앱 위에 표시하지 않습니다.\n• 자동 터치나 게임 조작을 하지 않습니다.\n• 인터넷 연결이나 계정 로그인을 사용하지 않습니다.\n\n게임은 직접 플레이해 주세요. 향후 기능을 추가할 때도 Android의 공식 권한과 사용자 동의 절차를 따릅니다.\n\n참고: 권한을 줄여도 Play 프로텍트의 경고가 반드시 사라지는 것은 아닙니다. 경고가 나타나면 설치하지 말고 보호 기능을 유지하세요."
            textSize = 17f
            setTextColor(Color.DKGRAY)
            setLineSpacing(8f, 1f)
        })
        setContentView(ScrollView(this).apply { addView(content) })
    }
}