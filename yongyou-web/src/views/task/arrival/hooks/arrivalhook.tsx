import { onMounted, ref, reactive } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import { http } from "@/utils/http";
import { message } from "@/utils/message";
import dayjs from "dayjs";

export function useHook() {
  const list_data = ref([]);
  const loading = ref(false);
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 100,
    pageSizes: [100, 200, 300, 400],
    currentPage: 1,
    size: "small"
  });
  const start_date = dayjs().format("YYYY-MM-DD");
  const end_date = dayjs().add(1, "day").format("YYYY-MM-DD");
  const form = reactive({
    date: [start_date, end_date]
  });
  const columns: TableColumnList = [
    {
      type: "index",
      width: 80,
      label: "序号"
    },
    {
      prop: "code",
      label: "单据编号",
      width: 180,
      align: "left",
      showOverflowTooltip: true
    },
    {
      prop: "bizDate",
      label: "单据日期",
      width: 140,
      align: "left",
      showOverflowTooltip: true
    },
    {
      prop: "supplierName",
      label: "供应商",
      width: 180,
      showOverflowTooltip: true
    },

    {
      prop: "departmentName",
      label: "部门",
      width: 140
    },
    {
      prop: "warehouseName",
      label: "仓库",
      width: 160
    },
    {
      label: "分拣进度",
      align: "left",
      width: 100,
      formatter: row => row.finishCount.toString() + " / " + row.count
    },
    {
      label: "同步Chanjet",
      width: 100,
      cellRenderer: ({ row }) => (
        <div>
          {row.pushedTime ? (
            <el-button type="primary" link size="small">
              已同步
            </el-button>
          ) : row.finishCount >= row.count && row.retryCount > 0 ? (
            <el-popconfirm
              title="手动同步畅捷通？"
              onConfirm={() => syncOrder(row)}
            >
              {{
                reference: () => (
                  <el-button type="danger" link size="small">
                    同步失败
                  </el-button>
                )
              }}
            </el-popconfirm>
          ) : row.finishCount >= row.count && row.retryCount === 0 ? (
            <el-popconfirm
              title="手动同步畅捷通？"
              onConfirm={() => syncOrder(row)}
            >
              {{
                reference: () => (
                  <el-button type="info" link size="small">
                    可同步
                  </el-button>
                )
              }}
            </el-popconfirm>
          ) : (
            ""
          )}
        </div>
      )
    },
    {
      label: "操作",
      width: 100,
      fixed: "right",
      slot: "operation"
    }
  ];
  onMounted(() => {
    onSearch();
  });
  let lastClickTime = 0;
  const syncOrder = row => {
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
      .get<any, any>("/arrival/syncOrder", {
        params: { orderId: row.id }
      })
      .then(res => {
        if (res.code == 200) {
          row.pushedTime = dayjs().format("YYYY-MM-DD HH:mm:ss");
          message(res.data, { type: "success" });
        } else {
          message(res.msg, { type: "error" });
        }
      })
      .finally(() => {
        loading.value = false;
      });
  };
  const onSearch = async () => {
    loading.value = true;
    http
      .get<any, any>("/arrival/list", {
        params: {
          currentPage: pagination.currentPage,
          pageSize: pagination.pageSize,
          startDate: form.date ? form.date[0] : "",
          endDate: form.date ? form.date[1] : ""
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

  return {
    columns,
    list_data,
    loading,
    pagination,
    onSearch,
    form
  };
}
