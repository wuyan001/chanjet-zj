package com.lans.sorting

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.PopupWindow
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.afollestad.materialdialogs.MaterialDialog
import com.alibaba.fastjson.JSON
import com.lans.sorting.activity.HomeActivity
import com.lans.sorting.base.mvi.BaseMviActivity
import com.lans.sorting.base.updateversion.UpdateCallBack
import com.lans.sorting.base.updateversion.UpdateInteractor
import com.lans.sorting.base.updateversion.UpdateNetUtils
import com.lans.sorting.bean.UserBean
import com.lans.sorting.config.KEY_BASEURL_TYPE
import com.lans.sorting.config.KEY_USERBEAN
import com.lans.sorting.config.VersionInfo
import com.lans.sorting.config.baseUrl_enterprise
import com.lans.sorting.config.baseUrl_self
import com.lans.sorting.config.baseUrl_test
import com.lans.sorting.config.current_base_url
import com.lans.sorting.config.filename_backup_txt
import com.lans.sorting.databinding.ActivityLogin2Binding
import com.lans.sorting.databinding.ActivityLoginBinding
import com.lans.sorting.utils.DensityUtils
import com.lans.sorting.utils.LogsFileUtils
import com.lans.sorting.utils.PrefUtils
import com.lans.sorting.utils.T
import com.lans.sorting.viewmodel.LoginViewmodel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.system.exitProcess


