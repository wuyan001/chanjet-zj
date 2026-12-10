package com.lans.sorting.viewmodel

import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.text.TextUtils
import android.view.View
import androidx.lifecycle.viewModelScope
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.input.input
import com.afollestad.materialdialogs.list.listItems
import com.ble.mylibrary.outdevice.LScaleHelper
import com.lans.sorting.adapters.AdapterBomItem
import com.lans.sorting.base.mvi.BaseMviViewModel
import com.lans.sorting.base.mvi.LoadingState
import com.lans.sorting.base.mvi.MainIntent
import com.lans.sorting.base.mvi.MainState
import com.lans.sorting.base.net.ErrorMsgUtil
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.bean.ItemBomBean
import com.lans.sorting.bean.ItemSaleDetail
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.config.ERRORCODE_SORTED
import com.lans.sorting.repository.WeightRepository
import com.lans.sorting.utils.DateUtil
import com.lans.sorting.utils.T
import com.lans.sorting.utils.WeightCheckUtils
import com.lans.sorting.viewmodel.CustomerGoodsWeightViewmodel.WeightStates
import com.lans.sorting.views.PopFlowDetail
import com.lans.sorting.views.PopNumberKeyboard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class AssemblyWeightViewmodel @Inject constructor(private val repository: WeightRepository) :
    BaseMviViewModel() {

    val scaleDataFlow = repository._scaleDataFlow.asStateFlow()
    val rssiFlow = repository._rssiFlow.asStateFlow()
    val voltage = repository._voltage.asStateFlow()
    val selectOrderItemFlow = MutableStateFlow(ItemBomBean())
    var cb_manually = false

    //关于累计的
    val multipe_weight_flow = MutableStateFlow<MutableList<ItemSaleDetail>>(mutableListOf())
    val sum_flow = multipe_weight_flow.map { list ->
        list.sumOf { item ->
            item.actualWeight

        }
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        BigDecimal(0)
    )

    val adapter_bom = AdapterBomItem()
    /**提交货品**/
    fun save(v: View) {
        val item = selectOrderItemFlow.value
        if (item.id == 0L) {
            return T.showSnackbarShort(v, "请先选择父件")
        }
        //手动录入
        if (cb_manually){
            //1.需要验证生产量需要大于0
            if (item.requiredQty2.compareTo(BigDecimal.ZERO) <=0){
               return T.showLongCenter("父件生产量错误,请检查!")
            }
            //2.开始构建
            saveGoods(v,item)
        }else{ //不是手动录入的---电子秤称重
            return T.showLongCenter("暂不支持称重,请勾选手动录入")
        }
    }

    private fun saveGoods(v:View,item: ItemBomBean) {
        viewModelScope.launch {
            sendUiState { LoadingState(true) }
            item.children = adapter_bom.items
            item.finishTime = DateUtil.getDate_hms()
            if (cb_manually){
                if (item.isWeigh){
                    item.actualWeight = item.requiredQty2
                }else{
                    item.actualQuantity = item.requiredQty2
                }
            }
            //金额计算
            //开始提交
            requestDataWithFlow(
                request = {
                    RetrofitUtil.getService().saveAssemblyOrder(RetrofitUtil.buildRequestBodyByObj(item))
                },
                successCallback = {
                    T.showShortCenter("保存成功")
                    //1.进行打印
                    printContent(v)
                    //2.清空数据
                    selectOrderItemFlow.update { ItemBomBean() }
                    adapter_bom.submitList(null)
                }, failCallback = { msg, code ->
                    T.showLongCenter(msg)
                })
        }
    }

    fun showFuProducePop(v:View){
        val selectFu = selectOrderItemFlow.value
        if (selectFu.id == 0L){
            return T.showSnackbarShort(v, "请先选择父件")
        }
        if (!cb_manually){
            return T.showSnackbarShort(v, "请勾选手动录入")
        }
        val pop = PopNumberKeyboard.Builder(v.context as Activity).setArg1(selectFu.goodsName)
//            .setArg2("$qty")
            .setDecimalMode().setCallEnter { result ->
                for (item in adapter_bom.items) {
                    //1.需要计算--需要的所需量是多少
                     val require_qty = item.requiredQty.divide(item.productionQty).multiply(BigDecimal(result))
                    //这里的所需量--不能进行覆盖---需要保留原始的
                    item.requiredQty2 = require_qty
                    if (item.isWeigh){
                        item.actualWeight = require_qty
                    }else{
                        item.actualQuantity = require_qty
                    }
                }
              //1.刷新父信息
//                selectFu.productionQty = BigDecimal(result)
//                selectFu.requiredQty = BigDecimal(result)
                selectOrderItemFlow.update {  selectFu.copy( requiredQty2 = BigDecimal(result)) }

             //2.刷新子信息
              adapter_bom.notifyDataSetChanged()


            }.build()
        pop.showPop()
    }


    @SuppressLint("CheckResult")
    fun selectFu(v: View) {
       //1.输入框
        MaterialDialog(v.context).show {
            title(text="父件搜索")
            input(hint ="请输入") { materialDialog, charSequence ->
                //进行远程搜索
                 sendUiState { LoadingState(true) }
                viewModelScope.launch {
                    try {
                        val result = RetrofitUtil.getService().listParentBomByName(charSequence.toString().trim())
                        if (result.code == 200) {
                           //展示列表
                            val list_fu = result.data
                            if (list_fu!!.isNotEmpty()){
                                val list_bom_str = list_fu.map { it.goodsName!! }

                                MaterialDialog(v.context).show {
                                    title(text = "父件搜索")
                                    listItems(items =list_bom_str) { dialog, index, item ->
                                        val fu = list_fu[index]
                                        //通知单位验证
                                        WeightCheckUtils.checkUnit(fu.uomName)
                                        //选择父件
                                        selectOrderItemFlow.update { fu }
                                        //子件adapter进行设置
                                        adapter_bom.submitList(fu.children ?: emptyList())


                                    }
                                }
                            }else{
                                T.showShort("没有找到相关父件")
                            }
                        } else {
                            T.showLong(result.msg)
                        }
                    } catch (e: Exception) {
                        T.showLong(ErrorMsgUtil.getErrorMsg(e).msg)
                    } finally {
                       sendUiState { LoadingState(false) }
                    }
                }



            }

        }
        //2.远程搜索
        //列表展示

    }

    /**累计**/
    fun leiji(v: View) {
        //1.只能是称重的或者双单位才可以使用
        val orderitem = selectOrderItemFlow.value
        if (orderitem.id == 0L) {
            return T.showSnackbarShort(v, "请先选择商品")
        }
        if (!orderitem.isWeigh) { //非称重
            T.showSnackbarShort(v, "此货品无需累计")
        } else {
            if (!LScaleHelper.getInstance().isConnected) {
                T.showSnackbarShort(v, "请先连接秤")
            } else { //开始进行累计
                var bean = ItemSaleDetail()

                bean.orderItemSaleId = orderitem.id
                bean.actualWeight = BigDecimal(scaleDataFlow.value.scaleData)

                multipe_weight_flow.update {
                    val list = it.toMutableList()
                    list.add(bean)
                    list
                }
            }
        }
    }
    fun printContent(v: View) {

//         T.showShort("开始打印")
//        val order = orderSaleFlow.value
        val item = selectOrderItemFlow.value
        if ( item.id == 0L) {
            T.showSnackbarShort(v, "请先选择货品")
            return
        }
        if (TextUtils.isEmpty(item.finishTime)) {
            T.showSnackbarShort(v, "请先完成分拣")
            return
        }
        //进行打印
        viewModelScope.launch(Dispatchers.IO) { //直接使用launch--那么当回调success时候,协程已经结束了,所以需要再次同样开启
            //虚拟构建order与item
            val virtal_order_item = OrderItemSaleBean().apply {
                productName = item.goodsName
                transQty = item.requiredQty2.toDouble()
                transUomName = item.uomName
                isWeigh = item.isWeigh
                actualQuantity = if (item.actualQuantity != null) item.actualQuantity!!.toDouble() else 0.0
                actualWeight = if (item.actualWeight != null) item.actualWeight!!.toDouble() else 0.0

            }
            repository.printLabel(virtal_order_item, OrderSaleBean())

        }
    }
    /**展示流水**/
    fun showFlowDetail(v: View) {
        val item = selectOrderItemFlow.value
        if (item.id == 0L) {
            return T.showSnackbarShort(v, "请先选择商品")
        }

        //非白条---只显示实际重量
        val pop = PopFlowDetail.Builder(v.context)
            .setList(ArrayList(multipe_weight_flow.value.map { it.actualWeight.toString() }))
            .setGoodsName(item.goodsName!!)
            .setUnit(item.uomName!!)
            .setDeleteCallback { _, list ->
                //根据剩余的weight字符串重新构建ItemSaleDetail列表
                multipe_weight_flow.value = list.map {
                    ItemSaleDetail(actualWeight = BigDecimal(it))
                }.toMutableList()
            }
            .build()
        pop.show_center(v.context as Activity)
    }
    fun connect(device: BluetoothDevice) = repository.connect(device).onEach {
        sendUiState { WeightStates.ScaleState(it) }
    }.launchIn(viewModelScope)
    override fun handleUserIntent(intent: MainIntent) {

    }
    fun registerScaleDataCallback() = repository.registerScaleDataCallback().onEach {
        sendUiState {WeightStates.ScaleState(it) }
    }.launchIn(viewModelScope)
    fun tare(v: View) = repository.tare()
    fun zero(v: View) = repository.zero()
    fun setPeel(v: View) {
        if (TextUtils.isEmpty(selectOrderItemFlow.value.goodsName)) {
            T.showShortCenter("请先选择商品")
        } else {
            repository.setPeel(v, selectOrderItemFlow.value.uomName)
        }
    }
    sealed class WeightStates {
        class ScaleState(val code: Int) : MainState
    }
}