import { reactive, ref, onMounted, computed } from "vue";
import type { PaginationProps } from "@pureadmin/table";
import { http } from "@/utils/http";
import dayjs from "dayjs";
import { message } from "@/utils/message";
import Edit from "~icons/ep/edit";

function usePathLayoutHooks() {
  const loading = ref(false);
  const list_data = ref([]);
  const today = dayjs().format("YYYY-MM-DD");
  const form = reactive({
    date: today,
    pathId: -1,
    driverId: -1,
    vehicleId: -1,
    placeOrderState: 1 //-1:全部,1:有订单,0:无订单
  });
  const pagination = reactive<PaginationProps>({
    total: 0,
    pageSize: 100,
    pageSizes: [100, 200, 300, 400],
    currentPage: 1,
    size: "small"
  });
  const list_path = ref([]);
  const list_vehicles = ref([]);
  const editMap = ref({});
  const list_path_drivers = ref([]);
  const list_path_vehicles = ref([]);
  function onEdit(row, index) {
    editMap.value[index] = Object.assign({ ...row, editing: true });
    //1.获取车辆
    list_path_vehicles.value = list_vehicles.value.filter(
      item => item.pathId === row.pathId
    );
    const list_path_driverIds = list_path_vehicles.value.map(
      item => item.driverId
    );
    //2.获取司机
    list_path_drivers.value = list_drivers.value.filter(
      item => list_path_driverIds.indexOf(item.id) > -1
    );
  }
  const editing = computed(() => {
    return index => {
      return editMap.value[index]?.editing;
    };
  });
  const onBindVehicle = row => {
    http
      .get<any, any>("/ordersale/bindVehicle", {
        params: {
          date: form.date,
          customerId: row.id,
          vehicleId: row.vehicleId
        }
      })
      .then(res => {
        if (res.code === 200) {
          message("绑定车辆成功", { type: "success" });
          onSearch();
        } else {
          message(res.message, { type: "error" });
        }
      });
  };
  const onBindDriver = (row, index) => {
    http
      .get<any, any>("/ordersale/bindDriver", {
        params: {
          date: form.date,
          vehicleId: row.vehicleId,
          driverId: row.driverId
        }
      })
      .then(res => {
        if (res.code === 200) {
          editMap.value[index].editing = false;
          message("绑定司机成功", { type: "success" });
          //成功后,需要重新刷新数据---订单与车辆(车辆上的司机信息改变了)
          onSearch();
          onSearchVehicles();
        } else {
          message(res.message, { type: "error" });
        }
      });
  };
  const columns: TableColumnList = [
    {
      type: "index",
      width: 80,
      label: "序号",
      fixed: "left"
    },
    {
      prop: "name",
      label: "客户名称",
      width: 240,
      fixed: "left"
    },
    {
      prop: "address",
      label: "地址",
      width: 240
    },
    {
      prop: "pathName",
      label: "路线",
      width: 240
    },
    {
      label: "车辆",
      width: 180,
      prop: "numberPlate"
      // cellRenderer: ({ row }) => (
      //   <el-select
      //     size="small"
      //     v-model={row.vehicleId}
      //     disabled={!row.countOrders || row.countOrders <= 0}
      //     placeholder="请选择"
      //     onChange={() => onBindVehicle(row)}
      //   >
      //     {list_vehicles.value.map(item => {
      //       return (
      //         <el-option
      //           key={item.id}
      //           label={item.numberPlate}
      //           value={item.id}
      //         />
      //       );
      //     })}
      //   </el-select>
      // )
    },
    {
      label: "司机",
      width: 180,
      prop: "driverName",
      cellRenderer: ({ row, index }) => (
        <div class="flex-bc w-full h-[32px]">
          {!editing.value(index) ? (
            <>
              <p>{row.driverName}</p>
              <span>
                <iconify-icon-offline
                  class={"cursor-pointer scale-150 hover:text-red-500"}
                  icon={Edit}
                  onClick={() => onEdit(row, index)}
                />
              </span>
            </>
          ) : (
            <el-select
              size="small"
              disabled={!row.countOrders || row.countOrders <= 0}
              v-model={row.driverId}
              placeholder="请选择"
              onChange={() => onBindDriver(row, index)}
            >
              {list_path_drivers.value.map(item => {
                return (
                  <el-option
                    key={item.id}
                    label={item.nickname}
                    value={item.id}
                  />
                );
              })}
            </el-select>
          )}
        </div>
      )
      // cellRenderer: ({ row }) => (
      //   <el-select
      //     size="small"
      //     disabled={!row.countOrders || row.countOrders <= 0}
      //     v-model={row.driverId}
      //     placeholder="请选择"
      //     onChange={() => onBindDriver(row)}
      //   >
      //     {list_drivers.value.map(item => {
      //       return (
      //         <el-option key={item.id} label={item.nickname} value={item.id} />
      //       );
      //     })}
      //   </el-select>
      // )
    },
    {
      prop: "index2",
      label: "客户序号",
      width: 100
    },
    {
      prop: "countOrders",
      label: "订单笔数"
    },
    {
      prop: "countGoods",
      label: "下单数量"
    },
    {
      prop: "orderMoney",
      label: "下单金额"
    },
    {
      prop: "sortMoney",
      label: "分拣金额"
    },
    {
      label: "操作",
      width: 120,
      fixed: "right",
      slot: "operation"
    }
  ];
  onMounted(() => {
    onSearch();
    onSearchPath();
    onSearchVehicles();
    onSearchDriver();
  });
  const onSearch = async () => {
    loading.value = true;

    const { data } = await http.get<any, any>("/path/listCustOrders", {
      params: {
        currentPage: pagination.currentPage,
        pageSize: pagination.pageSize,
        date: form.date,
        pathId: form.pathId,
        driverId: form.driverId,
        vehicleId: form.vehicleId,
        placeOrderState: form.placeOrderState
      }
    });
    pagination.total = data.total;
    pagination.pageSize = data.size;
    list_data.value = data.records;
    loading.value = false;
  };
  const onSearchPath = async () => {
    const { data } = await http.get<any, any>("/path/list");
    data.unshift({ id: -1, name: "全部" });
    list_path.value = data;
  };
  const onSearchVehicles = async () => {
    const { data } = await http.get<any, any>("/vehicle/list2");
    data.unshift({ id: -1, numberPlate: "全部" });
    list_vehicles.value = data;
  };
  const list_drivers = ref([]);
  const onSearchDriver = async () => {
    const { data } = await http.get<any, any>("/user/listDriver");
    data.unshift({ id: -1, nickname: "全部" });
    list_drivers.value = data;
  };
  return {
    loading,
    list_data,
    pagination,
    columns,
    form,
    list_path,
    onSearch,
    list_drivers,
    list_vehicles
  };
}

export default usePathLayoutHooks;
