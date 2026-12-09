<script setup lang="ts">
import { useDetail } from "@/utils/routerskip";
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { http } from "@/utils/http";
import { useMultiTagsStoreHook } from "@/store/modules/multiTags";
import { UserType } from "@/config/common";

defineOptions({
  name: "HycInfoEdit"
});
const { getParameter, initToDetail, route, router } = useDetail();
const adminId = getParameter.adminId || -1;
initToDetail("params");
const curr_path = route.path;
// const multiTags = computed(() => {
//   return useMultiTagsStoreHook()?.multiTags;
// });
onBeforeUnmount(() => {
  // console.log("去掉标签页::"+curr_path)
  // useMultiTagsStoreHook().handleTags("splice",curr_path)
  useMultiTagsStoreHook().handleTags("splice", "/sys/hycedit/:adminId");
  // router.push({
  //   path: multiTags.value[(multiTags as any).value.length - 1].path
  // });
});
onMounted(() => {
  onSearch();
});
const user = ref<any>({});
const loading = ref(false);
const onSearch = async () => {
  if (adminId > 0) {
    loading.value = true;
    const { data } = await http.get<any, any>("/lans/getById", {
      params: { adminId: adminId }
    });
    user.value = data;
    loading.value = false;
  }
};

const onSave = async () => {
  loading.value = true;
  const { data } = await http.post<any, any>("/lans/saveOrUpdate", {
    data: user.value
  });
  user.value = data;
  loading.value = false;
};
</script>

<template>
  <div>
    <div class="w-[50%] bg-white p-4">
      <el-form v-model="user" v-loading="loading">
        <div class="mb-5">
          <span class="text-4xl font-bold">畅捷通产品信息</span>
        </div>
        <div class="flex justify-between">
          <el-form-item label="账号">
            <el-input v-model="user.yyAccount" clearable />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="user.yyPassword" clearable />
          </el-form-item>
        </div>
        <div class="flex justify-between">
          <el-form-item label="端口号">
            <el-input v-model="user.port" style="width: 200px" clearable />
          </el-form-item>
          <el-form-item label="产品类型">
            <el-select v-model="user.type" style="width: 220px">
              <el-option label="好业财/好生意" :value="UserType.HYC" />
              <el-option label="Tplus" :value="UserType.TPLUS" />
              <!--              <el-option label="好生意" :value="UserType.HSY" />-->
            </el-select>
          </el-form-item>
        </div>

        <div class="mb-5">
          <span class="text-4xl font-bold">基础资料</span>
        </div>
        <el-form-item label="企业名称">
          <el-input v-model="user.nickname" />
        </el-form-item>
        <div class="flex justify-between">
          <el-form-item label="系统账号">
            <el-input v-model="user.username" clearable />
          </el-form-item>
          <el-form-item label="系统密码">
            <el-input v-model="user.password" clearable />
          </el-form-item>
        </div>
        <div class="flex justify-between">
          <el-form-item label="appkey">
            <el-input v-model="user.appkey" clearable />
          </el-form-item>
          <el-form-item label="appSecret">
            <el-input v-model="user.appSecret" clearable />
          </el-form-item>
        </div>
        <div class="flex justify-between">
          <el-form-item label="bookid">
            <el-input v-model="user.bookid" clearable />
          </el-form-item>
          <el-form-item label="certificate">
            <el-input v-model="user.certificate" clearable />
          </el-form-item>
        </div>
        <div class="mb-5">
          <span class="text-4xl font-bold">单据流转</span>
        </div>
        <el-form-item label="单据流转">
          <el-radio-group v-model="user.orderTransType">
            <el-radio :value="1" size="large"
              >销售单------->销售出库单</el-radio
            >
            <el-radio :value="2" size="large">销售单------->销货单</el-radio>
            <el-radio :value="3" size="large">到货单------->校验单</el-radio>
            <el-radio :value="6" size="large">采购单------->到货单</el-radio>
          </el-radio-group>
        </el-form-item>
        <div class="flex justify-center">
          <el-form-item>
            <el-button type="primary" @click="onSave">保存</el-button>
          </el-form-item>
        </div>
      </el-form>
    </div>
  </div>
</template>

<style scoped lang="scss">
:deep(.el-radio-group) {
  display: block;
}
:deep(.el-radio) {
  display: block;
}
</style>
