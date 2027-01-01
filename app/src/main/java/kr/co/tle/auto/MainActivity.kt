package kr.co.tle.auto
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.graphics.BitmapFactory
import android.graphics.Color
import java.io.File

class MainActivity : Activity() {
    private val captureRequest = 4107
    private lateinit var status: TextView
    private lateinit var preview: ImageView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,24,24,24); setBackgroundColor(Color.rgb(246,248,252)) }
        root.addView(TextView(this).apply { text="THE LAST ELEVATOR\n화면 캡처 테스트"; textSize=25f; setTextColor(Color.rgb(24,38,60)); gravity=Gravity.CENTER })
        status=TextView(this).apply { text="상태: 대기 중\n\n접근성 서비스와 다른 앱 조작 권한을 사용하지 않습니다."; textSize=16f; setTextColor(Color.DKGRAY); setPadding(0,22,0,18) }
        root.addView(status)
        root.addView(Button(this).apply { text="화면 캡처 테스트 시작"; setOnClickListener {
            val manager=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            startActivityForResult(manager.createScreenCaptureIntent(),captureRequest)
        }})
        root.addView(Button(this).apply { text="마지막 캡처 화면 보기"; setOnClickListener { showLastCapture() }})
        preview=ImageView(this).apply { adjustViewBounds=true; scaleType=ImageView.ScaleType.FIT_CENTER; setBackgroundColor(Color.rgb(225,230,238)) }
        root.addView(preview,LinearLayout.LayoutParams(-1,0,1f))
        root.addView(TextView(this).apply {
            text="\n사용 방법\n1. 캡처 시작을 누르고 Android 시스템 창에서 허용합니다.\n2. 허용 후 5초 안에 홈 화면으로 나가 The Last Elevator를 엽니다.\n3. 캡처 후 이 앱으로 돌아와 마지막 캡처 화면 보기를 누릅니다.\n\n현재 버전은 화면 캡처 연결만 시험합니다. 사람/귀신 판별과 자동 문 닫기는 구현되지 않았으며 게임을 조작하지 않습니다. 캡처는 앱 내부 저장소에만 보관됩니다."
            textSize=14f; setTextColor(Color.DKGRAY)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }
    @Deprecated("Deprecated API retained for compatibility")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==captureRequest) {
            if(resultCode==RESULT_OK && data!=null) {
                val service=Intent(this,CaptureService::class.java).apply {
                    putExtra(CaptureService.EXTRA_RESULT_CODE,resultCode); putExtra(CaptureService.EXTRA_RESULT_DATA,data)
                }
                startForegroundService(service)
                status.text="상태: 캡처 준비 중\n5초 안에 게임을 열어 주세요."
                Toast.makeText(this,"5초 안에 게임을 열어 주세요.",Toast.LENGTH_LONG).show()
            } else status.text="상태: 캡처 권한이 취소되었습니다."
        }
    }
    private fun showLastCapture() {
        val file=File(cacheDir,"tle_capture.jpg")
        if(!file.exists()) { status.text="저장된 캡처가 없습니다. 먼저 캡처 테스트를 실행해 주세요."; return }
        val bitmap=BitmapFactory.decodeFile(file.absolutePath)
        if(bitmap==null) status.text="캡처 파일을 읽지 못했습니다."
        else { preview.setImageBitmap(bitmap); status.text="상태: 캡처 성공 (${bitmap.width} × ${bitmap.height})" }
    }
}