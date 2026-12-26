import { onMounted, reactive, ref } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";
import { ElMessageBox } from "element-plus";
import { http } from "@/utils/http";
import { message } from "@/utils/message";

export function useOrderHook() {
  const columns: TableColumnList = [
    {
      //用来放树形结构的折叠符号
      width: 40,
      fixed: "left",
      align: "center"
    },

    {
      type: "selection",
      width: 60,
      fixed: "left",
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
      fixed: "left",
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
      label: "品种数",
      prop: "count",
      width: 90
    },
    {
      label: "来源",
      prop: "sourceType",
      width: 100,
      align: "left",
      //0:手工创建  其余:畅捷通(好业财)请求
      formatter: row => (row.sourceType === 0 ? "手工创建" : "畅捷通")
    },
    {
      label: "畅捷通",
      prop: "cjtCreated",
      width: 110,
      align: "left",
      //是否已在好业财创建销售订单: 未创建时可点击创建
      cellRenderer: ({ row }) => {
        if (row.cjtCreated) {
          return <span>已创建</span>;
        }
        if (row.sourceType !== 0) {
          return <span>未创建</span>;
        }
        return (
          <el-button
            type="primary"
            link
            size="small"
            onClick={() => createCjt(row)}
          >
            未创建
          </el-button>
        );
      }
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
      fixed: "right",
      // prop:"finishCount",
      formatter: row => row.finishCount.toString() + " / " + row.count
    },
    {
      label: "同步Chanjet",
      align: "left",
      width: 100,
      fixed: "right",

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
      width: 170,
      fixed: "right",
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
    cjtCreated: -1 // 手工创建单据是否已在畅捷通创建销售订单 -1:全部 0:未创建 1:已创建
  });
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 100,
    pageSizes: [100, 150, 200, 300, 400],
    currentPage: 1,
    size: "small"
  });
  const loading = ref(false);
  const list_data = ref([]);
  onMounted(() => {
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
        cjtCreated: form.cjtCreated,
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

  //在畅捷通创建销售订单(不弹确认框, 供列表列点击/同步前校验复用)
  const doCreateCjt = async (row: any) => {
    loading.value = true;
    try {
      const res = await http.get<any, any>("/ordersale/createCjt", {
        params: { orderSaleId: row.id }
      });
      row.cjtCreated = true;
      message(`已在畅捷通创建销售订单,单据id:${res.data}`, { type: "success" });
    } catch {
      //失败(含已创建)时刷新列表, 同步最新状态
      onSearch();
    } finally {
      loading.value = false;
    }
  };
  //在畅捷通创建销售订单(列表"畅捷通"列点击)
  const createCjt = async (row: any) => {
    try {
      await ElMessageBox.confirm(
        `确定要为此单据 ${row.code} 在畅捷通创建销售订单吗？`,
        "创建确认",
        {
          confirmButtonText: "确定创建",
          cancelButtonText: "取消",
          type: "warning"
        }
      );
    } catch {
      //取消
      return;
    }
    await doCreateCjt(row);
  };
  let lastClickTime = 0;
  async function syncOrder(row): any {
    if (Date.now() - lastClickTime < 1000) {
      //重复点击
      console.log("拦截---重复点击上传");
      lastClickTime = Date.now();
      return;
    }
    lastClickTime = Date.now();

    //手工创建的单据: 先校验是否已在畅捷通创建销售订单
    if (row.sourceType === 0 && !row.cjtCreated) {
      try {
        await ElMessageBox.confirm(
          `单据 ${row.code} 还没有同步到畅捷通创建销售订单，是否现在创建？`,
          "未创建提示",
          {
            confirmButtonText: "确定创建",
            cancelButtonText: "取消",
            type: "warning"
          }
        );
      } catch {
        //取消
        return;
      }
      //创建成功后刷新状态, 本次不再回传
      await doCreateCjt(row);
      return;
    }

    //需要做防抖处理
    loading.value = true;
    http
      .get<any, any>("/ordersale/syncOrder", {
        params: { orderSaleId: row.id }
      })
      .then(res => {
        if (res.code == 200) {
          //手工创建的单据: 已与畅捷通同步创建销售订单
          if (row.sourceType === 0) {
            row.cjtCreated = true;
            message(`已与畅捷通同步创建销售订单,单据id:${res.data}`, {
              type: "success"
            });
          } else {
            row.synced = true;
            message(res.data, { type: "success" });
          }
        } else {
          message(res.msg, { type: "error" });
        }
      })
      .catch(() => {
        //请求拦截器已提示错误信息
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
    form
  };
}
