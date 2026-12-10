package com.lans.sorting.ai

import android.graphics.Bitmap
import android.text.TextUtils
import android.util.Log
import com.lans.sorting.MainApp
import com.lans.sorting.base.updateversion.UpdateInteractor
import com.lans.sorting.config.KEY_AICODE
import com.lans.sorting.utils.PrefUtils
import com.shifang.recognition.SFAiFreshManager
import com.shifang.recognition.SFAiFreshParam
import com.shifang.recognition.bean.CropPoints
import com.shifang.recognition.bean.MatchResult
import com.shifang.recognition.bean.SFActiveInfo
import com.shifang.recognition.bean.SFAppInfo
import com.shifang.recognition.bean.SFPointF
import com.shifang.recognition.bean.SFProductInfo
import com.shifang.recognition.bean.SFRecognizedResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class AICONFIG {
    //sdk秘钥
// private   val sdk_key = "bG5YWWpvZXZkZW45d3VsTEVzWlJXVXRFM0p5alJsSHU6YUhjUEFLdEg3TDI3c2NNWVcyQVZNWUtScGR3M085NXg="
   private   val sdk_key = "bG5YWWpvZXZkZW45d3VsTEVzWlJXVXRFM0p5alJsSHU6YUhjUEFLdEg3TDI3c2NNWVcyQVZNWUtScGR3M085NXg="
    //账号
    private  val account = "SN-B7XTCW"
    //激活码--账号激活码
    private var activecode = ""
    private val ShowResultCount = 5 // 识别结果显示数量
    private  lateinit var freshManager:SFAiFreshManager
    private val _flow_aistate = MutableStateFlow(AISTATE.state_disable)
    val flow_aistate = _flow_aistate.asStateFlow()

    var recongnizing = false //是否是识别中
    var error_msg = "无权限使用AI,请先申请" //初始化ai错误信息

    /**识别结果 */
    private var recognizedResult: SFRecognizedResult? = null

    companion object{
        val instance by lazy(LazyThreadSafetyMode.NONE) { AICONFIG() }
    }
    //1.激活AI
     fun activeAI() {
         activecode = PrefUtils.getInstance().getString(KEY_AICODE,"")
         if (!TextUtils.isEmpty(activecode)){
             Log.i("lsg","存在ai激活码,开始ai工作")
             val coroutine = CoroutineScope(Dispatchers.IO+ Job())
             val job =   coroutine.launch {
                 freshManager = SFAiFreshManager.getInstance(MainApp.context)
                 freshManager.setAppAuth(sdk_key)
                freshManager.appInfo =SFAppInfo("太原蓝石",UpdateInteractor.getVersionName())
                 Log.i("lsg","校验设备")
                 _flow_aistate.update { AISTATE.state_loading }
                 val checkResult = freshManager.checkLicense() // 1.校验设备
                 if (!checkResult.isOk){
                     Log.i("lsg","开始联网激活")
                     try {
                         val activeInfo = SFActiveInfo()
                         activeInfo.storeNo = account
                         activeInfo.licenseNo = activecode
                         val activeResult = freshManager.activeDevice(activeInfo) // 3.联网激活（需要在子线程调用）
                         if (!activeResult.isOk) {
                             Log.i("lsg","联网激活失败, 失败信息:$activeResult")
                             //ai不可以使用
                             _flow_aistate.update { AISTATE.state_disable}
                             return@launch
                         }
                         Log.i("lsg","设备联网校验成功")
                         initAlgoManager()
                     }catch (e:Exception){
                         //ai不可以使用
                         _flow_aistate.update { AISTATE.state_disable}
                         error_msg = "设备激活失败, 失败信息:${e.message}"
                         Log.i("lsg","设备激活失败, 失败信息:${e.message}")
                     }
                 }else{
                     Log.i("lsg","设备本地校验成功")
                     initAlgoManager()
                 }

             }
         }
    }
    //2.初始化AI算法
    private fun initAlgoManager() {
        val freshParam = SFAiFreshParam()
        freshParam.compareThreshold = 0.05f
        // 基础库识别阈值，设置为1.0可以关闭基础库功能
        // Set the basic library recognition threshold to 1.0 can disable the basic library function
        freshParam.baseThreshold = 0.2f
        val result = freshManager.init(freshParam)

        if (result.isOk) {

            Log.i("lsg","算法初始化成功")
            initAI()
            Log.i("lsg","AI参数设置完成,等待识别")

        } else {
            error_msg = "算法初始化失败，Code：$result"
            Log.i("lsg","算法初始化失败，Code：$result")
            //ai不可以使用
            _flow_aistate.update { AISTATE.state_disable }
        }






//        val settingsConfig: AISettingsConfig = AISettingsConfig.getSavedConfigInfo(MainApp.context)
//
//        val freshParam = SFAiFreshParam()
//        freshParam.forbidAbnormalRecognize = settingsConfig.forbidAbnormalRecognize
//        freshParam.forbidAbnormalFeedback = settingsConfig.forbidAbnormalFeedback
//        freshParam.compareThreshold = settingsConfig.compareThreshold
//        freshParam.baseThreshold = 0.2f // 基础库识别阈值，设置为1.0可以关闭基础库功能
//
//        freshParam.onlineOptimizeServer = settingsConfig.onlineOptimizeServer
//        freshParam.onlineOptimizeEnabled = settingsConfig.onlineOptimizeEnabled
//        freshParam.recognitionServer = settingsConfig.recognitionServer
//
//        if (!TextUtils.isEmpty(freshParam.recognitionServer) || !TextUtils.isEmpty(freshParam.onlineOptimizeServer)) {
//            // TODO 如果开启联网相关功能（联网优化、联网识别），以下参数必须设置真实信息
//            val appInfo = SFAppInfo()
//            appInfo.storeName = "万家福超市-望江东路店"
////            appInfo.appVersion = BuildConfig.VERSION_NAME
//            appInfo.appVersion = UpdateInteractor.getVersionName()
//            freshManager.setAppInfo(appInfo)
//        }
//
//        val result = freshManager.init(freshParam)
//        if (result.isOk) {
//            //ai加载
//
//     _flow_aistate.update { AISTATE.state_loading }
//            Log.i("lsg","算法初始化成功")
//            initAI()
//            Log.i("lsg","AI参数设置完成,等待识别")
//
//        } else {
//            error_msg = "算法初始化失败，Code：$result"
//            Log.i("lsg","算法初始化失败，Code：$result")
//            //ai不可以使用
//            _flow_aistate.update { AISTATE.state_disable }
//        }
    }

    //3.初始化AI
  private  fun initAI(){
        // 【Note】: CropRect and cropPoints are two different selection methods for the weighing tray. Pick one based on the project situation (if both are set, cropPoints will be prioritized)
        // 【说明】：以下 cropRect 和 cropPoints 为两种不同的框选秤盘方式，根据项目情况二选一即可（如果都设置了，优先使用cropPoints）

        // 使用矩形框裁剪方式，参数：x,y,width,height； FIXME 这四个参数需要根据实际秤盘图像调整；图像宽高比例是320:240，这个比例不能变
        // Using a rectangular frame cropping method, parameters: x, y, width, height; FIXME these four parameters need to be adjusted according to the actual scale image; the image width to height ratio is 320:240, this ratio cannot be changed
//        freshManager.setCropRect(new CropRect(0, 0, 640, 480));

        // 使用四点裁剪方式，传入秤盘四个点的坐标（最好比秤盘大一些，可以看到秤盘的边框），对图像比例没有要求；快捷设置接口：setCropPoints
        // Using a four-point cropping method, input the coordinates of the four points of the scale (preferably larger than the scale, so the scale border can be seen), there are no image ratio requirements; Quick setting interface: setCropPoints

        freshManager.cropPoints = getTestPoints()
        //ai加载
        _flow_aistate.update { AISTATE.state_avaliable }



//        val freshParam = freshManager.param // TODO 通过getParam拿到当前param进行设置；如果直接new SFAiFreshParam，会覆盖之前的参数
//        freshParam.cropRect = CropRect(0, 0, 640, 480) // 参数：x,y,width,height； FIXME 这四个参数需要根据实际秤盘图像调整；图像宽高比例是320:240，这个比例不能变
//        freshManager.param = freshParam
//        freshManager.setProcessCallback(sfProcessCallback)//设置 SDK 处理回调接口；
//        freshManager.loadFeature() // 加载SDK中已保存的特征到内存（SDK本身会维护一个商品特征数据库）
//        //模型升级模块---先忽略

    }
    private fun getTestPoints(): CropPoints{
        val cropPoints = CropPoints()
        cropPoints.leftTopPoint = SFPointF(80f, 40f)
        cropPoints.leftBottomPoint = SFPointF(16f, 440f)
        cropPoints.rightTopPoint = SFPointF(588f, 40f)
        cropPoints.rightBottomPoint = SFPointF(615f, 440f)
        return cropPoints
    }
    //4.识别接口--外部过滤返回
//    fun  recognize(cameraImage:Bitmap,filterListner:(List<MatchResult>) ->ArrayList<MatchResult> ){
    fun  recognize(cameraImage:Bitmap,filterListner:(List<MatchResult>) ->Unit ){
       if (flow_aistate.value == AISTATE.state_disable){
            Log.i("lsg","ai不可用2")
            return
        }
        if (recongnizing){
            Log.i("lsg","识别中,请稍后")
            return
        }
        recongnizing = true

        // TODO:  测试时候将bitmap转成file
//        val file = File("/sdcard/"+System.currentTimeMillis()+".jpg") //将要保存图片的路径
//        try {
//            val bos = BufferedOutputStream(FileOutputStream(file))
//            cameraImage.compress(Bitmap.CompressFormat.JPEG, 100, bos)
//            bos.flush()
//            bos.close()
//        } catch (e: IOException) {
//            e.printStackTrace()
//        }



        //识别中--那么就不可再识别
        try {
            Log.i("lsg","AI开始识别")
            //ai开始识别
            _flow_aistate.update { AISTATE.state_identifying }
            var sfRecognizedResult = SFRecognizedResult()
            val recognizeResultCode = freshManager.recognize(cameraImage, ShowResultCount, sfRecognizedResult)
            if (recognizeResultCode.isOk) {
//                val result  =     filterListner(sfRecognizedResult.matchResults)
//                sfRecognizedResult.matchResults = result
                filterListner(sfRecognizedResult.matchResults)
                recognizedResult = sfRecognizedResult //学习时候使用
                //ai识别结束--ai变为可用即可
                _flow_aistate.update { AISTATE.state_avaliable }
//                processRecognizedResult(sfRecognizedResult) //处理识别结果
            } else {
                Log.i("lsg","识别错误：$recognizeResultCode")
            }
        } catch (e: Throwable) {
            Log.i("lsg","识别异常：${e.message}")
            e.printStackTrace()
        }
        recongnizing = false
    }
    //5.学习接口---先执行识别,然后再执行学习---只学习code,其他根据实际情况考虑
   fun learn(foodCode:String,foodName:String){
        try {
        if (flow_aistate.value == AISTATE.state_disable){
            Log.i("lsg","ai不可用3")
            return
        }
     if (recognizedResult == null){
           Log.i("lsg","请先进行识别,然后再学习")
         return
        }
        Log.i("lsg","AI开始学习")
            //ai学习
            _flow_aistate.update { AISTATE.state_learning }
            //数据绑定

            val sfProductInfo = SFProductInfo()
            sfProductInfo.code = foodCode
            sfProductInfo.name = foodName
            sfProductInfo.price = 1.0
            sfProductInfo.weight = 1.0
//        sfProductInfo.name = storedProductBean.getName()
//        sfProductInfo.code = storedProductBean.getCode()
//        sfProductInfo.price = storedProductBean.getPrice()
//        sfProductInfo.weight = storedProductBean.getWeight()
            val sfResultInfo = freshManager.feedback(recognizedResult, sfProductInfo)
            Log.i("lsg","学习结果:$sfResultInfo")
            recognizedResult = null // 学习完成，将本次识别结果置空，确保每次学习都是最新的
            //ai学习结束---变为可用即可
            _flow_aistate.update { AISTATE.state_avaliable }
        } catch (e: Exception) {
          Log.i("lsg","error:::$e")
        }

    }

    //处理识别结果
//    private  fun processRecognizedResult(sfRecognizedResult: SFRecognizedResult?) {
//        if (sfRecognizedResult == null) {
//            return
//        }
//        // 对识别结果,进行过滤
//        val finalMatchResults: ArrayList<MatchResult> = processMatchResult(sfRecognizedResult.matchResults)
//        //过滤完后,重新赋值给匹配记过
//        sfRecognizedResult.matchResults = finalMatchResults
//        recognizedResult = sfRecognizedResult
//    }
    //过滤识别结果---返回带有code的集合就可以了--外部过滤算了
//    private fun processMatchResult(matchResults:List<MatchResult>):ArrayList<MatchResult> {
//
//    }

    //sdk加载回调接口
//    private val sfProcessCallback: SFAiFreshCallback = object : SFAiFreshCallback {
//        override fun onFeatureLoadStart() {
//            //ai加载
//            _flow_aistate.update { AISTATE.state_loading }
//            Log.i("lsg", "ai_sdk开始加载学习数据")
//        }
//
//        override fun onFeatureLoadComplete() {
//            freshManager.optimizeFeatures()
//            //ai可以使用
//            _flow_aistate.update { AISTATE.state_avaliable }
//            Log.i("lsg", "ai_sdk学习数据加载完成")
//
//        }
//
//        override fun onLoadFeatureError(processStatus: SFProcessStatus) {
//            Log.i("lsg", "ai_sdk学习数据加载失败  processStatus:$processStatus")
//
//        }
//
//        override fun onLoadFeatureError(code: String, sfProcessStatus: SFProcessStatus) {
//            Log.i("lsg","商品'$code'学习数据加载失败,processStatus: $sfProcessStatus  code:$code")
//        }
//    }
   object AISTATE{
       val state_loading = 1
       val state_avaliable = 2
       val state_disable = 3
       val state_identifying = 4
       val state_learning = 5
   }
}