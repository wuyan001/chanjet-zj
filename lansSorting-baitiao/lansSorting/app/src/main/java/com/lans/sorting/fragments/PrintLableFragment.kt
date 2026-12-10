package com.lans.sorting.fragments

import android.annotation.SuppressLint
import android.graphics.Color
import android.text.InputType
import android.util.Log
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.children
import androidx.lifecycle.lifecycleScope
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.input.input
import com.alibaba.fastjson.JSON
import com.hztytech.printer.sdk.cloudprintsdk.canvas.QRCodeUtils
import com.lans.sorting.R
import com.lans.sorting.base.common.BaseFragment
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.config.KEY_PRINTLABEL_JSON
import com.lans.sorting.config.default_print_text_size
import com.lans.sorting.databinding.FragmentPrintlabelBinding
import com.lans.sorting.dto.LayoutInfo
import com.lans.sorting.dto.WidgetInfo
import com.lans.sorting.utils.BitMapUtils
import com.lans.sorting.utils.PrefUtils
import com.lans.sorting.utils.T
import kotlinx.coroutines.launch

/**
 * 打印标签设置界面Fragment
 * 用于自定义打印标签的布局，支持拖拽调整控件位置、保存布局等功能
 */
class PrintLableFragment : BaseFragment<FragmentPrintlabelBinding>(R.layout.fragment_printlabel) {
    /**
     * 触摸事件中控件相对于屏幕的坐标偏移量
     */
    private var dX = 0f
    private var dY = 0f

    //将面板区指令映射到map中
    val map_trans = mapOf(
        "品名" to "潘安村苏北珍珠（微山湖大米）",
        "规格" to "规格: 25Kg/袋",
        "订货量" to "订货量: 25袋",
        "分拣量" to "分拣量: 25袋",
        "客户" to "鳌江银泰鱼头牛蛙供应商",
        "分拣员" to "分拣员:分拣员01",
        "路线" to "路线: 迎泽大街线",
        "车辆" to "车辆: 晋A34F04",
        "司机" to "司机: 张三",
        "筐号" to "筐号:001",
        "分拣日期" to "2025-12-01 12:00:00",
        "送货日期" to "送货日期:2025-12-01",
        "包裹数" to "包裹数:3-1",

        )


    /**
     * 初始化参数方法（空实现）
     */
    override fun initParams() {
    }

    /**
     * 初始化视图组件
     * 设置面板按钮点击监听器，绑定保存和刷新按钮事件
     */
    override fun initView() {
        // 设置面板按钮点击事件
        setupPanelButtons()

        // 绑定保存按钮点击事件
        binding.btnSave.setOnClickListener {
            saveLayoutToJson()
        }

        // 绑定刷新按钮点击事件
        binding.btnRefresh.setOnClickListener {
            restoreLayoutFromJson()
        }
    }

    /**
     * 设置面板区域按钮的点击事件处理
     * 遍历panelArea中的所有子控件，为Button类型控件设置点击监听器
     */
    @SuppressLint("CheckResult")
    private fun setupPanelButtons() {
        binding.panelArea.children.forEach { child ->
            if (child is Button) {
                child.setOnClickListener {
                    when (child.id) {
                        // 设置按钮，显示编辑区尺寸设置对话框
                        R.id.btnSettings -> {
                            showEditAreaSettingsDialog()
                        }
                        R.id.btnDefaultTextSize ->{
                            MaterialDialog(requireActivity()).show {
                                title(text="默认字体大小")
                                input(hint = "当前文本大小:${default_print_text_size}px",inputType = InputType.TYPE_NUMBER_FLAG_DECIMAL) { materialDialog, charSequence ->
                                  val  size =  charSequence.toString().toFloat()
                                    default_print_text_size = size
                                    binding.tvPrintTextSize.text = "默认字体大小:${default_print_text_size}px"

                                }
                            }
                        }
                        // 其他按钮，在编辑区添加相应文本控件
                        else -> {
                            // 点击按钮时在编辑区添加新按钮
                            addButtonToEditArea(child.text.toString())
                        }
                    }
                }
            }
        }
    }

