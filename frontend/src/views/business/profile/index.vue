<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="综合合规分" prop="totalScore">
              <el-input v-model="queryParams.totalScore" placeholder="请输入综合合规分" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="内容违规维度分" prop="dimViolation">
              <el-input v-model="queryParams.dimViolation" placeholder="请输入内容违规维度分" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
              <el-button icon="Refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
</el-form>
        </el-card>
      </div>
    </transition>

    <el-card shadow="never">
      <template #header>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:profile:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:profile:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:profile:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:profile:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="profileList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="主播ID" align="center" prop="anchorId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="综合合规分" align="center" prop="totalScore" show-overflow-tooltip/>
        <el-table-column label="内容违规维度分" align="center" prop="dimViolation" show-overflow-tooltip/>
        <el-table-column label="整改时效维度分" align="center" prop="dimRectify" show-overflow-tooltip/>
        <el-table-column label="复核推翻维度分" align="center" prop="dimOverturn" show-overflow-tooltip/>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:profile:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:profile:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改主播合规画像对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="profileFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="综合合规分" prop="totalScore">
          <el-input v-model="form.totalScore" placeholder="请输入综合合规分" />
        </el-form-item>
        <el-form-item label="内容违规维度分" prop="dimViolation">
          <el-input v-model="form.dimViolation" placeholder="请输入内容违规维度分" />
        </el-form-item>
        <el-form-item label="整改时效维度分" prop="dimRectify">
          <el-input :model-value="form.dimRectify" disabled />
          <div class="dim-tip">系统按整改结项按期率与逾期未结项数自动计算，不可手填。口径见 v_profile_dims。</div>
        </el-form-item>
        <el-form-item label="复核推翻维度分" prop="dimOverturn">
          <el-input :model-value="form.dimOverturn" disabled />
          <div class="dim-tip">系统按人工判定为「确认违规」的条数自动计算（判为误报不扣分），不可手填。</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Profile" lang="ts">
import { listProfile, getProfile, delProfile, addProfile, updateProfile } from '@/api/business/profile';
import { ProfileVO, ProfileQuery, ProfileForm } from '@/api/business/profile/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const profileList = ref<ProfileVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const profileFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ProfileForm = {
  anchorId: undefined,
  totalScore: undefined,
  dimViolation: undefined,
  dimRectify: undefined,
  dimOverturn: undefined,
  updatedAt: undefined
}
const data = reactive<PageData<ProfileForm, ProfileQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    totalScore: undefined,
    dimViolation: undefined,
    dimRectify: undefined,
    dimOverturn: undefined,
    updatedAt: undefined,
    params: {
    }
  },
  rules: {
    anchorId: [
      { required: true, message: "主播ID不能为空", trigger: "blur" }
    ],
    totalScore: [
      { required: true, message: "综合合规分不能为空", trigger: "blur" }
    ],
    dimViolation: [
      { required: true, message: "内容违规维度分不能为空", trigger: "blur" }
    ],
    dimRectify: [
      { required: true, message: "整改时效维度分不能为空", trigger: "blur" }
    ],
    dimOverturn: [
      { required: true, message: "复核推翻维度分不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询主播合规画像列表 */
const getList = async () => {
  loading.value = true;
  const res = await listProfile(queryParams.value);
  profileList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
}

/** 表单重置 */
const reset = () => {
  form.value = {...initFormData};
  profileFormRef.value?.resetFields();
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: ProfileVO[]) => {
  ids.value = selection.map(item => item.anchorId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加主播合规画像";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ProfileVO) => {
  reset();
  const _anchorId = row?.anchorId || ids.value[0]
  const res = await getProfile(_anchorId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改主播合规画像";
}

/** 提交按钮 */
const submitForm = () => {
  profileFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.anchorId) {
        await updateProfile(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addProfile(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ProfileVO) => {
  const _anchorIds = row?.anchorId || ids.value;
  await proxy?.$modal.confirm('是否确认删除主播合规画像编号为"' + _anchorIds + '"的数据项？').finally(() => loading.value = false);
  await delProfile(_anchorIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/profile/export', {
    ...queryParams.value
  }, `profile_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>


<style scoped>
.dim-tip {
  margin-top: 4px;
  font-size: 11.5px;
  line-height: 1.5;
  color: var(--muted, #93a4bb);
}
</style>
