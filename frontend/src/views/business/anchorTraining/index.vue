<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="培训主题" prop="theme">
              <el-input v-model="queryParams.theme" placeholder="请输入培训主题" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="讲师/组织人" prop="trainer">
              <el-input v-model="queryParams.trainer" placeholder="请输入讲师/组织人" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:anchorTraining:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:anchorTraining:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:anchorTraining:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:anchorTraining:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="anchorTrainingList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="培训记录ID" align="center" prop="trainingId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="主播ID" align="center" prop="anchorId" show-overflow-tooltip/>
        <el-table-column label="培训主题" align="center" prop="theme" show-overflow-tooltip/>
        <el-table-column label="培训日期" align="center" prop="trainDate" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.trainDate, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="讲师/组织人" align="center" prop="trainer" show-overflow-tooltip/>
        <el-table-column label="考核结果" align="center" prop="result" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('trainResult', v)"/>
        <el-table-column label="备注" align="center" prop="remark" show-overflow-tooltip/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:anchorTraining:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:anchorTraining:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改主播培训考核记录对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="anchorTrainingFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="主播ID" prop="anchorId">
          <el-input v-model="form.anchorId" placeholder="请输入主播ID" />
        </el-form-item>
        <el-form-item label="培训主题" prop="theme">
          <el-input v-model="form.theme" placeholder="请输入培训主题" />
        </el-form-item>
        <el-form-item label="培训日期" prop="trainDate">
          <el-date-picker clearable
            v-model="form.trainDate"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择培训日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="讲师/组织人" prop="trainer">
          <el-input v-model="form.trainer" placeholder="请输入讲师/组织人" />
        </el-form-item>
        <el-form-item label="考核结果" prop="result">
          <el-select v-model="form.result" placeholder="请选择考核结果" clearable>
            <el-option v-for="o in bizOpt('trainResult')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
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

<script setup name="AnchorTraining" lang="ts">
import { listAnchorTraining, getAnchorTraining, delAnchorTraining, addAnchorTraining, updateAnchorTraining } from '@/api/business/anchorTraining';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { AnchorTrainingVO, AnchorTrainingQuery, AnchorTrainingForm } from '@/api/business/anchorTraining/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const anchorTrainingList = ref<AnchorTrainingVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const anchorTrainingFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: AnchorTrainingForm = {
  trainingId: undefined,
  anchorId: undefined,
  theme: undefined,
  trainDate: undefined,
  trainer: undefined,
  result: undefined,
  remark: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<AnchorTrainingForm, AnchorTrainingQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    anchorId: undefined,
    theme: undefined,
    trainDate: undefined,
    trainer: undefined,
    result: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    trainingId: [
      { required: true, message: "培训记录ID不能为空", trigger: "blur" }
    ],
    anchorId: [
      { required: true, message: "主播ID不能为空", trigger: "blur" }
    ],
    theme: [
      { required: true, message: "培训主题不能为空", trigger: "blur" }
    ],
    trainDate: [
      { required: true, message: "培训日期不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询主播培训考核记录列表 */
const getList = async () => {
  loading.value = true;
  const res = await listAnchorTraining(queryParams.value);
  anchorTrainingList.value = res.rows;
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
  anchorTrainingFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: AnchorTrainingVO[]) => {
  ids.value = selection.map(item => item.trainingId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加主播培训考核记录";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: AnchorTrainingVO) => {
  reset();
  const _trainingId = row?.trainingId || ids.value[0]
  const res = await getAnchorTraining(_trainingId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改主播培训考核记录";
}

/** 提交按钮 */
const submitForm = () => {
  anchorTrainingFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.trainingId) {
        await updateAnchorTraining(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addAnchorTraining(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: AnchorTrainingVO) => {
  const _trainingIds = row?.trainingId || ids.value;
  await proxy?.$modal.confirm('是否确认删除主播培训考核记录编号为"' + _trainingIds + '"的数据项？').finally(() => loading.value = false);
  await delAnchorTraining(_trainingIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/anchorTraining/export', {
    ...queryParams.value
  }, `anchorTraining_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
