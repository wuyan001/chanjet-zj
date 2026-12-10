package com.lans.sorting.views

import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.lans.sorting.R
import com.lans.sorting.base.net.ErrorMsgUtil
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.bean.StorageBean
import com.lans.sorting.databinding.PopLotSelectBinding
import com.lans.sorting.utils.DensityUtils
import com.lans.sorting.utils.T
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.math.BigDecimal

/**
 * 批次选择弹窗---远程加载库存批次,支持按批号模糊过滤,单选后确定返回
 */
class PopLotSelect(private val ctx: Context, val builder: Builder) : PopupWindow() {
    val binding = PopLotSelectBinding.inflate(LayoutInflater.from(ctx))
    private val width_screen = DensityUtils.getScreenSize(true)
    private val height_screen = DensityUtils.getScreenSize(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val adapter = MyAdapter()
    private var storageList: List<StorageBean> = emptyList()

    init {
        contentView = binding.root
        isOutsideTouchable = true
        isTouchable = true
        isFocusable = true
        width = (width_screen * 0.6).toInt()
        height = (height_screen * 0.5).toInt()
        initView()
    }

    private fun initView() {
        binding.rec.adapter = adapter
        //进入页面即远程请求批次列表
        requestStorage()

        //点击当前批次---弹出自定义键盘输入---对批号进行模糊过滤
        binding.tvFilter.setOnClickListener {
            PopNumberKeyboard.Builder(ctx as Activity)
                .setArg1("当前批次")
                .setArg2(binding.tvFilter.text.toString())
                .setDecimalMode()
                .setCallStrEnter { content ->
                    binding.tvFilter.text = content
                    filter(content)
                }
                .build()
                .showPop()
        }

        //单击行---选中
        adapter.setOnItemClickListener { _, _, position ->
            adapter.setSelectPositions(position)
        }

        binding.btCancel.setOnClickListener {
            dismiss()
        }
        binding.btSure.setOnClickListener {
            val selectBean = adapter.getSelectBean()
            if (selectBean == null) {
                T.showShortCenter("请先选择批次")
                return@setOnClickListener
            }
            dismiss()
            builder.callback_select?.invoke(selectBean)
        }
    }

    /** 进入页面请求库存批次列表---请求回来后才设置给adapter */
    private fun requestStorage() {
        val loading = WaitingDialog(ctx)
        loading.show()
        scope.launch {
            try {
                val result = RetrofitUtil.getService().list_storage(builder.productCode!!,builder.cutProduct)
                if (result.code == 200) {
                    storageList = result.data?.sortedWith(compareBy { it.lotNo }) ?: emptyList()
                    adapter.submitList(storageList)
                } else {
                    T.showShortCenter(result.msg)
                }
            } catch (e: Exception) {
                T.showShortCenter(ErrorMsgUtil.getErrorMsg(e).msg)
            } finally {
                loading.dismiss()
            }
        }
    }

    /** 按批号模糊过滤---空输入恢复全部 */
    private fun filter(content: String) {
        adapter.resetSelect()
        val key = content.trim()
        val list = if (key.isEmpty()) {
            storageList
        } else {
            storageList.filter { it.lotNo?.contains(key) == true }
        }
        adapter.submitList(list)
    }

    override fun dismiss() {
        super.dismiss()
        scope.cancel()
    }

    fun show_center(activity: Activity) {
        if (this.isShowing) {
            dismiss()
        }
        showAtLocation(activity.window.decorView, Gravity.CENTER, 0, 0)
        update()
    }

    /** 去掉小数末尾多余的0---500.00显示为500 */
    private fun formatNum(value: BigDecimal): String {
        return value.stripTrailingZeros().toPlainString()
    }

    class Builder(val context: Context) {
        var callback_select: ((StorageBean) -> Unit)? = null

        var productCode:String? = ""
        var cutProduct = false
        fun setSelectCallback(listener: (StorageBean) -> Unit): Builder {
            this.callback_select = listener
            return this
        }

        fun setProductCode(productCode:String?=""): Builder {
            this.productCode = productCode
            return this
        }

        fun setCutProduct(cutProduct:Boolean = false): Builder {
            this.cutProduct = cutProduct
            return this
        }

        fun build(): PopLotSelect {
            return PopLotSelect(context, this)
        }
    }

    inner class MyAdapter : BaseQuickAdapter<StorageBean, QuickViewHolder>() {
        var selectPosition = -1
        private var preSelect = -1

        override fun onBindViewHolder(
            holder: QuickViewHolder,
            position: Int,
            item: StorageBean?
        ) {
            holder.setText(R.id.tv_order, "${position + 1}")
                .setText(R.id.tv_lot_no, item?.lotNo)
                .setText(R.id.tv_main_qty, item?.remainBaseOnHandQty?.let { formatNum(it) })
                .setText(R.id.tv_sub_qty, item?.remainAuxOnHandQty?.let { formatNum(it) })
            holder.itemView.isSelected = selectPosition == position
        }

        override fun onCreateViewHolder(
            context: Context,
            parent: ViewGroup,
            viewType: Int
        ): QuickViewHolder {
            return QuickViewHolder(R.layout.item_lot_select, parent)
        }

        fun setSelectPositions(position: Int) {
            this.selectPosition = position
            notifyItemChanged(preSelect)
            notifyItemChanged(selectPosition)
            this.preSelect = position
        }

        fun resetSelect() {
            selectPosition = -1
        }

        fun getSelectBean(): StorageBean? {
            return if (selectPosition == -1) {
                null
            } else {
                items[selectPosition]
            }
        }
    }
}
