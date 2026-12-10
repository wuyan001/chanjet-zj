package com.lans.sorting.repository

import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import android.text.TextUtils
import android.util.Log
import android.util.Size
import android.view.SoundEffectConstants
import android.view.TextureView
import android.view.View
import android.widget.ImageView
import android.widget.PopupWindow
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.ble.mylibrary.interfaces.PeelMode
import com.ble.mylibrary.interfaces.WeightMode
import com.ble.mylibrary.interfaces.WeightUpdateCallback
import com.ble.mylibrary.outdevice.LScaleHelper
import com.java.luban.Luban
import com.lans.sorting.MainApp
import com.lans.sorting.R
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.bean.ScaleDataBean
import com.lans.sorting.config.LeijiPrintModel
import com.lans.sorting.config.format_wieght_numshow
import com.lans.sorting.config.isConnected_printer
import com.lans.sorting.config.settingvalue_open_camera
import com.lans.sorting.config.settingvalue_printer_leiji_model
import com.lans.sorting.config.settingvalue_printer_model
import com.lans.sorting.config.settingvalue_takephoto
import com.lans.sorting.utils.PrinterUtils
import com.lans.sorting.utils.T
import com.lans.sorting.utils.WaterMarkUtils
import com.lans.sorting.utils.WeightCheckUtils
import com.lans.sorting.utils.YuvImageUtils
import com.lans.sorting.views.PopNumberKeyboard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume


