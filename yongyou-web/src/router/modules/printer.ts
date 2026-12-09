import { RoleTags } from "@/utils/constants";

export default {
  path: "/printer",
  redirect: "/printer/ordersale/:orderIds",
  meta: {
    icon: "ep:folder-remove",
    title: "单据打印",
    rank: 99
  },
  children: [
    {
      path: "/printer/ordersale/:orderIds/:itemIds",
      name: "OrderSalePrinter",
      component: () => import("@/views/printer/orderSalePrinter.vue"),
      meta: {
        title: "打印预览",
        showLink: false,
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN],
        showParent: false,
        activePath: "/task/sale"
      }
    }
  ]
} satisfies RouteConfigsTable;