    /**
     * 显示编辑区尺寸设置对话框
     * 用户可以通过该对话框设置编辑区域的宽度和高度
     */
    var labelWidth = 0
    var labelHeight = 0
    private fun showEditAreaSettingsDialog() {
        // 创建宽度和高度输入框
        val editTextWidth = android.widget.EditText(context)
        val editTextHeight = android.widget.EditText(context)

        // 设置提示文本
        editTextWidth.hint = "标签宽度(mm): "
        editTextHeight.hint = "标签高度(mm): "

        // 创建布局容器并添加输入框
        val layout = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
            addView(editTextWidth)
            addView(editTextHeight)
        }

        // 构建并显示对话框
        android.app.AlertDialog.Builder(context).setTitle("设置标签尺寸(毫米)").setView(layout)
            .setPositiveButton("确定") { dialog, _ ->
                val widthInput = editTextWidth.text.toString()
                val heightInput = editTextHeight.text.toString()

                if (widthInput.isNotEmpty() && heightInput.isNotEmpty()) {
                    try {
                        labelWidth = widthInput.toInt() //mm
                        labelHeight = heightInput.toInt()

//                        //重新计算像素----50x40mm
//                        val width_px = (width*203/25.4).toInt()
//                        val height_px = (height*203/25.4).toInt()


                        val width_px = BitMapUtils.mm2px(labelWidth, 203)//px
                        val height_px = BitMapUtils.mm2px(labelHeight, 203)


//                        val width_px = BitMapUtils.mm2px(labelWidth, requireContext().resources.displayMetrics.densityDpi)
//                        val height_px = BitMapUtils.mm2px(labelHeight, requireContext().resources.displayMetrics.densityDpi)

//                        val width_px = BitMapUtils.mm2px(labelWidth, BitMapUtils.getBestDpi())
//                        val height_px = BitMapUtils.mm2px(labelHeight, BitMapUtils.getBestDpi())
                        // 更新编辑区尺寸
                        val layoutParams = binding.editArea.layoutParams
                        layoutParams.width = width_px
                        layoutParams.height = height_px
                        binding.editArea.layoutParams = layoutParams

                        //清空编辑区控件
                        binding.editArea.removeAllViews()
                        // 更新尺寸显示
                        updateEditAreaSizeDisplay()
                        Toast.makeText(context, "编辑区尺寸已更新", Toast.LENGTH_SHORT).show()
                    } catch (e: NumberFormatException) {
                        Toast.makeText(context, "请输入有效的数字", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "请输入完整的尺寸信息", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }.setNegativeButton("取消", null).show()
    }

    /**
     * 向编辑区域添加按钮控件
     * @param buttonText 按钮上显示的文本
     */
    private fun addButtonToEditArea(buttonText: String) {
        // 如果提示文本存在，先移除
        if (binding.editArea.childCount == 1 && binding.editArea.getChildAt(0) == binding.dragHint) {
            binding.editArea.removeView(binding.dragHint)
        }
        // 创建新按钮
//        var newButton: TextView? = null;
//        var params: FrameLayout.LayoutParams? = null;
        // 判断是否为分割线
        if (buttonText.equals("分割线")) {
            val container = FrameLayout(requireContext())
            container.setTag(buttonText)
            // 设置整体容器大小用于触摸响应
            val params = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 60  // 增大触摸区域高度（不影响实际显示）
            )
            params.topMargin = binding.editArea.height / 2

            container.setBackgroundResource(android.R.color.transparent) // 可见部分仍为细线


            val divider = View(context).apply {
                setBackgroundColor(Color.BLACK)
            }

            val dividerParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 2  // 实际线条粗细
            )

            divider.layoutParams = dividerParams

            container.addView(divider)
            binding.editArea.addView(container, params)
            setupDraggableButton(container)  // 对容器设置拖拽逻辑

        } else if (buttonText.equals("二维码")) {
            val iv_qr = ImageView(context)
            iv_qr.setTag(buttonText)
            iv_qr.setImageBitmap(QRCodeUtils.getQrcodeBitmap("lans", 80, 80))
            // 默认放置在编辑区中央
            val params = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
            )
            // 添加按钮到编辑区
            binding.editArea.addView(iv_qr, params)

            // 设置按钮可拖拽
            setupDraggableButton(iv_qr)
        } else {
            val newButton = TextView(context)
            newButton.text = map_trans[buttonText]
            newButton.setTag(buttonText)
//            newButton.setTextSize(TypedValue.COMPLEX_UNIT_PX,22f)
            newButton.setTextSize(TypedValue.COMPLEX_UNIT_PX, default_print_text_size)
            newButton.textScaleX = 1.0f
            newButton.setTextColor(Color.BLUE)

            // 默认放置在编辑区中央
            val params = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
            )
            // 添加按钮到编辑区
            binding.editArea.addView(newButton, params)