// TODO: 单例---内存中只有一个变量---不会重复new,只会new一次
@Singleton
class WeightRepository @Inject constructor(
    private val lScaleHelper: LScaleHelper
//    private val uvcCamera: UVCCameraProxy
) {

    val _scaleDataFlow = MutableStateFlow(ScaleDataBean())
    val _rssiFlow = MutableStateFlow(0)
    val _ischarge = MutableStateFlow(false)
    val _voltage = MutableStateFlow(0.0)
    var image_yuv = ByteArray(1) //yuv视频流

    // TODO: 单例---内存中只有一个变量---不会重复new,只会new一次
//    val openCamera = PrefUtils.getInstance().getBoolean(KEY_OPENCAMERA,false) //看是否要开启相机
//    val takePhoto = PrefUtils.getInstance().getBoolean(KEY_TAKEPHOTO,false)  //是否要拍照

    fun connect(device: BluetoothDevice) = callbackFlow {
        lScaleHelper.connect(device) { result, _ ->
            trySendBlocking(result)
        }
//        close()
        awaitClose()
    }

//    fun connect2(device: BluetoothDevice) = channelFlow<Int>{
//        lScaleHelper.connect(device) { result, _ ->
//            //emit是挂起函数--必须在协程或者flow内部才可以
//            //此处是一般函数的回调内部,所以报错
//            send(result)
//        }
//    }

    fun isConnected(): Boolean = lScaleHelper.isConnected

    fun setWeightMode(mode: WeightMode?) = lScaleHelper.setWeightMode(mode)

    fun registerScaleDataCallback() = callbackFlow {
        lScaleHelper.setWUCallback(object : WeightUpdateCallback {
            override fun onWeightUpdate(
                weight: BigDecimal?,
                isStable: Boolean,
                isTared: Boolean,
                isZero: Boolean,
                peelMode: PeelMode?,
                dataStatus: Int,
                error: Boolean
            ) {
                if (error) {
                    trySendBlocking(dataStatus)
                } else {
//                   Log.i("abc",weight?.toPlainString() ?: "")


//                    val scaleData = weight?.toPlainString() ?: "0.00"
                    val scaleData_d =
                        weight?.multiply(BigDecimal("${WeightCheckUtils.pair_unit_ratio.second}"))
                            ?.toDouble() ?: 0.00
                    //格式化几位小数---软件中显示的数值
                    val scaleData = format_wieght_numshow.format(scaleData_d)


                    val isStable = isStable
                    val zeroLight = isZero
                    val peelLight = isTared
                    var peelData = peelMode?.data ?: 0.0f
                    var peelType = "无皮重"
                    if (peelMode != null) {
                        if (peelMode == PeelMode.WeightPell) {
                            peelType = "称重皮"
                        } else if (peelMode == PeelMode.DigitPell) {
                            peelType = "电子皮"
                        }
                    }



                    _scaleDataFlow.update {
                        ScaleDataBean(
                            scaleData,
                            isStable,
                            zeroLight,
                            peelLight,
//                            peelData.toString(),
                            peelData,
                            peelType,
                            WeightCheckUtils.pair_unit_ratio.first
                        )
                    }
                }
            }

            override fun onrssi(rssi: Int) {
                _rssiFlow.update { rssi }
            }

        })
        //获取电压
        lScaleHelper.getBatteryStatus { isCharge, voltage, voltage_percent ->
            _ischarge.update { isCharge }
            _voltage.update { voltage }
        }
        awaitClose()
    }

    fun zero() {
        val zero = lScaleHelper.zero()
        when (zero) {
//            -1 -> T.showShortCenter("当前版本没有返回值")
            0 -> T.showShortCenter("设备未连接")
//            1 -> T.showShortCenter("置零成功")
            2 -> T.showShortCenter("有皮重不允许置零")
            3 -> T.showShortCenter("置零超出范围")
            0xff -> T.showShortCenter("超时")
        }
    }

    fun tare() {
        val tare = lScaleHelper.tare()
        when (tare) {
//            -1 -> T.showShortCenter("当前版本没有返回值")
            0 -> T.showShortCenter("设备未连接")
//            1 -> T.showShortCenter("去皮成功")
            2 -> T.showShortCenter("零点错误报警")
            3 -> T.showShortCenter("超过去皮范围")
            4 -> T.showShortCenter("有数字皮,不可去称重皮")
            5 -> T.showShortCenter("重量不稳定")
            0xff -> T.showShortCenter("超时")

        }
    }

    fun setPeel(v: View, unit: String?): Boolean {
        val unit2 = if (unit.isNullOrBlank()) "kg" else unit
        val pop =
            PopNumberKeyboard.Builder(v.context as Activity).setArg1("皮重:$unit2").setDecimalMode()
                .setCallEnter { result ->
                    var peel = result.toString()
                    if (unit2 == "斤") {
                        peel = BigDecimal(result.toString()).divide(
                            BigDecimal("2"),
                            2,
                            RoundingMode.HALF_DOWN
                        ).toPlainString()
                    }
                    val zp = LScaleHelper.getInstance(MainApp.context).setPeel(peel)
                    when (zp) {
                        0 -> {
                            T.showShortCenter("设备未连接")
                        }

                        1 -> {

                            T.showShortCenter("成功")
                        }

                        2 -> {
                            T.showShortCenter("有称重皮存在,添加数字皮失败")
                        }

                        3 -> {
                            T.showShortCenter("重量不稳定")
                        }

                        4 -> {
                            T.showShortCenter("零点错误")
                        }

                        5 -> {
                            T.showShortCenter("去皮超范围")
                        }

                        6 -> {
                            T.showShortCenter("去皮值错误")
                        }

                        99 -> {//秤是一位小数,但输入了2位小数
                            T.showShortCenter("请输入正确的小数位")
                        }

                        0xff -> {
                            T.showShortCenter("超时")
                        }

                        0xee -> {
                            T.showShortCenter("旧版本没有成功状态返回")
                        }
                    }


                }.build()
        pop.showPop()
        return true
    }

    var imageCapture: ImageCapture? = null
    var camerax: Camera? = null
    fun initCamera2(previewView: PreviewView) {
//        if (!settingvalue_open_camera){ //如果是打开的,需要关闭掉
//            cameraProviderFuture.sto
//            return
//        }
        val cameraProviderFuture = ProcessCameraProvider.getInstance(MainApp.context)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get() //获取具体的相机管理器
                //预览的尺寸
                val preview = Preview.Builder()
//                    .setTargetResolution(Size(640,480))
                    .build()
                cameraProvider.unbindAll()
                // new一个拍照的实例--照片的尺寸
                imageCapture = ImageCapture.Builder()
                    .setTargetResolution(Size(640, 480))
                    .build()
                camerax = cameraProvider.bindToLifecycle(
                    previewView.context as AppCompatActivity,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
                preview.setSurfaceProvider(previewView.surfaceProvider)
            } catch (e: Exception) {
                T.showShortCenter("启动相机出错:${e.message}")
            }
        }, ContextCompat.getMainExecutor(MainApp.context))


        previewView.setOnTouchListener { _, event ->
            val action = FocusMeteringAction.Builder(
                previewView.meteringPointFactory.createPoint(event.x, event.y)
            ).build()
            showTapView(event.x.toInt(), event.y.toInt(), previewView)
            camerax?.cameraControl?.startFocusAndMetering(action)
            return@setOnTouchListener true
        }
    }

    private fun showTapView(x: Int, y: Int, previewView: PreviewView) {
        val pop = PopupWindow(60, 60)
        val imageView = ImageView(previewView.context)
        imageView.setImageResource(R.drawable.shape_regect1)
        pop.contentView = imageView
        pop.showAsDropDown(previewView, x - 20, y)
        previewView.postDelayed(pop::dismiss, 600)
        previewView.playSoundEffect(SoundEffectConstants.CLICK);
    }

