<script setup lang="ts">
import HaoYeCai from "./components/haoyecai.vue"
import TPlus from "./components/tplus.vue"
import {ref} from "vue";
defineOptions({
  name:"SysHome"
})
const currIndex = ref("0")
const tabs = {
  "0":HaoYeCai,
  "1":TPlus,
}
const changeTab = (val)=>{
  currIndex.value = val.index+""
}
</script>

<template>
  <div>
   <el-tabs  @tab-click="changeTab">
     <el-tab-pane style="width: 200px;" label="好业财"/>
     <el-tab-pane style="width: 200px;" label="T+Plus" />
   </el-tabs>
    <keep-alive>
      <component :is="tabs[currIndex]"/>
    </keep-alive>
  </div>
</template>

<style scoped lang="scss">

</style>
