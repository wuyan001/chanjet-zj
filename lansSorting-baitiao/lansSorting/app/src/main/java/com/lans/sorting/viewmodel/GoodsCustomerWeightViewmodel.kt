package com.lans.sorting.viewmodel

import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.content.ClipData.Item
import android.text.InputType
import android.text.TextUtils
import android.util.Log
import android.view.View
import androidx.lifecycle.viewModelScope
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.input.input
import com.alibaba.fastjson.JSON
import com.ble.mylibrary.outdevice.LScaleHelper
import com.lans.sorting.MainApp
import com.lans.sorting.R
import com.lans.sorting.adapters.AdapterGoodsCustomer
import com.lans.sorting.adapters.AdapterStorage
import com.lans.sorting.adapters.AdapterStorageSelect
import com.lans.sorting.base.mvi.BaseMviViewModel
import com.lans.sorting.base.mvi.InitDataIntent
import com.lans.sorting.base.mvi.LoadingState
import com.lans.sorting.base.mvi.MainIntent
import com.lans.sorting.base.mvi.MainState
import com.lans.sorting.base.net.RetrofitUtil

import com.lans.sorting.bean.GoodsSaleCollectBean
import com.lans.sorting.bean.ItemSaleDetail
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.bean.StorageBean
import com.lans.sorting.config.ERRORCODE_SORTED
import com.lans.sorting.config.LeijiPrintModel
import com.lans.sorting.config.settingvalue_printer_leiji_model
import com.lans.sorting.repository.WeightRepository
import com.lans.sorting.utils.DateUtil
import com.lans.sorting.utils.T
import com.lans.sorting.utils.WeightCheckUtils
import com.lans.sorting.views.PopFlowDetail
import com.lans.sorting.views.PopFlowDetailPig
import com.lans.sorting.views.PopNumberKeyboard
import com.lans.sorting.views.PopPigUpdate
import com.lans.sorting.views.PopUpdateItem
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
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class GoodsCustomerWeightViewmodel @Inject constructor(private val repository: WeightRepository) :
    BaseMviViewModel() {

    lateinit var pojo: GoodsSaleCollectBean

    val progressFlow = MutableStateFlow("")

    var list_data: List<OrderItemSaleBean>? = null
    var storageList: List<StorageBean> = mutableListOf()

    val scaleDataFlow = repository._scaleDataFlow.asStateFlow()
    val rssiFlow = repository._rssiFlow.asStateFlow()
    val voltage = repository._voltage.asStateFlow()
    val selectOrderItemFlow = MutableStateFlow(OrderItemSaleBean())

    //关于累计的
    val multipe_weight_flow = MutableStateFlow<MutableList<ItemSaleDetail>>(mutableListOf())
//    val sum_flow = multipe_weight_flow.map { it.sumOf { item -> item.actualWeight } }.stateIn(
//        viewModelScope,
//        SharingStarted.Eagerly, BigDecimal(0)
//    )

    val sum_flow = multipe_weight_flow.map { list ->
        list.sumOf { item ->
            item.actualWeight
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        BigDecimal(0)
    )

    var multiSelect = false //是否是多选
    val adapterStorage by lazy {
        AdapterStorage().apply {
            setOnItemClickListener { _, view, position ->
                //前提是这个还没有选择才可以
                val curr = this.items[position]
                if (adapterSelected.hasStorage(curr)) {
                    T.showShort(curr.lotNo + ":已选择，不可重复选择")
                    return@setOnItemClickListener
                }
                this.setSelectPositions(position)
                //将选中项添加到下方列表
//                adapterSelected.add(0, this.items[position])
//                sendUiState { WeightStates.updateSelectState() }

            }
        }

    }
    val adapterSelected by lazy {
        AdapterStorageSelect().apply {
            setOnItemLongClickListener { _, view, position ->
                val curr_delete = items[position]
                this.remove(curr_delete)
//                multipe_weight_flow.update {
//                    items as MutableList<LeijiBean>
//                }
                multipe_weight_flow.update { currentList ->
                    currentList.filter { it.lotNo != curr_delete.lotNo }.toMutableList()
                }
                //流水也需要进行扣减---从流水中找到这个删除的记录
//              val  flow_local=  multipe_weight_flow.value.findLast { it.lotNo == curr_delete.lotNo }
//                multipe_weight_flow.update {
//                    val list = it.toMutableList()
//                    list.remove(flow_local)
//                    list
//                }
                return@setOnItemLongClickListener true
            }

        }

    }

    @SuppressLint("CheckResult")
    val adapter = AdapterGoodsCustomer().apply {
        setOnItemClickListener { _, v, position ->

            val orderitem = getItem(position)!!

            //如果没有路线--那么就不可以选中
//            if (TextUtils.isEmpty(orderitem.pathName)){
//                T.showSnackbarShort(v,"请先设置路线")
//                return@setOnItemClickListener
//            }

            //如果上次是累计---累计复位
            resetWeightFlow()

            if (multiSelect) { //多选
                if (!list_multi_items.contains(orderitem)) {
                    list_multi_items.add(orderitem)
                    notifyItemChanged(position)
                } else {
                    list_multi_items.remove(orderitem)
                    notifyItemChanged(position)
                }
            } else {//单选选中
                setSelectPositions(position)
                selectOrderItemFlow.value = orderitem
//                WeightCheckUtils.checkUnit(orderitem.transUomName)
                //这里需要传递的是称重的单位
                if (orderitem.isWeigh){
                    val iswiehtunit = WeightCheckUtils.isWeighUnit(orderitem.transUomName)
                    if (iswiehtunit){
                        WeightCheckUtils.checkUnit(orderitem.transUomName)
                    }else{
                        WeightCheckUtils.checkUnit(orderitem.trans2UomName)
                    }
                }else{
                    WeightCheckUtils.checkUnit(orderitem.transUomName)
                }
            }


        }

        addOnItemChildClickListener(R.id.tv_update){ _, v, position ->
            updateItem(position, v)

        }
        addOnItemChildClickListener(R.id.tv_reset_2){ _, v, position ->
            val list_reset_items = listOf(getItem(position)!!)
            resetSort(v,list_reset_items)
        }


        setOnItemLongClickListener { _, v, position ->
            updateItem(position, v)


            return@setOnItemLongClickListener true
        }
    }

    private fun AdapterGoodsCustomer.updateItem(
        position: Int,
        v: View
    ) {
        val orderitem = getItem(position)!!
//        if (orderitem.pigFlag) {
        if (orderitem.lotCtrl) {
            val pop = PopPigUpdate.Builder(v.context as Activity)
                .setItem(orderitem)
                .setUpdateCallback {
                    val list = it.list_details!!
                    //计算总的数量与重量
                    var bg_weight = BigDecimal.ZERO
                    var bg_count = BigDecimal.ZERO
                    for (detail in list) {
                        bg_weight = bg_weight.add(detail.actualWeight)
                        bg_count = bg_count.add(detail.actualCount)
                    }
                    it.actualWeight = bg_weight.toDouble()
                    it.actualQuantity = bg_count.toDouble()
                    updateGoodsActualWeight(it, position)
                }
                .build()
            pop.show_center(v.context as Activity)
        } else {
            val pop = PopUpdateItem.Builder(v.context as Activity)
                .setItem(orderitem)
                .setUpdateCallback {
                    updateGoodsActualWeight(it, position)
                }
                .build()
            pop.show_center(v.context as Activity)
        }
    }

    //清空流水
    private fun resetWeightFlow() {
        if (multipe_weight_flow.value.size > 0) {
            multipe_weight_flow.value = mutableListOf()
            adapterSelected.submitList(null)//重置
        }
    }
    //计算进度
    fun calProgress() {
        var count_sort = 0
        var bg_all_weight_count = BigDecimal.ZERO
        var bg_sort_weight_count = BigDecimal.ZERO
        for (item in adapter.items) {
            //1.分拣进度
            if (!item.finishTime.isNullOrBlank()) {
                count_sort++
                //2.称重进度
//                if (item.isWeigh) {
//                    bg_sort_weight_count = bg_sort_weight_count.add(BigDecimal.valueOf(item.actualWeight ?: 0.0))
//                } else {
//                    bg_sort_weight_count = bg_sort_weight_count.add(BigDecimal.valueOf(item.actualQuantity ?: 0.0))
//                }

                //2.称重进度
//                if (item.pigFlag){//白条也同样是双单位
                if (item.lotCtrl){//白条也同样是双单位
                    bg_sort_weight_count = bg_sort_weight_count.add(BigDecimal.valueOf(item.actualQuantity ?: 0.0))
                }else if (item.hasDoubleUnit){
                    bg_sort_weight_count = bg_sort_weight_count.add(BigDecimal.valueOf(item.actualQuantity ?: 0.0))
                }else if (item.isWeigh){//称重的
                    bg_sort_weight_count = bg_sort_weight_count.add(BigDecimal.valueOf(item.actualWeight ?: 0.0))
                }else{//计数的
                    bg_sort_weight_count = bg_sort_weight_count.add(BigDecimal.valueOf(item.actualQuantity ?: 0.0))

                }

            }
            //3.总的订货量
            bg_all_weight_count = bg_all_weight_count.add(BigDecimal.valueOf(item.transQty ?: 0.0))

        }
        val progress = "分拣进度:${count_sort}/${adapter.items.size};实收进度:${bg_sort_weight_count.setScale(2,
            RoundingMode.DOWN)}/${bg_all_weight_count.setScale(2, RoundingMode.DOWN)}"
        //返回去
        progressFlow.update { progress }

    }
    private fun updateGoodsActualWeight(item: OrderItemSaleBean, position: Int) {
        sendUiState { LoadingState(true) }
        viewModelScope.launch {
            try {
                val result = RetrofitUtil.getService()
                    .updateGoodsActualWeight(RetrofitUtil.buildRequestBodyByObj(item))
                if (result.code == 200) {
                    //更新adapter
                    adapter.notifyItemChanged(position)
                    T.showShortCenter("更新成功!")
                } else {
                    T.showShortCenter("更新失败:" + result.msg)
                }
            } catch (e: Exception) {
                T.showShort("更新发生错误:" + e.toString())
            } finally {
                sendUiState { LoadingState(false) }
            }

        }

    }

    override fun handleUserIntent(intent: MainIntent) {
        when (intent) {
            is InitDataIntent -> {
                requestDeail()
//                if (pojo.pigFlag) {
                if (pojo.lotCtrl) {
                    //查询库存
                    requestStorage()
                }
            }
        }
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
//                if (orderitem.pigFlag) {
                if (orderitem.lotCtrl) {
                    bean = buildPigLeijiBean(bean) ?: return
                } else {
                    bean.orderItemSaleId = orderitem.id
                    bean.actualWeight = BigDecimal(scaleDataFlow.value.scaleData)
                }
                multipe_weight_flow.update {
                    val list = it.toMutableList()
                    list.add(bean)
                    list
                }

                //是白条--才会有adapterSelected--否则是没有的
//                if (orderitem.pigFlag){
                if (orderitem.lotCtrl){
                    adapterSelected.add(0, bean)
                    adapterSelected.recyclerView.scrollToPosition(0)
                }


                //进行打印
                if (settingvalue_printer_leiji_model == LeijiPrintModel.danci) { //单次打印----统一打印的话--是在保存时触发
                    viewModelScope.launch {
                        //单次的话---需要获取订单信息
                     val result =    RetrofitUtil.getService().list_order_byId2(orderitem.orderId)
                        if (result.code == 200){
                            //开始打印
                            //请求下orderSale
                            val  temp_order_item = orderitem.copy(actualWeight = bean.actualWeight.setScale(2,RoundingMode.DOWN).toDouble())
                            repository.printLabel(temp_order_item, result.data!!)
                        }else{
                            T.showShortCenter("请求单据信息错误:${result.msg}")
                        }
                    }
                }
//                sendUiState { WeightStates.updateSelectState() }
            }


        }
    }

    fun buildPigLeijiBean(bean2: ItemSaleDetail? = null): ItemSaleDetail? {
        val selectStorage = adapterStorage.getSelectBean()
        if (selectStorage == null) {
            T.showLongCenter("请先选择批次")
            return null
        }

        //进行校验是否存在了
        if (adapterSelected.hasStorage(selectStorage)) {
            T.showShort(selectStorage.lotNo + ":已选择，不可重复选择")
            return null
        }
        val actualWeight = scaleDataFlow.value.scaleData
        val orderitem = selectOrderItemFlow.value
        var bean = bean2
        if (bean == null) {
            bean = ItemSaleDetail()
        }

        if (!LScaleHelper.getInstance().isConnected) {
            T.showLongCenter("请先连接秤")
            return null
        }


//        if (BigDecimal(actualWeight) < BigDecimal("5")) { //1条----小于5kg,表示秤上没放白条,表示是一条
        if (BigDecimal(actualWeight) < BigDecimal("5")) { //1条----小于5kg,表示秤上没放白条,表示是一条
            //必须得尽兴校验----不能是0.5头,但是不称重,按照一头进行计算

            //不再进行数量校验
//            if (selectStorage.remainAuxOnHandQty.compareTo(BigDecimal.ONE) != 0) {
//                T.showShort("当前辅数量不是1头,请进行称重!")
//                return null
//            }




//            bean.actualCount = BigDecimal.ONE
            bean.actualCount =  selectStorage.remainAuxOnHandQty//使用他本身的头数
            bean.actualWeight = selectStorage.remainBaseOnHandQty //使用主存量

//        } else if (BigDecimal(actualWeight) > BigDecimal("5") && BigDecimal(actualWeight) < BigDecimal("70")) {//表示半条--大于5kg小于70kg
        } else if (BigDecimal(actualWeight) > BigDecimal("20")) {//表示半条--大于20kg就相当于半条
//            bean.actualCount = BigDecimal("0.5") //这个0.5不可变

            //这个比例是应当乘还是应当除以
            //好业财上是---数量2/数量1  = 比例
            //好业上------- 1头  100kg  比例是100 = 称重 / 非称重    非称重 =称重 / 比例
            var actualCount: BigDecimal
            if (WeightCheckUtils.isWeighUnit(orderitem.trans2UomName)){
                actualCount  = BigDecimal(actualWeight).divide(BigDecimal(orderitem.ratio), 2, RoundingMode.DOWN)
            }else{
                //好业财上   数量2是非称重的----那么好业财上   100kg    1头  比例是0.01---非称重/称重 = 100   非称重 = 称重* 比例(0.01)
                //现在称重是50kg-----那么现在计量应当是:
                actualCount = BigDecimal(actualWeight).multiply(BigDecimal(orderitem.ratio)).setScale(2, RoundingMode.DOWN)
            }

            bean.actualCount = actualCount
            bean.actualWeight = BigDecimal(actualWeight)
        } else {
            T.showShort("自动判断数量错误!")
            return null
        }
        //进行记录累计实体类
        bean.lotNo = selectStorage.lotNo
        bean.inventoryLotId = selectStorage.inventoryLotId
        bean.productName = selectStorage.productName
        bean.productCode = selectStorage.productCode
//        bean.pigFlag = true
        bean.lotCtrl = true
//        bean.originalProductCode = orderitem.productCode //销售单上的货品编码
        //是否用的是母件--用的是母件:那么需要多一个入库,一个出库--然后才是本身的出库
        //前段---使用了白条----那么前段需要入库,白条需要出库---销售单上的前段才可以出库--生成销货单
//        bean.useParent = selectStorage.productCode != orderitem.productCode
//        bean.orderItemSaleId = orderitem.id
//        bean.orderSaleId = orderitem.orderId
        bean.storageId = selectStorage.id
//        bean.bizDate = orderitem.bizDate
        return bean
    }

    /**提交货品**/

    fun save(v: View) {
        val item = selectOrderItemFlow.value
        if (item.id == 0L) {
            return T.showSnackbarShort(v, "请先选择商品")
        } else if (!TextUtils.isEmpty(item.finishTime)) {
            return T.showSnackbarShort(v, "此货品已分拣")
        }

        //拷贝一份出来--然后挂在到item上
        val list_leiji = multipe_weight_flow.value
//        val json = JSON.toJSONString(list_leiji)
//        val list_details = JSON.parseArray(json,ItemSaleDetail::class.java)
//        item.list_details = list_details //新拷贝的
        item.list_details = list_leiji.map { it.copy() } //新拷贝的

        //白条猪
//        if (item.pigFlag) {
        if (item.lotCtrl) {
            //1.查看是否有累计--有的话,携带上流水
            if (list_leiji.size > 0) { //有累计了--正常保存即可
                //重量
                item.actualWeight = sum_flow.value.toDouble()
                //数量
                item.actualQuantity = list_leiji
                    .map { it.actualCount }
                    .fold(BigDecimal.ZERO, BigDecimal::add).toDouble()



                item.list_details = list_leiji
            } else { //没有累计--那么就是0.5头或者1头的订单量
                //选择了批号了---那么构建一个累计类
                val leijiBean = buildPigLeijiBean() ?: return
                item.actualQuantity = leijiBean.actualCount.toDouble()
                item.actualWeight = leijiBean.actualWeight.toDouble()
                item.list_details = listOf(leijiBean)
            }
            //进行弹窗确认
            //1.获取称重单位
           val isweightunit =  WeightCheckUtils.isWeighUnit(item.transUomName)
            val message = if (isweightunit) {
                "数量:${item.actualQuantity}${item.trans2UomName},重量:${item.actualWeight}${item.transUomName},确认提交吗?"
            } else {
                "数量:${item.actualQuantity}${item.transUomName},重量:${item.actualWeight}${item.trans2UomName},确认提交吗?"
            }
            MaterialDialog(v.context).show {
                title(text = "注意")
//                message(text = "数量:${item.actualQuantity}${item.trans2UomName},重量:${item.actualWeight}${item.transUomName},确认提交吗?")
                message(text = message)
                positiveButton {
                    saveGoods(item)
                }
                negativeButton(text = "取消")
            }
        } else { //不是白条的情况
            if (item.isWeigh) {
                //1.判断设备是否连接
                if (!LScaleHelper.getInstance().isConnected) {
                    return T.showSnackbarShort(v, "请先连接秤")
                }
                val scaleDataBean = scaleDataFlow.value
                //设置重量
                val sum = sum_flow.value.toDouble()
                var curr_weight = scaleDataBean.scaleData.toDouble()
                if (curr_weight < sum) {
                    curr_weight = sum
                }
                item.actualWeight = curr_weight
//                if (item.hasDoubleUnit) {
//                    item.actualQuantity = item.transQty
//                }
                //如果是双单位--但不能是白条(白条的数量是进行选择的---那么是需要进行弹窗显示数量的
                if (item.hasDoubleUnit){ //这里不会是白条---白条的数量是不能手动录入的---白条是批次的数量

                    //获取哪个是称重的单位与值
                 val isWeightUnit =    WeightCheckUtils.isWeighUnit(item.transUomName)
                    val unit = if (isWeightUnit) item.trans2UomName else item.transUomName
                    val qty = if (isWeightUnit) item.trans2Qty else item.transQty

                    val pop =
                        PopNumberKeyboard.Builder(v.context as Activity).setArg1(unit)
                            .setArg2("${qty}")
//                        PopNumberKeyboard.Builder(v.context as Activity).setArg1(item.transUomName)
//                            .setArg2("${item.transQty}")
                            .setDecimalMode().setCallEnter { result ->
                                item.actualQuantity = result
                                //重量也是需要的
                                saveGoods(item)
                            }.build()
                    pop.showPop()
                }else{
                    saveGoods(item) //是称重,但不是双单位
                }
            } else { //非称重
                val pop =
                    PopNumberKeyboard.Builder(v.context as Activity).setArg1(item.transUomName)
                        .setArg2("${item.transQty}")
                        .setDecimalMode().setCallEnter { result ->
                            item.actualQuantity = result
                            //保存3---非称重保存
                            saveGoods(item)
                        }.build()
                pop.showPop()
            }
        }


    }

    //1.搜索白条的批次号
    fun showSearchLot(v: View) {
        val pop =
            PopNumberKeyboard.Builder(v.context as Activity).setArg1("批次选择")
                .setArg2("")
                .setDecimalMode().setCallStrEnter { content ->
                    //进行搜索
                    val index = adapterStorage.items.indexOfFirst { it.lotNo!!.contains(content) }
                    if (index != -1) {
                        //先滚动到对应位置
                        adapterStorage.recyclerView.scrollToPosition(index)
                        adapterStorage.setSelectPositions(index)
                    } else {
                        T.showShortCenter("未找到对应批次")
                    }
                }.build()
        pop.showPop()
    }

    /**具体提交货品**/

    fun saveGoods(item: OrderItemSaleBean) {
        viewModelScope.launch {
            sendUiState { LoadingState(true) }
            requestDataWithFlow(
                request = {
                    RetrofitUtil.getService().saveGoods(RetrofitUtil.buildRequestBodyByObj(item))
                },
                successCallback = {
                    T.showShortCenter("保存成功")
                    //进行替换
                    adapter[adapter.selectPosition] = it!!
                    selectOrderItemFlow.value = it
                    //进行打印
                    viewModelScope.launch(Dispatchers.IO) { //直接使用launch--那么当回调success时候,协程已经结束了,所以需要再次同样开启
                        it.list_details = item.list_details
                        repository.printLabel(it, it.orderSale!!)
                    }
                    //修改布局---将此货品放到最后
                    adapter.move(adapter.selectPosition, adapter.itemCount - 1)


                    //如果是白条--那么就更新现在的库存信息
//                    if (item.pigFlag) {
                    if (item.lotCtrl) {
                        resetWeightFlow()
                        storageList = it.list_storage ?: mutableListOf()
                        adapterStorage.submitList(storageList)
                        sendUiState { WeightStates.updateAvailableLotCount() }
                    }
                    calProgress()//保存成功---设置进度
                }, failCallback = { msg, code ->
                    T.showLongCenter(msg)
                    if (code == ERRORCODE_SORTED) { //已经分拣完了--本地进行更新
                        //手动虚拟赋值
                        item.finishTime = DateUtil.getDate_hms()
                        selectOrderItemFlow.value = item
                        adapter[adapter.selectPosition] = item
                    }
                })
        }


    }

    fun printContent(v: View) {
        val item = selectOrderItemFlow.value
        if (item.id == 0L) {
            T.showSnackbarShort(v, "请先选择货品")
            return
        }
        //不需要分拣完--也可以进行打印
//        if (TextUtils.isEmpty(item.finishTime)) {
//            T.showSnackbarShort(v, "请先完成分拣")
//            return
//        }
        //进行打印
        viewModelScope.launch(Dispatchers.IO) { //直接使用launch--那么当回调success时候,协程已经结束了,所以需要再次同样开启
            repository.printLabel(item, item.orderSale!!)
        }
    }

    @SuppressLint("CheckResult")
    fun printContentMult(v: View) {
        val item = selectOrderItemFlow.value
        if (item.id == 0L) {
            T.showSnackbarShort(v, "请先选择货品")
            return
        }
        //弹窗选择打印几份
        MaterialDialog(v.context).show {
            title(text = "打印")
            message(text = "一次多份打印")
            input(
                hint = "请输入要打印的份数",
                inputType = InputType.TYPE_CLASS_NUMBER
            ) { _, input ->
                val num = input.toString().toInt()
                viewModelScope.launch(Dispatchers.IO) {
                    //构建数据
                    val list_items = mutableListOf<OrderItemSaleBean>()
                    for (i in 0 until num) {
                        list_items.add(item)
                    }
                    repository.printLabels(null, list_items)
                }
            }
        }
    }

    fun yijianPrint(v: View) {
        val item = selectOrderItemFlow.value

        val list_items = adapter.list_multi_items
        if (list_items.isEmpty() && item.id == 0L) {
            T.showSnackbarShort(v, "请选打印项")
            return
        }

        //如果多选为空,就用选定的一个-----如果多选不为空,那么就使用多选的
        if (list_items.isEmpty()) {
            list_items.add(item)
        }
        MaterialDialog(v.context).show {
            title(text = "打印")
            message(text = "确定要打印吗?一共${list_items.size}条数据")
            positiveButton(text = "确定") {
                viewModelScope.launch {
                    repository.printLabels(null, list_items)
                    //取消多选
                    sendUiState { WeightStates.ClearMultiSelectState() }
                }
            }
            negativeButton(text = "取消") {}
        }
    }


    /**一键分拣**/
    fun yijianSort(v: View) {
        //1.先判断是否打开了多选
        if (adapter.list_multi_items.size == 0) {
            T.showSnackbarShort(v, "请打开多选,进行选择")
        } else {
            //2.一键分拣--所选货品必须都是未分拣的
            val count_finish = adapter.list_multi_items.count { !TextUtils.isEmpty(it.finishTime) }
            if (count_finish > 0) {
                T.showSnackbarShort(v, "一键分拣必须都是未分拣的货品")
            } else {
                val list_items = adapter.list_multi_items

                //一键分拣---所选里面不能有白条
//                val list_pig = list_items.filter { it.pigFlag }
                val list_pig = list_items.filter { it.lotCtrl }
                if (list_pig.isNotEmpty()) {
                    T.showSnackbarShort(v, list_pig[0].productName + "不支持一键分拣")
                    return
                }
                MaterialDialog(v.context).show {
                    title(text = "打印")
                    message(text = "确定要一键分拣吗?一共${list_items.size}条数据")
                    positiveButton(text = "确定") {
                        viewModelScope.launch {
                            sendUiState { LoadingState(true) }
                            requestDataWithFlow(
                                request = {
                                    RetrofitUtil.getService()
                                        .quickSort2(RetrofitUtil.buildRequestBodyByObj(adapter.list_multi_items))
                                },
                                successCallback = {
                                    T.showSnackbarShort(v, "提交成功")
                                    //更改状态
                                    adapter.list_multi_items.forEach {
                                        it.finishTime = DateUtil.getDate_hms()
                                        //手动设置错误
                                        if (it.isWeigh) {
                                            it.actualWeight = it.vAvailSalesBaseQty
                                        } else {
                                            it.actualQuantity = it.transQty
                                        }
                                    }
                                    //取消多选--让打印完再取消
//                                    sendUiState {WeightStates.ClearMultiSelectState() }
                                    //进行排序
                                    (adapter.items as MutableList).sortWith(compareBy<OrderItemSaleBean> { !it.finishTime.isNullOrBlank() }
                                        .thenBy { it.transQty })
                                    adapter.notifyDataSetChanged()


                                    //进行打印
                                    T.showSnackbarShort(v, "开始打印")
                                    viewModelScope.launch {
                                        repository.printLabels(null, list_items)
                                        //取消多选
                                        sendUiState { WeightStates.ClearMultiSelectState() }
                                    }
                                   calProgress()//一键分拣---设置进度

                                }, failCallback = { msg, code ->
                                    T.showSnackbarShort(v, msg)

                                })
                        }
                    }
                    negativeButton(text = "取消") {}
                }


            }

        }
    }

    /**重置分拣**/