//    fun initCamera(textureView: TextureView) {
//        if (!settingvalue_open_camera) { //如果是打开的,需要关闭掉
//            uvcCamera.closeCamera()
//            return
//        }
//        uvcCamera.config
//            .isDebug(true)
//            .setPicturePath(PicturePath.APPCACHE)
//            .setProductId(0).vendorId = 0
//        uvcCamera.setPreviewTexture(textureView)
//        //实时预览流
//        uvcCamera.setPreviewCallback {
//            image_yuv = it
//        }
//        uvcCamera.setConnectCallback(object : ConnectCallback {
//            override fun onAttached(usbDevice: UsbDevice?) {
//                uvcCamera.requestPermission(usbDevice)
//            }
//
//            override fun onGranted(usbDevice: UsbDevice?, granted: Boolean) {
//                if (granted) uvcCamera.connectDevice(usbDevice)
//            }
//
//            override fun onConnected(usbDevice: UsbDevice?) {
//                uvcCamera.openCamera()
//            }
//
//            override fun onCameraOpened() {
//                uvcCamera.setPreviewSize(640, 480)
//                uvcCamera.startPreview()
//
//            }
//
//            override fun onDetached(usbDevice: UsbDevice?) {
//                uvcCamera.closeCamera()
//            }
//
//        })
//    }


    //进行拍照
