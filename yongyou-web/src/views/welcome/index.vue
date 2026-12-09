<script setup lang="ts">
import { storeToRefs } from "pinia";
import { useUserStoreHook } from "@/store/modules/user";
defineOptions({
  name: "Welcome"
});
// 保持响应式：store 更新后页面自动刷新，而不是在 setup 时快照一次
const { orderTransType } = storeToRefs(useUserStoreHook());
</script>

<template>
  <div>
    <h1>畅捷通●蓝石数据分拣管理</h1>
    <div style="margin-top: 20px; margin-left: 20px">
      <div v-if="orderTransType == 1">销售订单------>销售出库单</div>
      <div v-else-if="orderTransType == 2">销售订单------>销货单</div>
      <div v-else-if="orderTransType == 3">到货单------>校验单</div>
      <div v-else-if="orderTransType == 6">采购订单------>到货单</div>
      <div v-else>未知类型</div>
    </div>
  </div>
</template>
