<script setup lang="ts">
import OrgInfo from "./components/org.vue";
import SortPath from "./components/sortpath.vue";
import PathOrder from "./components/pathorder.vue";
import PathLayout from "./components/pathlayout.vue";
import VehiCle from "./components/vehicle.vue";
import { ref } from "vue";
defineOptions({
  name: "SortHome"
});
const components = [
  { title: "线路管理", component: SortPath },
  { title: "线路订单", component: PathOrder },
  { title: "物流排线", component: PathLayout },
  { title: "往来单位", component: OrgInfo },
  { title: "车辆管理", component: VehiCle }
];
const currentIndex = ref(0);
</script>

<template>
  <div>
    <el-tabs v-model="currentIndex" type="card" class="bg-white">
      <el-tab-pane
        v-for="(item, index) in components"
        :key="index"
        :name="index"
        :label="item.title"
      />
    </el-tabs>
    <component :is="components[currentIndex].component" />
    <!--     <keep-alive>-->
    <!--     </keep-alive>-->
  </div>
</template>

<style scoped lang="scss">
:deep(.el-tabs__header) {
  margin: 0;
}
</style>
