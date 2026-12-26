import { ref, onMounted, computed, watch, h, defineComponent } from "vue";
import dayjs from "dayjs";
import { ElCheckbox, ElMessageBox } from "element-plus";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { useDetail } from "@/utils/routerskip";

const round2 = (val: number) => Math.round((Number(val) || 0) * 100) / 100;
//值为 0 时单元格显示空白, 计算时仍按 0 处理
const zeroToEmpty = (val: any) => (Number(val) ? Number(val) : undefined);

export function useHook() {
  const time = dayjs().format("YYYYMMDD");
  //单据创建日期设置: 1-默认(当天日期) 2-第二天
  const pushDateType = ref(1);
  //依据系统设置计算新建单据的默认日期,预计到货日期取单据日期第二天
  const buildDefaultDates = () => {
    const base = dayjs().add(pushDateType.value === 2 ? 1 : 0, "day");
    return {
      bizDate: base.format("YYYY-MM-DD"),
      expectedDeliveryDate: base.add(1, "day").format("YYYY-MM-DD")
    };
  };
  //读取系统设置中的单据创建日期类型
  const loadSystemSetting = async () => {
    try {
      const res = await http.get<any, any>("/systemSetting/getSystemSetting");
      pushDateType.value = Number(res.data?.pushDateType) === 2 ? 2 : 1;
    } catch {
      pushDateType.value = 1;
    }
  };
  const loading = ref(false);
  const submitting = ref(false);
  const { route, router } = useDetail();
  //路由参数: -1 表示新建, 其他值表示编辑已有单据
  const currentOrderId = ref(Number(route.params.orderId) || -1);
  const isEdit = computed(() => currentOrderId.value !== -1);
  const list_items = ref<any[]>([]);
  const list_customer = ref([]);
  const list_warehouse = ref([]);
  const order = ref<any>({
    code: "SO-" + time + "-001",
    ...buildDefaultDates(),
    sum: 0,
    comments: "中间件创建"
  });
  const onAdd = () => {
    list_items.value.push({
      _rid: Date.now() + Math.random(),
      transQty: 0,
      amount: 0
    });
  };
  onMounted(async () => {
    await loadSystemSetting();
    if (!isEdit.value) resetNewOrder();
    await onSearch();
    await loadPage();
  });
  //同一标签页切换到其他单据时重新加载
  watch(
    () => route.params.orderId,
    val => {
      const id = Number(val) || -1;
      if (id === currentOrderId.value) return;
      currentOrderId.value = id;
      if (id === -1) resetNewOrder();
      loadPage();
    }
  );
  const onSearch = async () => {
    loading.value = true;
    //默认增加20个
    for (let i = 0; i < 20; i++) {
      onAdd();
    }
    const req1 = http.get<any, any>("/org/list2");
    const req2 = http.get<any, any>("/warehouse/list2");
    const [res1, res2] = await Promise.all([req1, req2]);
    list_customer.value = res1.data;
    list_warehouse.value = res2.data;
    loading.value = false;
  };
  // const selectItemWarehouse = (row, code) => {
  //   const customer = list_warehouse.value.find(item => item.code == code);
  //   //清空选择时避免 customer 为空报错
  //   row.warehouseName = customer ? customer.name : "";
  //   row.warehouseCode = customer ? customer.code : "";
  // };
  const list_goods_items = ref<any[]>([]);
  //远程搜索结果会被下次搜索覆盖, 缓存已搜索过的货品, 保证已选行数据不丢失
  const goodsCache = new Map<string, any>();
  const loading_goods_search = ref(false);
  const searchGoods = async val => {
    if (val && val.length > 0) {
      loading_goods_search.value = true;
      const { data } = await http.get<any, any>("/goods/listByName", {
        params: {
          goodsName: val
        }
      });
      list_goods_items.value = data;
      data.forEach(item => goodsCache.set(item.code, item));
      loading_goods_search.value = false;
    }
  };
  const findGoods = (code: string) =>
    goodsCache.get(code) ||
    list_goods_items.value.find(item => item.code == code);
  //把后端已保存的明细转换为可编辑的表格行
  const toEditRow = (item: any) => {
    const goods = findGoods(item.productCode);
    const multiUomEnabled = goods
      ? (goods.multiUomEnabled ?? goods.isMultiUomEnabled ?? false)
      : false;
    const conversionRate = goods ? Number(goods.auxUomConversionRate) || 1 : 1;
    const price = Number(item.netPriceWithTax) || 0;
    //已保存的成交单位与辅单位一致时, 认为是辅计量
    const uomType =
      multiUomEnabled &&
      item.transUomName &&
      item.transUomName === goods?.auxUomName
        ? "aux"
        : "base";
    return {
      _rid: Date.now() + Math.random(),
      goodsCode: item.productCode,
      productCode: item.productCode,
      productName: item.productName,
      productSpecNo: item.productSpecNo,
      //是否批次管理, 提交时需要带上(单据行 bean 字段名为 lotCtrl)
      lotCtrlEnabled: !!item.lotCtrl,
      lotCtrl: !!item.lotCtrl,
      multiUomEnabled,
      baseUomName:
        item.productBaseUomName ||
        goods?.baseUomName ||
        item.transUomName ||
        "",
      auxUomName: goods?.auxUomName || "",
      conversionRate,
      uomType,
      transUomName: item.transUomName || item.productBaseUomName || "",
      transQty: Number(item.transQty) || 0,
      price,
      //主计量单价, 切换单位时用它重新计算单价
      basePrice: uomType === "aux" ? round2(price / conversionRate) : price,
      amount: Number(item.netAmountWithTax) || 0,
      warehouseCode: item.warehouseCode || "",
      warehouseName: item.warehouseName || ""
    };
  };
  //金额 = 单价 x 数量
  const recalcRow = (row: any) => {
    row.amount = round2((Number(row.price) || 0) * (Number(row.transQty) || 0));
  };
  //主计量单价不变, 辅计量单价 = 主计量单价 x 换算率
  const calcRowPrice = (row: any) => {
    const basePrice = Number(row.basePrice) || 0;
    if (row.uomType === "aux") {
      row.price = round2(basePrice * (Number(row.conversionRate) || 1));
    } else {
      row.price = basePrice;
    }
    recalcRow(row);
  };
  const selectGoods = (code, row) => {
    const goods = findGoods(code);
    if (!goods) {
      //清空货品时, 一并清掉本行的货品信息
      if (!code) {
        row.productCode = "";
        row.productName = "";
        row.productSpecNo = "";
        row.lotCtrlEnabled = false;
        row.lotCtrl = false;
        row.multiUomEnabled = false;
        row.baseUomName = "";
        row.auxUomName = "";
        row.conversionRate = 1;
        row.uomType = "base";
        row.transUomName = "";
        row.basePrice = 0;
        row.price = undefined;
        row.amount = 0;
      }
      return;
    }
    //后端 boolean 字段可能输出为 multiUomEnabled / isMultiUomEnabled
    const multiUomEnabled =
      goods.multiUomEnabled ?? goods.isMultiUomEnabled ?? false;
    //后端 boolean 字段可能输出为 lotCtrlEnabled / isLotCtrlEnabled
    const lotCtrlEnabled =
      goods.lotCtrlEnabled ?? goods.isLotCtrlEnabled ?? false;
    row.goodsCode = goods.code;
    row.productCode = goods.code;
    row.productName = goods.name;
    row.productSpecNo = goods.specNo;
    //是否批次管理, 提交时需要带上(单据行 bean 字段名为 lotCtrl)
    row.lotCtrlEnabled = lotCtrlEnabled;
    row.lotCtrl = lotCtrlEnabled;
    row.multiUomEnabled = multiUomEnabled;
    row.baseUomName = goods.baseUomName;
    row.auxUomName = goods.auxUomName;
    //辅单位/主单位, 单计量时为 1
    row.conversionRate = Number(goods.auxUomConversionRate) || 1;
    //多计量默认主计量
    row.uomType = "base";
    row.transUomName = goods.baseUomName;
    //基础零售价是主计量单价, 没有时取最近销售价
    row.basePrice =
      // Number(goods.baseUomRetailPrice) || Number(goods.lastSalePrice) || 0;
      Number(goods.lastSalePrice) || Number(goods.baseUomRetailPrice) || 0;
    if (row.transQty == null) row.transQty = 0;
    if (!row.warehouseCode && goods.defaultWarehouseCode) {
      row.warehouseCode = goods.defaultWarehouseCode;
      row.warehouseName = goods.defaultWarehouseName;
    }
    calcRowPrice(row);
  };
  //切换单位: 数量不换算, 只重算单价和金额
  const changeUom = (row, uomType) => {
    row.uomType = uomType;
    row.transUomName = uomType === "aux" ? row.auxUomName : row.baseUomName;
    calcRowPrice(row);
  };
  //获取当天可用的单据编码
  const loadNextCode = async () => {
    try {
      const { data } = await http.get<any, any>("/ordersale/nextCode");
      if (data) order.value.code = data;
    } catch {
      //获取失败时保留默认编码
    }
  };
  //新建单据时重置页面数据
  const resetNewOrder = () => {
    list_items.value = [];
    //当前页面内重置时保留已选择的仓库, 退出页面后不保存
    const { warehouseCode, warehouseName } = order.value || {};
    order.value = {
      code: "SO-" + time + "-001",
      ...buildDefaultDates(),
      ...(warehouseCode ? { warehouseCode, warehouseName } : {}),
      sum: 0,
      comments: "中间件创建"
    };
  };
  //编辑时批量查询货品, 补全单位/换算率等
  const loadGoodsByCodes = async (codes: string[]) => {
    const list_codes = codes.filter(code => !!code);
    if (list_codes.length == 0) return;
    try {
      const { data } = await http.get<any, any>("/goods/listByCodes", {
        params: { codes: list_codes.join(",") }
      });
      if (!data) return;
      data.forEach(item => goodsCache.set(item.code, item));
      //让货品下拉框能显示已选货品的名称
      list_goods_items.value = Array.from(goodsCache.values());
    } catch {
      //查询失败时仍可编辑基础字段
    }
  };
  //编辑模式: 载入单据与明细
  const loadOrder = async () => {
    loading.value = true;
    try {
      const { data } = await http.get<any, any>("/ordersale/getById", {
        params: { orderId: currentOrderId.value }
      });
      if (!data) return;
      order.value = {
        id: data.id,
        code: data.code,
        bizDate: data.bizDate,
        expectedDeliveryDate: data.expectedDeliveryDate,
        sum: Number(data.netAmountWithTax) || 0,
        comments: data.comments,
        soldToCustCode: data.soldToCustCode,
        soldToCustName: data.soldToCustName,
        warehouseCode: data.warehouseCode,
        warehouseName: data.warehouseName
      };
      const items = data.list_items || [];
      await loadGoodsByCodes(items.map(item => item.productCode));
      list_items.value = items.map(item => toEditRow(item));
    } catch {
      //请求拦截器已提示错误信息
    } finally {
      loading.value = false;
    }
  };
  //依据路由参数加载页面: -1 新建, 其他为编辑
  const loadPage = async () => {
    if (isEdit.value) {
      await loadOrder();
    } else {
      await loadNextCode();
    }
  };
  //过滤掉货品为空的行
  const getValidItems = () =>
    list_items.value.filter(row => row.productCode || row.productName);
  //校验单据与明细
  const validateOrder = (items: any[]) => {
    const errors: string[] = [];
    if (!order.value.code) errors.push("单据编码不能为空");
    if (!order.value.bizDate) errors.push("单据日期不能为空");
    if (!order.value.expectedDeliveryDate) errors.push("交付日期不能为空");
    if (!order.value.soldToCustCode) errors.push("客户名称不能为空");
    if (!order.value.warehouseCode) errors.push("仓库名称不能为空");
    if (items.length == 0) {
      errors.push("请至少添加一个货品");
      return errors;
    }
    items.forEach((row, index) => {
      const name = row.productName || row.productCode;
      const rowNo = index + 1;
      const qty = Number(row.transQty) || 0;
      const price = Number(row.price) || 0;
      const amount = Number(row.amount) || 0;
      if (!(qty > 0)) {
        errors.push(`第${rowNo}行(${name}) 数量不能为空`);
      }
      if (!(price > 0)) {
        errors.push(`第${rowNo}行(${name}) 单价不能为空`);
      }
      //数量与单价都正常时, 金额必须大于 0
      if (qty > 0 && price > 0 && !(amount > 0)) {
        errors.push(`第${rowNo}行(${name}) 金额不能为空`);
      }
    });
    return errors;
  };
  //提交/保存确认弹窗: 带"在好业财创建销售订单"勾选框
  //返回 true/false 表示是否同步, 返回 null 表示取消
  const openSubmitConfirm = async (
    text: string,
    title: string,
    confirmText: string
  ) => {
    const state = { syncCjt: false };
    const ConfirmContent = defineComponent({
      setup() {
        const checked = ref(false);
        return () =>
          h("div", null, [
            h("div", null, text),
            h(
              "div",
              { style: "margin-top: 10px" },
              h(
                ElCheckbox,
                {
                  modelValue: checked.value,
                  "onUpdate:modelValue": (val: boolean) => {
                    checked.value = !!val;
                    state.syncCjt = !!val;
                  }
                },
                () => "在畅捷通创建销售订单"
              )
            )
          ]);
      }
    });
    try {
      await ElMessageBox.confirm(h(ConfirmContent), title, {
        confirmButtonText: confirmText,
        cancelButtonText: "取消",
        type: "warning"
      });
      return state.syncCjt;
    } catch {
      //取消提交
      return null;
    }
  };
  const submitOrder = async () => {
    const items = getValidItems();
    const errors = validateOrder(items);
    if (errors.length > 0) {
      ElMessageBox.alert(errors.join("<br/>"), "校验未通过", {
        confirmButtonText: "知道了",
        dangerouslyUseHTMLString: true,
        type: "warning"
      }).catch(() => {});
      return;
    }
    const total = round2(
      items.reduce((sum, row) => sum + (Number(row.amount) || 0), 0)
    );
    const syncCjt = await openSubmitConfirm(
      isEdit.value
        ? `确定保存单据 ${order.value.code} 的修改吗？共 ${items.length} 个货品，合计金额 ${total.toFixed(2)} 元。`
        : `单据 ${order.value.code} 共 ${items.length} 个货品，合计金额 ${total.toFixed(2)} 元，确认提交吗？`,
      isEdit.value ? "保存确认" : "提交确认",
      isEdit.value ? "确认保存" : "确认提交"
    );
    if (syncCjt === null) {
      //取消
      return;
    }
    //新建单据: 确认后重新获取一次最新编码, 始终使用最新编码(防止两人同时打开页面生成相同编码)
    if (!isEdit.value) {
      await loadNextCode();
    }
    const payload = {
      //是否先在畅捷通创建销售订单
      syncCjt: syncCjt,
      //有 id 时后端走修改, 没有时新增
      id: isEdit.value ? currentOrderId.value : null,
      code: order.value.code,
      bizDate: order.value.bizDate,
      expectedDeliveryDate: order.value.expectedDeliveryDate,
      comments: order.value.comments,
      soldToCustCode: order.value.soldToCustCode,
      soldToCustName: order.value.soldToCustName,
      warehouseCode: order.value.warehouseCode,
      warehouseName: order.value.warehouseName,
      count: items.length,
      netAmountWithTax: total.toFixed(2),
      list_items: items.map(row => ({
        productCode: row.productCode,
        productName: row.productName,
        productSpecNo: row.productSpecNo,
        productBaseUomName: row.baseUomName,
        transUomName: row.transUomName,
        transQty: Number(row.transQty) || 0,
        price: Number(row.price) || 0,
        netPriceWithTax: Number(row.price) || 0,
        netAmountWithTax: (Number(row.amount) || 0).toFixed(2),
        lotCtrl: !!row.lotCtrl,
        warehouseCode: row.warehouseCode || order.value.warehouseCode,
        warehouseName: row.warehouseName || order.value.warehouseName
      }))
    };
    submitting.value = true;
    try {
      await http.post<any, any>("/ordersale", { data: payload });
      const tip = syncCjt ? "，并已与畅捷通同步创建销售订单" : "";
      if (isEdit.value) {
        message(`保存成功，共 ${items.length} 个货品${tip}`, {
          type: "success"
        });
        //保存后回到单据列表
        router.push("/task/sale");
        return;
      }
      message(`提交成功，共 ${items.length} 个货品${tip}`, { type: "success" });
      list_items.value = [];
      await loadNextCode();
    } catch {
      //请求拦截器已提示错误信息
    } finally {
      submitting.value = false;
    }
  };
  const columns: TableColumnList = [
    {
      label: "序号",
      type: "index",
      width: 80,
      align: "center"
    },
    {
      label: "货品名称",
      // prop: "name",
      width: 220,
      showOverflowTooltip: true,
      cellRenderer: ({ row }) => (
        <div>
          <el-select
            v-model={row.goodsCode}
            size="small"
            loading={loading_goods_search.value}
            placeholder=""
            clearable
            reserve-keyword
            filterable
            remote
            remote-method={searchGoods}
            onChange={val => selectGoods(val, row)}
          >
            {list_goods_items.value.map(item => {
              return (
                <el-option key={item.id} label={item.name} value={item.code} />
              );
            })}
          </el-select>
        </div>
      )
    },
    {
      label: "规格",
      prop: "productSpecNo",
      width: 110,
      showOverflowTooltip: true
    },
    {
      label: "单位",
      width: 120,
      cellRenderer: ({ row }) => (
        <div>
          {row.multiUomEnabled ? (
            <el-select
              v-model={row.uomType}
              size="small"
              placeholder="请选择"
              onChange={val => changeUom(row, val)}
            >
              <el-option key="base" label={row.baseUomName} value="base" />
              <el-option key="aux" label={row.auxUomName} value="aux" />
            </el-select>
          ) : (
            <span>{row.transUomName}</span>
          )}
        </div>
      )
    },
    {
      label: "数量",
      width: 130,
      cellRenderer: ({ row }) =>
        row.productCode ? (
          <el-input-number
            onkeydown={e => {
              if (e.key == "Enter") {
                e.preventDefault();
                onAdd();
              }
            }}
            class="product-code-input"
            modelValue={zeroToEmpty(row.transQty)}
            onUpdate:modelValue={val => {
              row.transQty = Number(val) || 0;
              recalcRow(row);
            }}
            size="small"
            min={0}
            controls={false}
            style={{ width: "100%" }}
          />
        ) : null
    },
    {
      label: "单价",
      width: 130,
      cellRenderer: ({ row }) =>
        row.productCode ? (
          <el-input-number
            modelValue={zeroToEmpty(row.price)}
            onUpdate:modelValue={val => {
              row.price = Number(val) || 0;
              recalcRow(row);
            }}
            size="small"
            min={0}
            precision={2}
            controls={false}
            style={{ width: "100%" }}
          />
        ) : null
    },
    {
      label: "金额",
      width: 110,
      cellRenderer: ({ row }) =>
        row.productCode ? (
          <span>{(Number(row.amount) || 0).toFixed(2)}</span>
        ) : null
    },
    // {
    //   label: "仓库",
    //   width: 260,
    //   cellRenderer: ({ row }) => (
    //     <div>
    //       <el-select
    //         size="small"
    //         v-model={row.warehouseCode}
    //         clearable
    //         onChange={val => selectItemWarehouse(row, val)}
    //         placeholder="请选择"
    //       >
    //         {list_warehouse.value.map(item => {
    //           return (
    //             <el-option key={item.id} label={item.name} value={item.code} />
    //           );
    //         })}
    //       </el-select>
    //     </div>
    //   )
    // },
    {
      label: "操作",
      width: 150,
      slot: "operation",
      fixed: "right"
    }
  ];
  //单据金额 = 所有行金额之和
  const totalAmount = computed(() =>
    list_items.value.reduce((sum, row) => sum + (Number(row.amount) || 0), 0)
  );
  watch(
    totalAmount,
    val => {
      order.value.sum = round2(val);
    },
    { immediate: true }
  );

  return {
    order,
    onAdd,
    loading,
    submitting,
    isEdit,
    list_items,
    list_customer,
    list_warehouse,
    onSearch,
    submitOrder,
    columns
  };
}