//    suspend fun takePhoto(name: String, scaledata: String, unit: String?) =
//        suspendCancellableCoroutine<String> {
//            if (!settingvalue_takephoto) {
//                it.resume("")
//            } else {
//                if (imageCapture != null) {
//                    // 创建文件以保存图像
//                    val outputFile = File(MainApp.context.externalCacheDir, "image.jpg")
//                    // 设置拍照选项
//                    val outputFileOptions =
//                        ImageCapture.OutputFileOptions.Builder(outputFile).build()
//                    //拍照
//                    imageCapture?.takePicture(outputFileOptions,
//                        ContextCompat.getMainExecutor(MainApp.context),
//                        object : ImageCapture.OnImageSavedCallback {
//                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
//                                //添加水印
//                                if (outputFile.exists()) {
//                                    //进行图片压缩
//                                    val file_temp = Luban.with(MainApp.context)
//                                        .load(outputFile)
//                                        .ignoreBy(100)
//                                        .setTargetDir(MainApp.context.externalCacheDir?.absolutePath)
//                                        .get()[0]
//                                    WaterMarkUtils.setWaterMarker(name)
//                                    WaterMarkUtils.setWaterMarker2("$scaledata | $unit")
//                                    val image_base64 = WaterMarkUtils.waterMark(file_temp)
//                                    outputFile.delete()
//                                    file_temp.delete()
//                                    it.resume(image_base64)
//                                }
//
//                            }
//
//                            override fun onError(exception: ImageCaptureException) {
//                                Log.i("lsg", "拍照出错: ${exception.message}")
//                            }
//
//                        })
//                } else {
//
//                    // TODO: 3.使用计时器---相机出问题后,以超时返回
//                    uvcCamera.takePicture("lans.jpg")
//                    uvcCamera.setPictureTakenCallback { photoPath -> //拍照完成
//                        //添加水印
//                        val file = File(photoPath)
//                        if (file.exists()) {
//                            //进行图片压缩
//                            val file_temp = Luban.with(MainApp.context)
//                                .load(file)
//                                .ignoreBy(100)
//                                .setTargetDir(MainApp.context.externalCacheDir?.absolutePath)
//                                .get()[0]
//                            WaterMarkUtils.setWaterMarker(name)
//                            WaterMarkUtils.setWaterMarker2("$scaledata | $unit")
//                            val image_base64 = WaterMarkUtils.waterMark(file_temp)
//                            file.delete()
//                            file_temp.delete()
//                            it.resume(image_base64)
//                        }
//                    }
//                }
//
//
//            }
//
//        }

    //获取照相bitmap---从视频流中获取bitmap(不应当拍照获取)
    suspend fun getBitmap() = suspendCancellableCoroutine<Bitmap> {
//        uvcCamera.takePicture("temp_bitmap.jpg")
//        uvcCamera.setPictureTakenCallback{photoPath ->
//            val file = File(photoPath)
//            if (file.exists()){
//                val bitmap = BitmapFactory.decodeFile(photoPath)
//                file.delete()
//                it.resume(bitmap)
//            }
//        }

        val bitmap = YuvImageUtils.instance.yuv2Bitmap(
            image_yuv,
            640,
            480
        )
        it.resume(bitmap!!)


    }

    // 称重项进行检测
    fun volidateWeightCondition(
        foodName: String?,
        scaleDataBean: ScaleDataBean,
        buhuo: Boolean = false
    ): Boolean {
//        return true
        //1.没有称重项
        if (TextUtils.isEmpty(foodName)) {
            T.showShort("当前没有验收项")
            return false
        }

        if (!buhuo) {//3.不是补货(正常称重)的时候才校验----补货的话,不校验这个
            if (!isConnected()) {
                T.showShort("请先连接设备")
                return false
            }
            if (!scaleDataBean.isStable) {//4.重量不稳定
                T.showShort("重量不稳定")
                return false
            }
            if (scaleDataBean.scaleData.toFloat() <= 0.0f) { //5.重量小于等于为0
                T.showShort("重量需大于0")
                return false
            }
        }
        return true
    }


    /**
     * 单例类:
     * 1.viewmodel销毁后,repository还在
     * 2.并且repository中的变量也还在,而且维持原样
     */
    fun clear() {

    }

    suspend fun printLabel(orderItemSaleBean: OrderItemSaleBean, orderSaleBean: OrderSaleBean) {

        if (settingvalue_printer_model == 0) {
            return
        }


        if (isConnected_printer) { //打印机连接着
            if (settingvalue_printer_leiji_model == LeijiPrintModel.danci || orderItemSaleBean.list_details.isNullOrEmpty()) { //单个货品保存---或者有累计的情况下单次打印
                withContext(Dispatchers.IO) {
                    PrinterUtils.printContent(
                        orderItemSaleBean,
                        orderSaleBean,
                        { T.showShortCenter("打印成功") },
                        { T.showShortCenter("打印失败:$it") })
                }
            } else  if (settingvalue_printer_leiji_model == LeijiPrintModel.tongyi && orderItemSaleBean.list_details!!.isNotEmpty()){//要累计打印
                    printLeiji(orderSaleBean, orderItemSaleBean)
            }else{
                T.showShort("未知打印模式")
            }
        } else {
            withContext(Dispatchers.Main) {
                T.showShortCenter("打印机未连接,请点击打印机按钮重新连接")

            }
        }
    }

    suspend fun printLabels(
        orderSaleBean: OrderSaleBean? = null,
        list_items: List<OrderItemSaleBean>
    ) {

        if (list_items.isEmpty()) {
            T.showShortCenter("请选择打印项")
            return
        }
        if (!isConnected_printer) {
            T.showShortCenter("打印机未连接,请点击打印机按钮重新连接")
            return
        }

        //list_items 需要进行排序--按照订单量大小进行排序
        val list_items_sort = list_items.sortedBy { it.transQty }
//        for (index in list_items.indices) {
        for (index in list_items_sort.indices) {
            val item = list_items[index]
            val orderbean = if (orderSaleBean == null) item.orderSale else orderSaleBean
            T.showShortCenter("正在打印第${index + 1}个")

            val result = withContext(Dispatchers.IO) {
                suspendCancellableCoroutine { cont ->
                    PrinterUtils.printContent(
                        item,
                        orderbean!!,
                        succCallback = {
                            cont.resume(true)
                        },
                        failCallback = { err ->
                            cont.resume(false)
                        }
                    )
                }
            }


            if (result) {
//                if (settingvalue_printer_model == 3){ //派达
//                    delay(800)
//                }
                delay(300)
                T.showShortCenter("第${index + 1}个打印成功")
            } else {
                T.showShortCenter("第${index + 1}个打印失败")
                return
            }

        }
    }

    suspend fun printLeiji(
        orderSaleBean: OrderSaleBean? = null,
        orderItemSaleBean: OrderItemSaleBean
    ) {

        val list_result = mutableListOf<OrderItemSaleBean>()
        val list_details = orderItemSaleBean.list_details
        orderItemSaleBean.numberOfPackages = "合计标签"
        //从1-n开始打印
        for (index in list_details!!.indices) {
            val detail = list_details[index]
            //进行拷贝
            val copy = orderItemSaleBean.copy(
                actualWeight = detail.actualWeight.toDouble(),
                totalActualWeightCount = "${orderItemSaleBean.actualWeight}",
                numberOfPackages = "${list_details.size}——${index + 1}"
            )
            list_result.add(copy)
        }
//        list_result.add(orderItemSaleBean) //不需要打最终的合计
        //进行打印
        printLabels(orderSaleBean, list_result)
    }
}
























