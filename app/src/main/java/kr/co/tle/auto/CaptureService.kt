package kr.co.tle.auto
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean

class CaptureService : Service() {
    companion object {
        const val EXTRA_RESULT_CODE="result_code"
        const val EXTRA_RESULT_DATA="result_data"
        private const val CHANNEL_ID="tle_capture_status"
        private const val NOTIFICATION_ID=41
    }
    private var projection:MediaProjection?=null
    private var virtualDisplay:VirtualDisplay?=null
    private var reader:ImageReader?=null
    private var worker:HandlerThread?=null
    private val saved=AtomicBoolean(false)
    override fun onBind(intent:Intent?):IBinder?=null
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
        createChannel()
        startForeground(NOTIFICATION_ID,notification("캡처 준비 중"))
        val resultCode=intent?.getIntExtra(EXTRA_RESULT_CODE,0)?:0
        val resultData=if(Build.VERSION.SDK_INT>=33) intent?.getParcelableExtra(EXTRA_RESULT_DATA,Intent::class.java)
            else @Suppress("DEPRECATION") intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        if(resultData==null || resultCode==0) { stopSelf(); return START_NOT_STICKY }
        try {
            val manager=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection=manager.getMediaProjection(resultCode,resultData)
            projection?.registerCallback(object:MediaProjection.Callback(){ override fun onStop(){ stopSelf() } },Handler(mainLooper))
            worker=HandlerThread("tle-screen-capture").also{it.start()}
            Handler(worker!!.looper).postDelayed({ beginCapture() },5000)
        } catch(_:Exception) { stopSelf() }
        return START_NOT_STICKY
    }
    private fun beginCapture() {
        try {
            val metrics=DisplayMetrics()
            @Suppress("DEPRECATION")
            (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
            val width=metrics.widthPixels.coerceAtLeast(1); val height=metrics.heightPixels.coerceAtLeast(1)
            reader=ImageReader.newInstance(width,height,PixelFormat.RGBA_8888,2)
            reader?.setOnImageAvailableListener({ source ->
                if(!saved.compareAndSet(false,true)) { source.acquireLatestImage()?.close(); return@setOnImageAvailableListener }
                val frame=source.acquireLatestImage()
                if(frame==null) { saved.set(false); return@setOnImageAvailableListener }
                try {
                    val plane=frame.planes[0]; val buffer=plane.buffer
                    val pixelStride=plane.pixelStride; val rowStride=plane.rowStride
                    val padding=(rowStride-pixelStride*width)/pixelStride
                    val padded=Bitmap.createBitmap(width+padding,height,Bitmap.Config.ARGB_8888)
                    padded.copyPixelsFromBuffer(buffer)
                    val bitmap=Bitmap.createBitmap(padded,0,0,width,height); padded.recycle()
                    FileOutputStream(File(cacheDir,"tle_capture.jpg")).use { bitmap.compress(Bitmap.CompressFormat.JPEG,88,it) }
                    bitmap.recycle()
                    updateNotification("캡처 성공. 앱으로 돌아와 확인하세요.")
                } catch(_:Exception) { updateNotification("캡처 실패. 다시 시도해 주세요.") }
                finally { frame.close(); stopCapture() }
            },Handler(worker!!.looper))
            virtualDisplay=projection?.createVirtualDisplay("TLE-Test-Capture",width,height,metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader?.surface,null,Handler(worker!!.looper))
        } catch(_:Exception) { updateNotification("캡처를 시작하지 못했습니다."); stopCapture() }
    }
    private fun notification(message:String):Notification {
        val builder=if(Build.VERSION.SDK_INT>=26) Notification.Builder(this,CHANNEL_ID)
            else @Suppress("DEPRECATION") Notification.Builder(this)
        return builder.setContentTitle("TLE 화면 캡처 테스트").setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build()
    }
    private fun createChannel() {
        if(Build.VERSION.SDK_INT>=26) {
            val channel=NotificationChannel(CHANNEL_ID,"화면 캡처 상태",NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
    private fun updateNotification(message:String) {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID,notification(message))
    }
    private fun stopCapture() {
        virtualDisplay?.release(); virtualDisplay=null
        reader?.close(); reader=null
        projection?.stop(); projection=null
        worker?.quitSafely(); worker=null
        stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
    }
    override fun onDestroy() {
        virtualDisplay?.release(); reader?.close(); projection?.stop(); worker?.quitSafely()
        super.onDestroy()
    }
}