//    fun resetSort(v: View) {
    fun resetSort(v: View,list_reset_items:List<OrderItemSaleBean>) {

//       val list_reset_items = adapter.list_multi_items
        //1.先判断是否打开了多选
//        if (adapter.list_multi_items.size == 0) {
        if (list_reset_items.size == 0) {
            T.showSnackbarShort(v, "请打开多选,进行选择")
        } else {
            //2.重置分拣--所选货品必须都是已分拣的
//            val count_unfinish = adapter.list_multi_items.count { TextUtils.isEmpty(it.finishTime) }
            val count_unfinish = list_reset_items.count { TextUtils.isEmpty(it.finishTime) }
            if (count_unfinish > 0) {
                T.showSnackbarShort(v, "重置分拣必须都是已分拣的货品")
            } else {
//                val list_items = adapter.list_multi_items
                MaterialDialog(v.context).show {
                    title(text = "打印")
                    message(text = "确定要重置分拣吗?一共${list_reset_items.size}条数据")
                    positiveButton(text = "确定") {
                        viewModelScope.launch {
                            sendUiState { LoadingState(true) }
                            requestDataWithFlow(
                                request = {
                                    RetrofitUtil.getService()
//                                        .resetSort2(RetrofitUtil.buildRequestBodyByObj(adapter.list_multi_items))
                                        .resetSort2(RetrofitUtil.buildRequestBodyByObj(list_reset_items))
                                },
                                successCallback = {
                                    T.showSnackbarShort(v, "重置成功")
                                    //更改状态
//                                    adapter.list_multi_items.forEach {
//                                        //手动复位
//                                        it.finishTime = null
//                                        it.actualWeight = null
//                                        it.actualQuantity = null
//                                    }

                                    list_reset_items.forEach {
                                        //手动复位
                                        it.finishTime = null
                                        it.actualWeight = null
                                        it.actualQuantity = null
                                    }
                                    //取消多选
                                    sendUiState { WeightStates.ClearMultiSelectState() }
                                    //进行排序
                                    (adapter.items as MutableList).sortWith(compareBy<OrderItemSaleBean> { !it.finishTime.isNullOrBlank() }
                                        .thenBy { it.transQty })
                                    adapter.notifyDataSetChanged()
                                    //如果包含白条的话,那么还需要更新批次信息
//                                    if (selectOrderItemFlow.value.pigFlag) {
                                    if (selectOrderItemFlow.value.lotCtrl) {
                                        resetWeightFlow()
                                        adapterStorage.submitList(it)
                                        sendUiState { WeightStates.updateAvailableLotCount() }
                                    }
                                    calProgress()//重置分拣---设置进度
                                }, failCallback = { msg, code ->
                                    T.showSnackbarShort(v, msg)
                                })
                        }
                    }
                    negativeButton(text = "取消") {}
                }


            }

        }
    }

    /**展示流水**/
    fun showFlowDetail(v: View) {
        val item = selectOrderItemFlow.value
        if (item.id == 0L) {
            return T.showSnackbarShort(v, "请先选择商品")
        }
//        if (item.pigFlag) {
        if (item.lotCtrl) {
            //白条---显示批次,主存量,辅存量,实际重量
            val pop = PopFlowDetailPig.Builder(v.context)
                .setList(ArrayList(multipe_weight_flow.value))
                .setGoodsName(item.productName!!)
                .setUnit(item.transUomName!!)
                .setDeleteCallback { _, list ->
                    multipe_weight_flow.value = list
                    adapterSelected.submitList(list)
                }
                .build()
            pop.show_center(v.context as Activity)
        } else {
            //非白条---只显示实际重量
            val pop = PopFlowDetail.Builder(v.context)
                .setList(ArrayList(multipe_weight_flow.value.map { it.actualWeight.toString() }))
                .setGoodsName(item.productName!!)
                .setUnit(item.transUomName!!)
                .setDeleteCallback { _, list ->
                    //根据剩余的weight字符串重新构建LeijiBean列表
                    multipe_weight_flow.value = list.map {
                        ItemSaleDetail(actualWeight = BigDecimal(it))
                    }.toMutableList()
                }
                .build()
            pop.show_center(v.context as Activity)
        }
    }

    @SuppressLint("SuspiciousIndentation")
    fun requestDeail() {
        viewModelScope.launch {
            sendUiState { LoadingState(true) }

            val list_item_ids = pojo.list_items?.map { it.id.toString() }?.joinToString(",") ?: ""
            requestDataWithFlow(
//                request = { RetrofitUtil.getService().list_goods_detail(pojo.query_date!!,pojo.productCode!!) },
                request = { RetrofitUtil.getService().list_goods_detail(list_item_ids) },
                successCallback = { list_items ->
                    val list_result =
                        list_items!!.sortedWith(compareBy<OrderItemSaleBean> { !it.finishTime.isNullOrBlank() }
                            .thenBy { it.transQty }).toMutableList()
                    //做排序
                    adapter.submitList(list_result)
                    list_data = list_result
                    sendUiState { WeightStates.SwpLoadFinish() }
                    calProgress()//设置初始进度
                })
        }
    }

    fun requestStorage() {
//        val item = selectOrderItemFlow.value
//        if (item.productCode.isNullOrEmpty()){
//            T.showShortCenter("请先选择货品!")
//        }

        requestDataWithFlow(
//            request = { RetrofitUtil.getService().list_storage(item.productCode!!) },
            request = { RetrofitUtil.getService().list_storage(pojo.productCode!!,pojo.cutProduct) },
            successCallback = { list_items ->
                val list_result = list_items?.sortedWith(compareBy { it.lotNo }) ?: emptyList()
                //做排序
                adapterStorage.submitList(list_result)
                storageList = list_result

                sendUiState { WeightStates.SwpLoadFinish() }
                sendUiState { WeightStates.updateAvailableLotCount() }

            })

    }

    fun connect(device: BluetoothDevice) = repository.connect(device).onEach {
        sendUiState { WeightStates.ScaleState(it) }
    }.launchIn(viewModelScope)

    fun registerScaleDataCallback() = repository.registerScaleDataCallback().onEach {
        sendUiState { WeightStates.ScaleState(it) }
    }.launchIn(viewModelScope)

    fun tare(v: View) = repository.tare()
    fun zero(v: View) = repository.zero()
    fun setPeel(v: View) {
        if (TextUtils.isEmpty(selectOrderItemFlow.value.productName)) {
            T.showShortCenter("请先选择商品")
        } else {
            repository.setPeel(v, selectOrderItemFlow.value.transUomName)
        }
    }

    sealed class WeightStates {
        class SwpLoadFinish : MainState
        class ScaleState(val code: Int) : MainState
        class ClearMultiSelectState() : MainState
        class updateAvailableLotCount() : MainState


    }

}