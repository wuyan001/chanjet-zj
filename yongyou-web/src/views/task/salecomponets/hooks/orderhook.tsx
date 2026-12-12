import { onMounted, reactive, ref } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";
import { http } from "@/utils/http";
import { message } from "@/utils/message";

export function useOrderHook() {
  const columns: TableColumnList = [
    {
      //用来放树形结构的折叠符号
      width: 40,
      align: "center"
    },

    {
      type: "selection",
      width: 60,
      align: "center",
      selectable: row => !row.synced
    },
    {
      type: "index",
      label: "序号",
      align: "left",
      width: 60
    },
    {
      label: "客户名称",
      prop: "soldToCustName",
      width: 220,
      showOverflowTooltip: true,
      align: "left"
    },
    {
      label: "单据编码",
      prop: "code",
      width: 160,
      align: "left",
      showOverflowTooltip: true
    },
    {
      label: "单据来源",
      prop: "documentOrigin",
      width: 110,
      align: "center",
      cellRenderer: ({ row }) => {
        if (row.documentOrigin === "MANUAL_WEB") {
          return (
            <el-tag size="small" type="success">
              Web手工
            </el-tag>
          );
        }
        if (row.documentOrigin === "MANUAL_ANDROID") {
          return (
            <el-tag size="small" type="warning">
              移动端
            </el-tag>
          );
        }
        return (
          <el-tag size="small" type="info">
            好业财同步
          </el-tag>
        );
      }
    },
    {
      label: "品种数",
      prop: "count",
      width: 90
    },
    // {
    //   label: "非标品",
    //   prop: "countWeight",
    //   width: 90
    // },
    // {
    //   label: "标品",
    //   prop: "countNoWeight",
    //   width: 90
    // },
    {
      label: "仓库",
      prop: "warehouseName",
      width: 140,
      showOverflowTooltip: true
    },
    {
      label: "单据日期",
      prop: "bizDate",
      align: "left",
      width: 160
    },
    {
      label: "配送线路",
      align: "left",
      width: 120,
      showOverflowTooltip: true,
      prop: "pathName"
    },
    {
      label: "框号",
      align: "left",
      width: 60,

      formatter: row => {
        if (row.index2) {
          return String(row.index2).padStart(3, "0");
        }
      }
    },
    {
      label: "分拣进度",
      align: "left",
      width: 100,

      // prop:"finishCount",
      formatter: row => row.finishCount.toString() + " / " + row.count
    },
    {
      label: "同步Chanjet",
      align: "left",
      width: 100,

      cellRenderer: ({ row }) => (
        <div>
          {row.finishCount === row.count ? (
            row.synced ? (
              <el-button type="primary" link size="small">
                已同步
              </el-button>
            ) : (
              // row.retryCount> 0?(<san>111</san>):(<span>222</span>)
              // onConfirm={() => syncOrder(row)}
              // onConfirm={() => debounce(syncOrder(row), 1000, true)}
              <el-popconfirm
                title="手动同步NC？"
                onConfirm={() => syncOrder(row)}
              >
                {{
                  reference: () => (
                    <el-button type="danger" link size="small">
                      {row.retryCount > 0 ? "同步失败" : "未同步"}
                    </el-button>
                  )
                }}
              </el-popconfirm>
            )
          ) : (
            <span></span>
          )}
        </div>
      )
    },
    // {
    //   label: "任务匹配",
    //   align: "left",
    //   width: 100,
    //
    //   formatter: row => "自主认领"
    // },
    // {
    //   label: "销售类型",
    //   prop: "bizTypeName",
    //   align: "left",
    // },
    // {
    //   label: "票据",
    //   prop: "expenseNoteTypeEnum",
    //   align: "left",
    // },
    {
      label: "操作",
      width: 100,
      slot: "operation"
    }
  ];
  // const start_date = dayjs().subtract(7, 'day').format("YYYY-MM-DD")
  const start_date = dayjs().format("YYYY-MM-DD");
  const end_date = dayjs().add(1, "day").format("YYYY-MM-DD");
  const form = reactive({
    date: [start_date, end_date],
    soldToCustName: "",
    orderCode: "",
    pathName: "",
    warehouseName: "",
    synced: -1, // -1:全部 0:未同步 1:已同步
    documentOrigin: "" // "":全部 HYC_PULL:好业财同步 MANUAL_WEB:Web手工 MANUAL_ANDROID:移动端
  });
  const canManualCreate = ref(false);
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 100,
    pageSizes: [100, 150, 200, 300, 400],
    currentPage: 1,
    size: "small"
  });
  const loading = ref(false);
  const list_data = ref([]);
  const loadCreateConfig = async () => {
    try {
      const res = await http.get<any, any>("/ordersale/createConfig");
      if (res.code === 200 && res.data) {
        canManualCreate.value = Boolean(res.data.supported);
      }
    } catch {
      canManualCreate.value = false;
    }
  };
  onMounted(() => {
    loadCreateConfig();
    onSearch(true);
  });
  let lastClickTime2 = 0;
  const onSearch = async (syncChanjet: boolean = false) => {
    if (Date.now() - lastClickTime2 < 1000) {
      //重复点击
      console.log("拦截---重复点击上传");
      lastClickTime2 = Date.now();
      return;
    }
    lastClickTime2 = Date.now();

    loading.value = true;
    const { data, msg } = await http.get<any, any>("/ordersale/list", {
      params: {
        currentPage: pagination.currentPage,
        pageSize: pagination.pageSize,
        startDate: form.date ? form.date[0] : "",
        endDate: form.date ? form.date[1] : "",
        soldToCustName: form.soldToCustName,
        pathName: form.pathName,
        orderCode: form.orderCode,
        warehouseName: form.warehouseName,
        synced: form.synced,
        documentOrigin: form.documentOrigin,
        syncChanjet: syncChanjet
      }
    });
    if (msg) {
      message(msg, { type: "error" });
    }
    pagination.total = data.total;
    pagination.pageSize = data.size;
    //进行排序，将pathname为null的排在前面
    list_data.value = data.records;
    list_data.value.sort((a, b) => {
      if (a.pathName === null) {
        return -1;
      }
      if (b.pathName === null) {
        return 1;
      }
      return 0;
    });
    loading.value = false;
  };

  let lastClickTime = 0;
  function syncOrder(row): any {
    if (Date.now() - lastClickTime < 1000) {
      //重复点击
      console.log("拦截---重复点击上传");
      lastClickTime = Date.now();
      return;
    }
    lastClickTime = Date.now();
    //需要做防抖处理
    loading.value = true;
    http
      .get<any, any>("/ordersale/syncOrder", {
        params: { orderSaleId: row.id }
      })
      .then(res => {
        if (res.code == 200) {
          row.synced = true;
          message(res.data, { type: "success" });
        } else {
          message(res.msg, { type: "error" });
        }
      })
      .finally(() => {
        loading.value = false;
      });
  }

  return {
    columns,
    onSearch,
    loading,
    list_data,
    pagination,
    form,
    canManualCreate
  };
}