@AndroidEntryPoint
class LoginActivity :
    BaseMviActivity<LoginViewmodel, ActivityLogin2Binding>(R.layout.activity_login2), UpdateCallBack {
    private lateinit var mPop: PopupWindow
    private lateinit var mTv_Desc: TextView
    private lateinit var mTv_progress: TextView
    private lateinit var mTv_title: TextView
    private lateinit var mPb: ProgressBar
    private var mUpdateNetUtils: UpdateNetUtils? = null
    var time = -1L

    // AI需要使用读写权限
    private val permissions = arrayOf(
        Manifest.permission.ACCESS_NETWORK_STATE,
        Manifest.permission.ACCESS_NETWORK_STATE,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE)
    @RequiresApi(Build.VERSION_CODES.O)
    override fun initView() {
        disToolbar()
        window.statusBarColor = ContextCompat.getColor(this, R.color.light_blue_dark)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        listenerBackpress()
        val userinfo = PrefUtils.getInstance().getString(KEY_USERBEAN, "")
        if (!TextUtils.isEmpty(userinfo)) {
            val bean = JSON.parseObject(userinfo, UserBean::class.java)
            vm.account.update { bean.username }
            vm.password.update { bean.password }
        }

        if (current_base_url == baseUrl_self){
            binding.tvCompany.text= "企业自建应用"
        }else if (current_base_url == baseUrl_enterprise){
            binding.tvCompany.text= "应用商店应用"
        }else if (current_base_url == baseUrl_test){
            binding.tvCompany.text= "本地测试应用"
        }
        val versionName =  UpdateInteractor.getVersionName()
        binding.tvVersion.text="版本: $versionName"

//        binding.btnLogin.setOnClickListener { v->
//            vm.login(v)
//        }


        initpop()
        mUpdateNetUtils = UpdateNetUtils.getInstance(this)
        initRequestPermissions()


    }

    private fun initRequestPermissions() {
        //安装app权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!packageManager.canRequestPackageInstalls()) {
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, 100);
            }else{
                mUpdateNetUtils!!.checkVersion()
            }
        }
        //读写权限--以android10区分
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.R){
            if (  Environment.isExternalStorageManager()){ //Manifest.permission.MANAGE_EXTERNAL_STOREAGE
                Log.i("lsg","Android11 以上,拥有读写外部存储权限")
            }else{
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                startActivity(intent)
            }
        }
        requestPermissions(permissions,100)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100){
               if (resultCode == RESULT_OK){
                   mUpdateNetUtils!!.checkVersion()
               }
        }
    }
    override fun initObserver() {
        lifecycleScope.launch {
            stateFlowHandle(vm.uiStateFlow) {
                when (it) {
                    is LoginViewmodel.UserState.LoginSucc -> {
                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                        finish()
                    }
                }
            }
        }
    }

    private fun listenerBackpress() {

        binding.btnLogin.setOnLongClickListener {
            var url_type = 1 //1:企业自建应用  2:应用商店应用
            //进行切换url
            if (current_base_url == baseUrl_self){
                current_base_url = baseUrl_enterprise
                binding.tvCompany.text= "应用商店应用"
                url_type = 2
            }else if (current_base_url == baseUrl_enterprise){
                current_base_url = baseUrl_test
                binding.tvCompany.text= "本地测试应用"
                url_type = 3
            }else if (current_base_url == baseUrl_test){
                current_base_url = baseUrl_self
                binding.tvCompany.text= "企业自建应用"
                url_type = 1
            }
            //进行保存----1:企业自建应用  2:应用商店应用
            PrefUtils.getInstance().putInt(KEY_BASEURL_TYPE, url_type)
            T.showShort("请退出应用重新进入")
            return@setOnLongClickListener true
        }




        var onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val time_curr = System.currentTimeMillis()
                if (time_curr - time <= 2000) {
                    exitProcess(0)
                } else {
                    time = time_curr
                    T.showShort("再按一次,退出应用")
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
    }

    override fun initBiz() {
        lifecycleScope.launch(Dispatchers.IO) {
            val file_dir = getExternalFilesDir(null)
            val file_backup = File(file_dir, filename_backup_txt)
            if (!file_backup.exists()){
                file_backup.createNewFile()
                LogsFileUtils.appenText_io("创建备份文件")
            }
        }
    }
    private fun initpop() {
        val view = View.inflate(this, R.layout.pop_progress, null)
        mPb = view.findViewById<ProgressBar>(R.id.pb)
        mTv_title = view.findViewById<TextView>(R.id.tv_title)
        mTv_progress = view.findViewById<TextView>(R.id.tv_progress)
        mTv_Desc = view.findViewById<TextView>(R.id.tv_des)
        mPb.isIndeterminate = true
        mTv_title.text = "等待"
        mPop = PopupWindow(
            view,
            DensityUtils.getScreenSize(true)  - 60,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    override fun needUpdate(info: VersionInfo?) {
        showProgressPop(info!!.desc)
    }
    private fun showProgressPop(desc: String) {
        /**
         * popupwindow在oncreate中使用
         * 就会出现Unable to add window -- token null is not valid; is your activity running?
         */
        Handler(Looper.myLooper()!!).postDelayed({
            mPop.showAtLocation(window.decorView, Gravity.CENTER, 0, 0)
            mTv_Desc.text = desc
            mUpdateNetUtils!!.downloadApk()
        }, 1000)
    }
    override fun selectupdate(info: VersionInfo?) {
        MaterialDialog(this).show {
            title(text = "有更新")
            message(text = info!!.desc)
                .positiveButton {
                    needUpdate(info)
                }
                .negativeButton(text = "取消")
        }
    }

    override fun onErr(err: String?) {
        Log.i("lsg","errrr::$err")
       runOnUiThread { T.showShort( "错误:$err") }
    }

    override fun onComplete_down(absolutePath: String?) {
        runOnUiThread {
            mPop.dismiss()
            BuildApk(absolutePath!!)}
    }
    private fun BuildApk(absolutePath: String) {
        // 跳转系统安装页面
        val file = File(absolutePath)
        val uri: Uri = FileProvider.getUriForFile(this, "lanssort", file)
        val intent = Intent()
        intent.action = Intent.ACTION_VIEW //可以不用选择用什么应用来安装APP
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK //可以不用选择用什么应用来安装APP
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.setDataAndType(
            uri,
            "application/vnd.android.package-archive"
        )
        startActivityForResult(intent, 0)
    }
    override fun onprogress(progress: Int) {
        mPb.progress = progress
        mTv_progress.text = "进度:$progress%"
//     UiUtils.postTaskSafely {
//            Log.i("lsg", "laijindule::$progress")
//            mPb.progress = progress
//            mTv_progress.text = "进度:$progress%"
//        }
//        runOnUiThread {
//            Log.i("lsg", "laijindule::$progress")
//            mPb.progress = progress
//            mTv_progress.text = "进度:$progress%"
//        }
    }

    override fun noUpdate() {
    }

    override fun startDownload() {
        mTv_title.text = "下载中"
        mPb.isIndeterminate = false
    }

}