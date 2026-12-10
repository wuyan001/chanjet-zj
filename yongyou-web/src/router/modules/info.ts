import { RoleTags } from "@/utils/constants";

export default {
  path: "/info/index",
  redirect: "/info/goods/list",
  meta: {
    icon: "ep:folder-remove",
    title: "基础档案",
    rank: 3
  },
  children: [
    {
      path: "/info/goods/list",
      name: "GoosList",
      component: () => import("@/views/info/goods/list.vue"),
      meta: {
        title: "货品列表",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/info/warehouse/list",
      name: "WarehouseList",
      component: () => import("@/views/info/warehouse/list.vue"),
      meta: {
        title: "仓库列表",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/info/goodscategory/list",
      name: "GoodsCategoryList",
      component: () => import("@/views/info/goodscategory/list.vue"),
      meta: {
        title: "货品分类",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/info/bom/list",
      name: "BomList",
      component: () => import("@/views/info/bom/list.vue"),
      meta: {
        title: "物料清单",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/info/customerprice/list",
      name: "CustomerPriceList",
      component: () => import("@/views/info/customerprice/list.vue"),
      meta: {
        title: "客户价格本",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/info/store",
      name: "StorageGoods",
      component: () => import("@/views/info/storage/storagegoods.vue"),
      meta: {
        title: "即时库存",
        icon: "ep:document-remove",
        roles: [RoleTags.ADMIN]
      }
    }
  ]
} satisfies RouteConfigsTable;
