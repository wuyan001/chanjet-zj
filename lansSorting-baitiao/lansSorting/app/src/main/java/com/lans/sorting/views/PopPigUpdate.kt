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
import com.lans.sorting.bean.ItemSaleDetail
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.databinding.PopPigUpdateBinding
import com.lans.sorting.utils.DensityUtils
import com.lans.sorting.utils.T
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.math.BigDecimal

/**
 * 白条补录弹窗---展示/修改订单明细各批次的实收数量与实收重量
 */
class PopPigUpdate(private val ctx: Activity, val builder: Builder) : PopupWindow() {
    val binding = PopPigUpdateBinding.inflate(LayoutInflater.from(ctx))
    private val width_screen = DensityUtils.getScreenSize(true)
    private val height_screen = DensityUtils.getScreenSize(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val adapter = MyAdapter()

    init {
        contentView = binding.root
        isOutsideTouchable = false
        isTouchable = true
        isFocusable = false
        width = (width_screen * 0.6).toInt() //白条信息较多,宽度稍大
        height = (height_screen * 0.5).toInt()
        initView()
    }

    private fun initView() {
        binding.tvGoodsName.text = builder.item.productName
        binding.tvCustName.text = builder.item.soldToCustName

        binding.rec.adapter = adapter
        //进入页面即远程请求明细---请求回来后才设置给adapter
        requestDetails()

        //新增一条批次明细---继承货品名称/白条标记/订单明细id
        binding.btAdd.setOnClickListener {
            val detail = ItemSaleDetail(
                productName = builder.item.productName,
                productCode = builder.item.productCode,
//                pigFlag = true,
                lotCtrl = true,
                orderItemSaleId = builder.item.id
            )
            adapter.add(detail)
            binding.rec.smoothScrollToPosition(adapter.items.lastIndex)
        }

        //点击实收数量---弹出自定义数字键盘修改
        adapter.addOnItemChildClickListener(R.id.tv_qty) { _, _, position ->
            val detail = adapter.getItem(position)
            showKeyboard("实收数量", detail!!.actualCount) { result ->
                detail.actualCount = BigDecimal.valueOf(result)
                adapter.notifyItemChanged(position)
            }
        }
        //点击实收重量---弹出自定义数字键盘修改
        adapter.addOnItemChildClickListener(R.id.tv_weight) { _, _, position ->
            val detail = adapter.getItem(position)
            showKeyboard("实收重量", detail!!.actualWeight) { result ->
                detail.actualWeight = BigDecimal.valueOf(result)
                adapter.notifyItemChanged(position)
            }
        }
        //选择批次
        adapter.addOnItemChildClickListener(R.id.tv_lot_no) { _, _, position ->
            val item = adapter.getItem(position)!!
           val pop = PopLotSelect.Builder(ctx)
               .setProductCode(item.productCode)
               .setCutProduct(item.originalItemCutProduct)
               .setSelectCallback {
               val item = adapter.getItem(position)
               item!!.actualWeight = it.remainBaseOnHandQty
               item.actualCount = it.remainAuxOnHandQty
               item.lotNo = it.lotNo
               item.inventoryLotId = it.inventoryLotId
               item.storageId = it.id
               adapter.notifyItemChanged(position)
           }.build()
            pop.show_center(ctx)
        }


        //删除该批次
        adapter.addOnItemChildClickListener(R.id.bt_delete) { _, _, position ->
            adapter.removeAt(position)
            adapter.notifyItemRangeChanged(position, adapter.items.size)
        }

        binding.btCancel.setOnClickListener {
            dismiss()
        }
        binding.btSure.setOnClickListener {
            builder.item.list_details = adapter.items.toMutableList()
            dismiss()
            builder.callback_update?.invoke(builder.item)
        }
    }

    /** 进入页面请求该明细的批次列表---请求回来后才设置给adapter */
    private fun requestDetails() {
        val loading = WaitingDialog(ctx)
        loading.show()
        scope.launch {
            try {
                val result = RetrofitUtil.getService()
                    .getItemByIdWithDetails(builder.item.id)
                if (result.code == 200) {
                    val list = result.data ?: emptyList()
                    builder.item.list_details = list
                    adapter.submitList(list)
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

    override fun dismiss() {
        super.dismiss()
        scope.cancel()
    }

    /** 弹出数字键盘录入 */
    private fun showKeyboard(title: String, value: BigDecimal, callback: (Double) -> Unit) {
        PopNumberKeyboard.Builder(ctx as Activity)
            .setArg1(title)
            .setArg2(formatNum(value))
            .setDecimalMode()
            .setCallEnter { result -> callback(result) }
            .build()
            .showPop()
    }

    /** 去掉小数末尾多余的0---500.00显示为500 */
    private fun formatNum(value: BigDecimal): String {
        return value.stripTrailingZeros().toPlainString()
    }

    fun show_center(activity: Activity) {
        if (this.isShowing) {
            dismiss()
        }
        showAtLocation(activity.window.decorView, Gravity.CENTER, 0, 0)
        update()
    }

    class Builder(val context: Activity) {
        var callback_update: ((OrderItemSaleBean) -> Unit)? = null
        var item: OrderItemSaleBean = OrderItemSaleBean()

        fun setItem(item: OrderItemSaleBean): Builder {
            this.item = item
            return this
        }

        fun setUpdateCallback(listener: (OrderItemSaleBean) -> Unit): Builder {
            this.callback_update = listener
            return this
        }

        fun build(): PopPigUpdate {
            return PopPigUpdate(context, this)
        }
    }

    inner class MyAdapter : BaseQuickAdapter<ItemSaleDetail, QuickViewHolder>() {
        override fun onBindViewHolder(
            holder: QuickViewHolder,
            position: Int,
            item: ItemSaleDetail?
        ) {
            holder.setText(R.id.tv_order, "${position + 1}")
                .setText(R.id.tv_lot_no, item?.lotNo)
                .setText(R.id.tv_qty, item?.actualCount?.let { formatNum(it) })
                .setText(R.id.tv_weight, item?.actualWeight?.let { formatNum(it) })
        }

        override fun onCreateViewHolder(
            context: Context,
            parent: ViewGroup,
            viewType: Int
        ): QuickViewHolder {
            return QuickViewHolder(R.layout.item_pig_update, parent)
        }
    }
}
