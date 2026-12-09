import { onMounted, reactive, ref } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import { ElMessageBox } from "element-plus";

export function useHook() {
  const columns: TableColumnList = [
    {
      type: "selection",
      label: "-",
      width: 60,
      selectable: row => {
        return !row.otherInTime;
      }
    },
    {
      type: "index",
      label: "序号",
      width: 60
    },
    {
      label: "客户名称",
      prop: "soldToCustName",
      align: "left",
      width: 160,
      showOverflowTooltip: true
    },
    {
      label: "货品名称",
      prop: "itemSaleBean.productName",
      align: "left",
      width: 160,
      showOverflowTooltip: true
    },
    {
      label: "货品规格",
      prop: "itemSaleBean.productSpecNo",
      width: 70,
      align: "left"
    },

    {
      label: "订货量",
      prop: "itemSaleBean.transQty",
      width: 90,
      align: "left"
    },

    {
      label: "单价",
      prop: "itemSaleBean.price",
      align: "left",
      width: 60
    },
    {
      label: "单位",
      prop: "itemSaleBean.transUomName",
      width: 60,

      align: "left"
    },
    {
      label: "母件名称",
      align: "left",
      width: 160,
      prop: "productName"
    },
    {
      label: "批次号",
      align: "left",
      width: 140,
      prop: "lotNo"
    },
    {
      label: "过称重量",
      align: "left",
      width: 90,
      prop: "actualWeight"
    },
    {
      label: "过称数量",
      align: "left",
      width: 90,
      prop: "actualCount"
    },
    {
      label: "同步",
      align: "left",
      prop: "otherInTime",
      width: 100,

      cellRenderer: ({ row }) => (
        <div>
          {row.otherInTime ? (
            <el-button type="primary" link size="small">
              已同步
            </el-button>
          ) : (
            <el-popconfirm
              title="手动同步其他入库单？"
              onConfirm={() => syncOrder([row])}
            >
              {{
                reference: () => (
                  <el-button type="danger" link size="small">
                    未同步
                  </el-button>
                )
              }}
            </el-popconfirm>
          )}
        </div>
      )
    }
    // {
    //   label: "操作",
    //   width: 100,
    //   slot: "operation"
    // }
  ];
  // const start_date = dayjs().subtract(7, 'day').format("YYYY-MM-DD")
  const start_date = dayjs().format("YYYY-MM-DD");
  const form = reactive({
    date: start_date,
    orderSaleCode: "",
    soldToCustName: "",
    productName: ""
  });
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 100,
    pageSizes: [100, 200, 300, 350, 400],
    currentPage: 1,
    size: "small"
  });
  const loading = ref(false);
  const list_data = ref([]);
  onMounted(() => {
    onSearch();
  });

  const onSearch = async () => {
    loading.value = true;
    http
      .get<any, any>("/cut/list", {
        params: {
          currentPage: pagination.currentPage,
          pageSize: pagination.pageSize,
          bizDate: form.date,
          soldToCustName: form.soldToCustName,
          orderSaleCode: form.orderSaleCode,
          originalProductName: form.productName
        }
      })
      .then(res => {
        if (res.code == 200) {
          pagination.total = res.data.total;
          pagination.pageSize = res.data.size;
          list_data.value = res.data.records;
        } else {
          message(res.data.msg, { type: "error" });
        }
      })
      .finally(() => (loading.value = false));
  };

  let lastClickTime = 0;
  const syncOrder = list_details => {
    // if (list_select.value.length == 0) {
    if (list_details.length == 0) {
      return message("请选择商品!", { type: "warning" });
    }
    //做一个确认框
    ElMessageBox.confirm("确定生成其他入库单吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消"
    }).then(() => {
      // const list_detail_ids = list_select.value.map(item => item.id).join(",");
      const list_detail_ids = list_details.map(item => item.id).join(",");

      if (Date.now() - lastClickTime < 1000) {
        //重复点击
        lastClickTime = Date.now();
        return;
      }
      lastClickTime = Date.now();
      //需要做防抖处理
      loading.value = true;
      http
        .get<any, any>("/cut/pushOtherInOrder", {
          params: { otherIds: list_detail_ids }
        })
        .then(res => {
          if (res.code == 200) {
            // row.synced = true;

            const time = dayjs().format("YYYY-MM-DD HH:MM:SS");
            // list_select.value.forEach(detail => {
            list_details.forEach(detail => {
              detail.otherInTime = time;
            });
            message(res.data, { type: "success" });
          } else {
            message(res.msg, { type: "error" });
          }
        })
        .finally(() => {
          loading.value = false;
        });
    });
  };
  return {
    columns,
    onSearch,
    loading,
    list_data,
    pagination,
    form,
    syncOrder
  };
}
