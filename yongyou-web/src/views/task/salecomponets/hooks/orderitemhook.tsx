import { computed, onMounted, reactive, ref } from "vue";
import { PaginationProps } from "@pureadmin/table";
import dayjs from "dayjs";
import { http } from "@/utils/http";
import { useDetail } from "@/utils/routerskip";
import { convertFjColumn } from "@/utils/constants";
import EditPen from "~icons/ep/edit-pen";
import Check from "~icons/ep/check";
import { message } from "@/utils/message";
export function useOrderItemHook() {
  const { getParameter, initToDetail } = useDetail();
  const orderId = getParameter.orderId;
  initToDetail("params");
  const editMap = ref({});
  const activeIndex = ref(-1);
  //计算属性,返回一个函数
  const editing = computed(() => {
    return index => {
      return editMap.value[index]?.editing;
    };
  });

  function onMouseleave(index) {
    editing.value[index]
      ? (activeIndex.value = index)
      : (activeIndex.value = -1);
  }
  function onMouseenter(index, row) {
    if (row.finishTime && !order.value.synced) {
      activeIndex.value = index;
    }
    // activeIndex.value = index;
  }
  const iconClass = computed(() => {
    return (index, other = false) => {
      return [
        "cursor-pointer",
        "ml-2",
        "transition",
        "delay-100",
        other
          ? ["hover:scale-110", "hover:text-red-500"]
          : editing.value(index) && ["scale-150", "text-red-500"]
      ];
    };
  });
  function onEdit(row, index) {
    editMap.value[index] = Object.assign({ ...row, editing: true });
  }

  // const updateActualWeight = (row, index) => {
  //   //进行修改折扣量的操作
  //   console.log(row, index);
  // loading.value = true;
  // http
  //   .post<any, any>("/ordersale/updateDiscount", {
  //     data: row
  //   })
  //   .then(res => {
  //     if (res.code == 200) {
  //       message("更新成功", { type: "success" });
  //       editMap.value[index].editing = false;
  //     } else {
  //       message(res.msg, { type: "error" });
  //     }
  //   })
  //   .finally(() => {
  //     loading.value = false;
  //   });
  // };
  const columns: TableColumnList = [
    {
      type: "index",
      label: "序号",
      width: 60
    },
    {
      label: "货品名称",
      prop: "productName",
      align: "left",
      width: 180,
      showOverflowTooltip: true
    },
    {
      label: "货品规格",
      prop: "productSpecNo",
      width: 120,
      showOverflowTooltip: true,
      align: "left"
    },
    // {
    //   label: "主单位",
    //   prop: "productBaseUomName",
    //   align: "left",
    // },
    {
      label: "订货单位",
      width: 100,
      prop: "transUomName",
      align: "left"
    },
    {
      label: "订货量",
      prop: "transQty",
      width: 100,
      align: "left"
    },
    // {
    //   label: "辅单位",
    //   prop: "trans2UomName",
    //   align: "left",
    //   width: 100
    // },
    // {
    //   label: "辅订货量",
    //   prop: "trans2Qty",
    //   align: "left",
    //   width: 100
    // },
    {
      label: "单价",
      width: 100,

      align: "left",
      formatter: row => row.price + "/" + row.transUomName
      // formatter: row => {
      //   if (row.isWeigh) {
      //     return row.price + "/" + row.productBaseUomName; //如果是称重的,价格是基准单位的价格
      //   } else {
      //     return row.price + "/" + row.transUomName; //如果不是称重的,价格是订货单位的价格
      //   }
      // }
    },
    // {
    //   label: "分拣量",
    //   align: "left",
    //   width: 140,
    //   prop: "fjCount",
    //   formatter: row => {
    //     if (row.finishTime) {
    //       return convertFjColumn(row);
    //     }
    //   }
    // },
    {
      label: "过称数量",
      width: 100,
      prop: "actualQuantity",
      align: "left"
    },
    {
      label: "过称重量",
      width: 140,
      prop: "actualWeight",
      align: "left"
      // cellRenderer: ({ row, index }) => (
      //   <div
      //     class="flex-bc w-full"
      //     onMouseenter={() => onMouseenter(index, row)}
      //     onMouseleave={() => onMouseleave(index)}
      //   >
      //     {!editing.value(index) ? (
      //       <p class="w-full text-center">{row.actualWeight}</p>
      //     ) : (
      //       <>
      //         <el-input v-model={row.actualWeight} type="number" size="small" />
      //         <iconify-icon-offline
      //           icon={Check}
      //           class={iconClass.value(index)}
      //           onClick={() => updateActualWeight(row, index)}
      //         />
      //       </>
      //     )}
      //     <iconify-icon-offline
      //       v-show={activeIndex.value === index && !editing.value(index)}
      //       icon={EditPen}
      //       class={iconClass.value(index, true)}
      //       onClick={() => onEdit(row, index)}
      //     />
      //   </div>
      // )
    },

    {
      label: "批号",
      width: 140,
      prop: "lotNo",
      showOverflowTooltip: true,
      align: "left"
    },
    {
      label: "仓库",
      width: 160,
      prop: "warehouseName",
      showOverflowTooltip: true,
      align: "left"
    },
    {
      label: "操作",
      width: 80,
      slot: "operation",
      fixed: "right"
    }
    // {
    //   label: "结算量",
    //   prop: "settleCount",
    //   width: 100,
    //   align: "left",
    //   cellRenderer: ({ row, index }) => (
    //     <div
    //       class="flex-bc w-full h-[32px]"
    //       onMouseenter={() => onMouseenter(index, row)}
    //       onMouseleave={() => onMouseleave(index)}
    //     >
    //       {!editing.value(index) ? (
    //         <p>{row.settleCount}</p>
    //       ) : (
    //         <>
    //           <el-input
    //             v-model={row.settleCount}
    //             type="number"
    //             size="small"
    //             min="0.1"
    //           />
    //           <iconify-icon-offline
    //             icon={Check}
    //             class={iconClass.value(index)}
    //             onClick={() => updateDiscount(row, index)}
    //           />
    //         </>
    //       )}
    //       <iconify-icon-offline
    //         v-show={activeIndex.value === index && !editing.value(index)}
    //         icon={EditPen}
    //         class={iconClass.value(index, true)}
    //         onClick={() => onEdit(row, index)}
    //       />
    //     </div>
    //   )
    // }
    // {
    //   label: "操作",
    //   width: 100,
    //   slot: "operation"
    // }
  ];

  const loading = ref(false);
  const list_data = ref([]);
  const order = ref<any>({});
  onMounted(() => {
    onSearch();
  });

  const onSearch = async () => {
    loading.value = true;
    const { data } = await http.get<any, any>("/ordersale/getById", {
      params: {
        orderId: orderId
      }
    });
    order.value = data;
    data.list_items.forEach(item => {
      if (item.settleCount == null) {
        if (item.isWeigh) {
          item.settleCount = item.actualWeight;
        } else {
          item.settleCount = item.actualQuantity;
        }
      }
    });
    list_data.value = data.list_items;
    loading.value = false;
  };

  return {
    columns,
    onSearch,
    loading,
    list_data,
    order
  };
}