            // 设置按钮可拖拽
            setupDraggableButton(newButton)
        }


    }

//    override fun onResume() {
//        super.onResume()
//        updateEditAreaSizeDisplay()
//    }

    /**
     * 更新编辑区域尺寸显示
     * 在tvEditAreaSize TextView中显示当前编辑区域的宽度和高度
     */
    @SuppressLint("SetTextI18n")
    private fun updateEditAreaSizeDisplay() {
        binding.tvEditAreaSize.text = "宽:$labelWidth (mm)      高:$labelHeight (mm)"
        binding.tvPrintTextSize.text = "默认字体大小:${default_print_text_size}px"
    }

    /**
     * 设置按钮可拖拽功能
     * 使用GestureDetector处理点击和双击事件，通过触摸监听实现拖拽功能
     * @param button 需要设置可拖拽的按钮控件
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun setupDraggableButton(button: View) {
        // 创建手势检测器处理点击和双击事件
        val gestureDetector =
            GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    // 处理点击事件，显示Toast提示
                    Toast.makeText(activity, "Clicked:", Toast.LENGTH_SHORT).show()
                    return true
                }

                override fun onDoubleTap(e: MotionEvent): Boolean {
                    // 双击事件，从编辑区移除按钮
                    binding.editArea.removeView(button)

                    // 如果编辑区没有子控件了，重新显示提示文本
                    if (binding.editArea.childCount == 0) {
                        binding.editArea.addView(binding.dragHint)
                    }

                    Toast.makeText(activity, "已删除: ", Toast.LENGTH_SHORT).show()
                    return true
                }

                @SuppressLint("CheckResult")
                override fun onLongPress(e: MotionEvent) {
                    //设置大小
                    if (button is TextView) {
                        MaterialDialog(requireActivity()).show {
                            title(text = "设置文本大小(像素)")
                            input(hint = "当前文本大小:${button.textSize}px",inputType = InputType.TYPE_NUMBER_FLAG_DECIMAL) { materialDialog, charSequence ->
                                button.setTextSize(
                                    TypedValue.COMPLEX_UNIT_PX,
                                    charSequence.toString().toFloat()
                                )
                            }
                        }


                    }
                }
            })

        // 设置触摸监听器实现拖拽功能
        button.setOnTouchListener { view, event ->
            gestureDetector.onTouchEvent(event) // 让 GestureDetector 处理点击

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // 记录初始触摸点与控件左上角的偏移量
                    dX = view.x - event.rawX
                    dY = view.y - event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    // 计算新位置
                    var newX = event.rawX + dX
                    var newY = event.rawY + dY

                    // 限制不能超出编辑区边界
                    newX = newX.coerceIn(0f, (binding.editArea.width - view.width).toFloat())
                    newY = newY.coerceIn(0f, (binding.editArea.height - view.height).toFloat())

                    // 更新按钮位置
                    view.x = newX
                    view.y = newY
                    true
                }

                else -> true
            }
        }
    }

    /**
     * 初始化界面数据
     * 从服务器恢复布局信息
     */
    override fun initValue() {
        restoreLayoutFromJson()
    }

    /**
     * 将当前布局保存为JSON格式并上传到服务器
     * 收集编辑区域内所有控件的位置、大小等信息，构建成LayoutInfo对象并上传
     */
    private fun saveLayoutToJson() {
        try {
            // 获取编辑区尺寸--单位是像素
            val editAreaWidth = binding.editArea.width
            val editAreaHeight = binding.editArea.height

            // 收集所有控件信息
            val widgets = mutableListOf<WidgetInfo>()

            // 遍历 editArea 中的所有子控件（跳过 dragHint）
            for (i in 0 until binding.editArea.childCount) {
                val child = binding.editArea.getChildAt(i)
                if (child != binding.dragHint) {
                    val widgetInfo = if (child is TextView) {

                        val tag = child.tag as String
                        WidgetInfo(
//                            type = "TextView",
                            tag = tag,
                            text = child.text.toString(),
                            textSize = child.textSize,
//                            left = child.x,
//                            top = child.y,
                            leftPercent = if (editAreaWidth > 0) child.x / editAreaWidth else 0f,
                            topPercent = if (editAreaHeight > 0) child.y / editAreaHeight else 0f,
//                            width = child.width,
//                            height = child.height
                        )
                    } else if (child is ImageView) {//二维码
                        val tag = child.tag as String
                        WidgetInfo(
                            tag = tag,
                            text = "",
                            leftPercent = if (editAreaWidth > 0) child.x / editAreaWidth else 0f,
                            topPercent = if (editAreaHeight > 0) child.y / editAreaHeight else 0f,
//                            width = child.width,
//                            height = child.height
                        )
                    } else if (child is FrameLayout) {//分割线
                        val tag = child.tag as String
                        WidgetInfo(
                            tag = tag,
                            text = "",
                            leftPercent = if (editAreaWidth > 0) child.x / editAreaWidth else 0f,
                            topPercent = if (editAreaHeight > 0) child.y / editAreaHeight else 0f,
//                            width = child.width,
//                            height = child.height
                        )

                    }
//                    else if (child is TextView) {
//                        // 检查是否是分割线（通过高度判断）
//                        if (child.height <= 10) {
//                            WidgetInfo(
//                                type = "Divider",
//                                text = null,
//                                left = child.x,
//                                top = child.y,
//                                leftPercent = if (editAreaWidth > 0) child.x / editAreaWidth else 0f,
//                                topPercent = if (editAreaHeight > 0) child.y / editAreaHeight else 0f,
//                                width = child.width,
//                                height = child.height
//                            )
//                        } else {
//                            WidgetInfo(
//                                type = "TextView",
//                                text = child.text.toString(),
//                                left = child.x,
//                                top = child.y,
//                                leftPercent = if (editAreaWidth > 0) child.x / editAreaWidth else 0f,
//                                topPercent = if (editAreaHeight > 0) child.y / editAreaHeight else 0f,
//                                width = child.width,
//                                height = child.height
//                            )
//                        }
//                    }
                    else {
                        null
                    }

                    widgetInfo?.let { widgets.add(it) }
                }
            }

            // 创建布局信息对象
            val layoutInfo = LayoutInfo(
                labelWidth = labelWidth, labelHeight = labelHeight,
                defaultTextSize = default_print_text_size,
//                btmpWidth = editAreaWidth,
//                btmHeight = editAreaHeight,
                widgets = widgets
            )

            //上传服务器
            pushLabel(layoutInfo)

        } catch (e: Exception) {
            Toast.makeText(context, "保存失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 将标签布局信息上传到服务器
     * @param layoutInfo 需要上传的布局信息对象
     */
    private fun pushLabel(layoutInfo: LayoutInfo) {
        lifecycleScope.launch {
            try {
                loadingProgress.show()
                val result = RetrofitUtil.getService()
                    .pushPrintLable(RetrofitUtil.buildRequestBodyByObj(layoutInfo))
                if (result.code == 200) {
                    T.showShortCenter("保存成功")
                    // 转换为 JSON
                    val gson = com.google.gson.Gson()
                    val json = gson.toJson(layoutInfo)

                    // 保存到 SharedPreferences
                    PrefUtils.getInstance().putString(KEY_PRINTLABEL_JSON, json)
                    Toast.makeText(context, "布局已保存", Toast.LENGTH_SHORT).show()
                } else {
                    T.showLong("保存失败: ${result.msg}")
                }
            } catch (e: Exception) {
                T.showLong("保存失败: ${e.message}")
            } finally {
                loadingProgress.dismiss()
            }
        }
    }

    /**
     * 从服务器恢复布局信息并渲染到界面
     * 通过网络请求获取保存的布局信息，并在编辑区域重新构建界面
     */
    private fun restoreLayoutFromJson() {
        //1.从服务器上获取
        lifecycleScope.launch {
            try {
                loadingProgress.show()
                val result = RetrofitUtil.getService().getLableByOrgId()
                if (result.code == 200) {
                    val list = result.data
                    if (!list.isNullOrEmpty()) {
                        val printLabel = list[0]

                        //存起来
                        PrefUtils.getInstance()
                            .putString(KEY_PRINTLABEL_JSON, JSON.toJSONString(printLabel))

                        renderLayout(printLabel)
                    }
                } else {
                    T.showLong("恢复失败: ${result.msg}")
                }
            } catch (e: Exception) {
                T.showLong("恢复失败: ${e.message}")
            } finally {
                loadingProgress.dismiss()
            }
        }
    }

    /**
     * 根据布局信息渲染界面
     * @param layoutInfo 包含布局信息的对象
     */
    private fun renderLayout(layoutInfo: LayoutInfo) {

        // 恢复编辑区尺寸
//        val btmWidth = BitMapUtils.mm2px(layoutInfo.labelWidth, BitMapUtils.getBestDpi())
//        val btmHeight = BitMapUtils.mm2px(layoutInfo.labelHeight, BitMapUtils.getBestDpi())

        val btmWidth = BitMapUtils.mm2px(layoutInfo.labelWidth, 203)
        val btmHeight = BitMapUtils.mm2px(layoutInfo.labelHeight, 203)

        val layoutParams = binding.editArea.layoutParams
        layoutParams.width = btmWidth
        layoutParams.height = btmHeight
        binding.editArea.layoutParams = layoutParams

        // 清除现有控件（除了 dragHint）
        binding.editArea.removeAllViews()
        // 只有当没有其他控件时才显示 dragHint
        if (layoutInfo.widgets.isNullOrEmpty()) {
            binding.editArea.addView(binding.dragHint)
        }

        // 恢复控件
        labelWidth = layoutInfo.labelWidth
        labelHeight = layoutInfo.labelHeight
        default_print_text_size = layoutInfo.defaultTextSize

        layoutInfo.widgets?.forEach { widgetInfo ->
            when (widgetInfo.tag) {
                "分割线" -> {
                    val container = FrameLayout(requireContext())
                    container.setTag(widgetInfo.tag)
                    // 设置整体容器大小用于触摸响应
                    val params = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, 60  // 增大触摸区域高度（不影响实际显示）
                    )
                    params.topMargin = (widgetInfo.topPercent * btmHeight).toInt()

                    container.setBackgroundResource(android.R.color.transparent) // 可见部分仍为细线


                    val divider = View(context).apply {
                        setBackgroundColor(Color.BLACK)
                    }

                    val dividerParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, 2  // 实际线条粗细
                    )

                    divider.layoutParams = dividerParams

                    container.addView(divider)
                    binding.editArea.addView(container, params)
                    setupDraggableButton(container)  // 对容器设置拖拽逻辑
                }

                "二维码" -> {
                    val iv_qr = ImageView(context)
                    iv_qr.setImageBitmap(QRCodeUtils.getQrcodeBitmap("lans", 80, 80))
                    val params = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                    )
                    iv_qr.layoutParams = params
                    iv_qr.tag = widgetInfo.tag
                    binding.editArea.addView(iv_qr)
                    iv_qr.x = widgetInfo.leftPercent * btmWidth
                    iv_qr.y = widgetInfo.topPercent * btmHeight

                    setupDraggableButton(iv_qr)
                }

                else -> {
                    val button = TextView(context)
                    button.text = widgetInfo.text
                    button.tag = widgetInfo.tag
                    button.setTextSize(TypedValue.COMPLEX_UNIT_PX, widgetInfo.textSize)
                    button.textScaleX = 1.0f

                    button.setTextColor(Color.BLUE)

                    val params = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                    )
                    button.layoutParams = params

                    binding.editArea.addView(button)
                    button.x = widgetInfo.leftPercent * btmWidth
                    button.y = widgetInfo.topPercent * btmHeight

                    setupDraggableButton(button)
                }


            }
        }

        // 更新尺寸显示
        updateEditAreaSizeDisplay()

        Toast.makeText(context, "布局已刷新", Toast.LENGTH_SHORT).show()
    }
}
