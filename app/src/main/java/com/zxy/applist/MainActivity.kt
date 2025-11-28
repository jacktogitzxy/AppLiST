package com.zxy.applist

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.UserHandle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.net.NetworkInterface
import java.net.SocketException
import java.util.*
import kotlin.collections.ArrayList


class MainActivity : AppCompatActivity() {
    private lateinit var  launcherApps: LauncherApps
    private lateinit var recyclerView: RecyclerView
    private lateinit var launcherActivityInfoList: MutableList<LauncherActivityInfo>
    private lateinit var appsAdapter: AppsAdapter
    private lateinit var focusScaleUtils: FocusScaleUtils

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(R.layout.activity_main)
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        focusScaleUtils = FocusScaleUtils()
        launcherApps = this.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        launcherActivityInfoList = launcherApps.getActivityList(null, UserHandle.getUserHandleForUid(0))
        recyclerView = findViewById(R.id.rv_app_list);
        val layoutManager: LinearLayoutManager = GridLayoutManager(this, 6)
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.addItemDecoration(SpaceItemDecoration(20))
        checkList(launcherActivityInfoList)
        appsAdapter = AppsAdapter(this, apps,focusScaleUtils)
        recyclerView.adapter = appsAdapter
        val filter = IntentFilter()
        filter.addAction("android.intent.action.PACKAGE_ADDED")
        filter.addAction("android.intent.action.PACKAGE_REMOVED")
        filter.addDataScheme("package")

        this.registerReceiver(bootReceiver, filter)
    }

    override fun onStart() {
        super.onStart()

    }
    var bootReceiver=object :BroadcastReceiver(){
        override fun onReceive(p0: Context?, p1: Intent?) {
            if (p1!!.getAction().equals("android.intent.action.PACKAGE_ADDED") ||
                    p1!!.getAction().equals("android.intent.action.PACKAGE_REMOVED")) {
                updateAppList();
            }
        }

    }
    fun updateAppList() {
        val dataList = launcherApps.getActivityList(null, UserHandle.getUserHandleForUid(0))
        checkList(dataList)
        launcherActivityInfoList.clear()
        launcherActivityInfoList.addAll(apps)
        appsAdapter.update(apps)
        appsAdapter.notifyDataSetChanged()
    }

    override fun onDestroy() {
        unregisterReceiver(bootReceiver)
        super.onDestroy()
    }

    /*
    com.android.contacts/.activities.PeopleActivity
com.android.calendar/.AllInOneActivity
com.android.deskclock/.DeskClock
com.android.gallery3d/.app.GalleryActivity
com.android.gallery
com.android.music/.ArtistAlbumBrowserActivity
com.android.documentsui/.files.FilesActivity
com.android.quicksearchbox/.SearchActivity
com.hisilicon.miracast/.activity.SettingActivity
com.hisilicon.dlna.dmp/.HiDMPActivity
com.android.tv.quicksettings/.QuickSettings
org.chromium.webview_shell/.WebViewBrowserActivity
com.huawei.sinktester/.MainActivity
com.hisilicon.tvui
    */
    private  var apps: ArrayList<LauncherActivityInfo> = ArrayList<LauncherActivityInfo>()
    private fun checkList(list: MutableList<LauncherActivityInfo>){
        if(list.size<1){
            return
        }
        for (info: LauncherActivityInfo in list) {
            if (info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.fanghua.tech.tvloader"
                ) ||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.zxy.applist"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.contacts"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.calendar"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.deskclock"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.gallery3d"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.music"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.documentsui"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.quicksearchbox"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.hisilicon.miracast"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.hisilicon.dlna.dmp"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.android.tv.quicksettings"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "org.chromium.webview_shell"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.huawei.sinktester"
                )||
                info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals(
                    "com.hisilicon.tvui"
                )

            ) {

            }else{
                apps.add(info)
            }
           // if(info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM > 0){
           //
           // }
        }

    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if(keyCode==KeyEvent.KEYCODE_MENU){
            var intent = Intent(this@MainActivity,QRActivity::class.java)
            intent.putExtra("mac",getMacMoreThanM("wlan0"))
            startActivity(intent)
        }
        return super.onKeyDown(keyCode, event)
    }

    /**
     * android 6.0+获取wifi的mac地址
     * @return
     */
    fun getMacMoreThanM(net: String): String? {
        try {
            //获取本机器所有的网络接口
            val enumeration: Enumeration<*> =
                NetworkInterface.getNetworkInterfaces()
            while (enumeration.hasMoreElements()) {
                val networkInterface =
                    enumeration.nextElement() as NetworkInterface
                //获取硬件地址，一般是MAC
                val arrayOfByte = networkInterface.hardwareAddress
                if (arrayOfByte == null || arrayOfByte.size == 0) {
                    continue
                }
                val stringBuilder = StringBuilder()
                for (b in arrayOfByte) {
                    //格式化为：两位十六进制加冒号的格式，若是不足两位，补0
                    stringBuilder.append(
                        String.format(
                            "%02X:",
                            *arrayOf<Any>(java.lang.Byte.valueOf(b))
                        )
                    )
                }
                if (stringBuilder.length > 0) {
                    //删除后面多余的冒号
                    stringBuilder.deleteCharAt(stringBuilder.length - 1)
                }
                val str = stringBuilder.toString()
                // wlan0:无线网卡 eth0：以太网卡
                if (networkInterface.name == net) {
                    return str
                }
                if (networkInterface.name == net) {
                    return str
                }
            }
        } catch (socketException: SocketException) {
            socketException.printStackTrace()
            return null
        }
        return null
    }
}