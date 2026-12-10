import { RoleTags } from "@/utils/constants";

export default {
  path: "/task",
  redirect: "/task/sale",
  meta: {
    icon: "svg-spinners:blocks-scale",
    title: "任务单据",
    rank: 1
  },
  children: [
    {
      path: "/task/sale",
      name: "SaleHome",
      component: () => import("@/views/task/salehome.vue"),
      meta: {
        title: "销售订单",
        icon: "ep:document-remove",
        keepAlive: true,
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/task/sale/create",
      name: "SaleOrderCreate",
      component: () => import("@/views/task/salecomponets/createorder.vue"),
      meta: {
        title: "新增销售订单",
        showLink: false,
        icon: "ep:document-add",
        activePath: "/task/sale",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/task/saleitem/:orderId",
      name: "OrderItem",
      component: () => import("@/views/task/salecomponets/orderitem.vue"),
      meta: {
        title: "销售单详单",
        showLink: false,
        icon: "ep:document-remove",
        activePath: "/task/sale",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/task/goodsdetail",
      name: "GoodsDetail",
      component: () => import("@/views/task/salecomponets/goodsdetail.vue"),
      meta: {
        title: "货品详单",
        showLink: false,
        icon: "ep:document-remove",
        activePath: "/task/sale",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/task/purchase",
      name: "PurchaseList",
      component: () => import("@/views/task/purchase/list.vue"),
      meta: {
        title: "采购订单",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/task/purchase/item/:orderId",
      name: "PurchaseItem",
      component: () => import("@/views/task/purchase/purchaseitem.vue"),
      meta: {
        title: "采购单详单",
        showLink: false,
        icon: "ep:document-remove",
        activePath: "/task/purchase",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/task/assembly",
      name: "AssemblyList",
      component: () => import("@/views/task/assembly/list.vue"),
      meta: {
        title: "组装订单",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    }

    // {
    //   path: "/task/arrival",
    //   name: "ArrivalList",
    //   component: () => import("@/views/task/arrival/list.vue"),
    //   meta: {
    //     title: "到货单",
    //     icon: "ep:document-remove",
    //     roles: [RoleTags.ADMIN]
    //   }
    // },
    // {
    //   path: "/task/arrival/item/:orderId",
    //   name: "ArrivalItem",
    //   component: () => import("@/views/task/arrival/arrivalitem.vue"),
    //   meta: {
    //     title: "到货详单",
    //     showLink: false,
    //     icon: "ep:document-remove",
    //     activePath: "/task/arrival",
    //     roles: [RoleTags.ADMIN]
    //   }
    // }
  ]
} satisfies RouteConfigsTable;
