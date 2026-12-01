<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="链路步骤" prop="step">
              <el-input v-model="queryParams.step" placeholder="请输入链路步骤" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="输入摘要" prop="inputDigest">
              <el-input v-model="queryParams.inputDigest" placeholder="请输入输入摘要" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:reviewTrace:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:reviewTrace:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:reviewTrace:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:reviewTrace:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="reviewTraceList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="留痕ID" align="center" prop="traceId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="审查任务ID" align="center" prop="taskId" show-overflow-tooltip/>
        <el-table-column label="链路步骤" align="center" prop="step" show-overflow-tooltip/>
        <el-table-column label="输入摘要" align="center" prop="inputDigest" show-overflow-tooltip/>
        <el-table-column label="输出摘要" align="center" prop="outputDigest" show-overflow-tooltip/>
        <el-table-column label="耗时(毫秒)" align="center" prop="elapsedMs" show-overflow-tooltip/>
        <el-table-column label="执行时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:reviewTrace:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:reviewTrace:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改审查留痕对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="reviewTraceFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="审查任务ID" prop="taskId">
          <el-input v-model="form.taskId" placeholder="请输入审查任务ID" />
        </el-form-item>
        <el-form-item label="链路步骤" prop="step">
          <el-input v-model="form.step" placeholder="请输入链路步骤" />
        </el-form-item>
        <el-form-item label="输入摘要" prop="inputDigest">
          <el-input v-model="form.inputDigest" placeholder="请输入输入摘要" />
        </el-form-item>
        <el-form-item label="输出摘要" prop="outputDigest">
          <el-input v-model="form.outputDigest" placeholder="请输入输出摘要" />
        </el-form-item>
        <el-form-item label="耗时(毫秒)" prop="elapsedMs">
          <el-input v-model="form.elapsedMs" placeholder="请输入耗时(毫秒)" />
        </el-form-item>
        <el-form-item label="执行时间" prop="createdAt">
          <el-date-picker clearable
            v-model="form.createdAt"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择执行时间">
          </el-date-picker>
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

<script setup name="ReviewTrace" lang="ts">
import { listReviewTrace, getReviewTrace, delReviewTrace, addReviewTrace, updateReviewTrace } from '@/api/business/reviewTrace';
import { ReviewTraceVO, ReviewTraceQuery, ReviewTraceForm } from '@/api/business/reviewTrace/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const reviewTraceList = ref<ReviewTraceVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const reviewTraceFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ReviewTraceForm = {
  traceId: undefined,
  taskId: undefined,
  step: undefined,
  inputDigest: undefined,
  outputDigest: undefined,
  elapsedMs: undefined,
  createdAt: undefined
}
const data = reactive<PageData<ReviewTraceForm, ReviewTraceQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    taskId: undefined,
    step: undefined,
    inputDigest: undefined,
    outputDigest: undefined,
    elapsedMs: undefined,
    createdAt: undefined,
    params: {
    }
  },
  rules: {
    traceId: [
      { required: true, message: "留痕ID不能为空", trigger: "blur" }
    ],
    taskId: [
      { required: true, message: "审查任务ID不能为空", trigger: "blur" }
    ],
    step: [
      { required: true, message: "链路步骤不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询审查留痕列表 */
const getList = async () => {
  loading.value = true;
  const res = await listReviewTrace(queryParams.value);
  reviewTraceList.value = res.rows;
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
  reviewTraceFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: ReviewTraceVO[]) => {
  ids.value = selection.map(item => item.traceId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加审查留痕";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ReviewTraceVO) => {
  reset();
  const _traceId = row?.traceId || ids.value[0]
  const res = await getReviewTrace(_traceId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改审查留痕";
}

/** 提交按钮 */
const submitForm = () => {
  reviewTraceFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.traceId) {
        await updateReviewTrace(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addReviewTrace(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ReviewTraceVO) => {
  const _traceIds = row?.traceId || ids.value;
  await proxy?.$modal.confirm('是否确认删除审查留痕编号为"' + _traceIds + '"的数据项？').finally(() => loading.value = false);
  await delReviewTrace(_traceIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/reviewTrace/export', {
    ...queryParams.value
  }, `reviewTrace_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
