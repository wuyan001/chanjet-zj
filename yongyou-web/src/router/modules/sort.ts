import { RoleTags } from "@/utils/constants";
export default {
  path: "/sort",
  redirect: "/sort/mdfj",
  meta: {
    icon: "svg-spinners:blocks-scale",
    title: "分拣任务",
    rank: 2
  },
  children: [
    {
      path: "/sort/mdfj",
      name: "MdFj",
      component: () => import("@/views/sort/mdfj.vue"),
      meta: {
        title: "面单分拣",
        icon: "gridicons:layout",
        roles: [RoleTags.ADMIN]
      }
    },
    {
      path: "/sort/mditem",
      name: "MdItem",
      component: () => import("@/views/sort/mditem.vue"),
      meta: {
        title: "详单",
        showLink: false,
        icon: "ep:document-remove",
        activePath: "/sort/mdfj",
        roles: [RoleTags.ADMIN]
      }
    }
  ]
} satisfies RouteConfigsTable;
