package kr.co.tle.auto

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

/**
 * 테스트용 터치 서비스.
 * 아직 화면 인식/괴물 분류/자동 판단은 구현되어 있지 않습니다.
 * 실제 게임 버튼 위치를 확인한 뒤 사용자가 누르는 테스트 동작만 제공합니다.
 */
class GameControlService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { }
    override fun onInterrupt() { }

    fun tapForCalibration(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 60))
            .build()
        dispatchGesture(gesture, null, null)
    }
}
