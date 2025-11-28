package com.zxy.applist

import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView

class QRActivity : AppCompatActivity() {
    private lateinit var bmp:Bitmap
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_q_r)
        var mac = intent.getStringExtra("mac")
        Log.i("qrcode", "onCreate: mac="+mac)
        if(mac!=null) {
            bmp = CreateQRCode.CreateOneDCode(mac)
            if (bmp != null) {
                findViewById<ImageView>(R.id.qr_iv).setImageBitmap(bmp)
            }
            findViewById<TextView>(R.id.mc_tv).setText("MAC地址：" + mac)
        }
    }

    override fun onDestroy() {
        if(bmp!=null){
            bmp.recycle()
        }
        super.onDestroy()
    }
}