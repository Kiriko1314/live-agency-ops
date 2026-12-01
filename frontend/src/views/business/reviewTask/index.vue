<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="综合风险分" prop="riskScore">
              <el-input v-model="queryParams.riskScore" placeholder="请输入综合风险分" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="AI改写建议" prop="aiSuggestion">
              <el-input v-model="queryParams.aiSuggestion" placeholder="请输入AI改写建议" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:reviewTask:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:reviewTask:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:reviewTask:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:reviewTask:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="reviewTaskList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="审查任务ID" align="center" prop="taskId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="素材ID" align="center" prop="materialId" show-overflow-tooltip/>
        <el-table-column label="状态" align="center" prop="status" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('taskStatus', v)"/>
        <el-table-column label="综合风险分" align="center" prop="riskScore" show-overflow-tooltip/>
        <el-table-column label="AI辅助" align="center" prop="aiAssistStatus" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('aiAssistStatus', v)"/>
        <el-table-column label="AI改写建议" align="center" prop="aiSuggestion" show-overflow-tooltip/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:reviewTask:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:reviewTask:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改审查任务对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="reviewTaskFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="素材ID" prop="materialId">
          <el-input v-model="form.materialId" placeholder="请输入素材ID" />
        </el-form-item>
        <el-form-item label="综合风险分" prop="riskScore">
          <el-input v-model="form.riskScore" placeholder="请输入综合风险分" />
        </el-form-item>
        <el-form-item label="AI改写建议" prop="aiSuggestion">
            <el-input v-model="form.aiSuggestion" type="textarea" placeholder="请输入内容" />
        </el-form-item>
              <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" clearable>
            <el-option v-for="o in bizOpt('taskStatus')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="AI辅助" prop="aiAssistStatus">
          <el-select v-model="form.aiAssistStatus" placeholder="请选择AI辅助" clearable>
            <el-option v-for="o in bizOpt('aiAssistStatus')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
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

<script setup name="ReviewTask" lang="ts">
import { listReviewTask, getReviewTask, delReviewTask, addReviewTask, updateReviewTask } from '@/api/business/reviewTask';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { ReviewTaskVO, ReviewTaskQuery, ReviewTaskForm } from '@/api/business/reviewTask/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const reviewTaskList = ref<ReviewTaskVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const reviewTaskFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: ReviewTaskForm = {
  taskId: undefined,
  materialId: undefined,
  status: undefined,
  riskScore: undefined,
  aiAssistStatus: undefined,
  aiSuggestion: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<ReviewTaskForm, ReviewTaskQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    materialId: undefined,
    status: undefined,
    riskScore: undefined,
    aiAssistStatus: undefined,
    aiSuggestion: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    taskId: [
      { required: true, message: "审查任务ID不能为空", trigger: "blur" }
    ],
    materialId: [
      { required: true, message: "素材ID不能为空", trigger: "blur" }
    ],
    status: [
      { required: true, message: "状态不能为空", trigger: "change" }
    ],
    aiAssistStatus: [
      { required: true, message: "AI辅助不能为空", trigger: "change" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询审查任务列表 */
const getList = async () => {
  loading.value = true;
  const res = await listReviewTask(queryParams.value);
  reviewTaskList.value = res.rows;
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
  reviewTaskFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: ReviewTaskVO[]) => {
  ids.value = selection.map(item => item.taskId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加审查任务";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: ReviewTaskVO) => {
  reset();
  const _taskId = row?.taskId || ids.value[0]
  const res = await getReviewTask(_taskId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改审查任务";
}

/** 提交按钮 */
const submitForm = () => {
  reviewTaskFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.taskId) {
        await updateReviewTask(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addReviewTask(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: ReviewTaskVO) => {
  const _taskIds = row?.taskId || ids.value;
  await proxy?.$modal.confirm('是否确认删除审查任务编号为"' + _taskIds + '"的数据项？').finally(() => loading.value = false);
  await delReviewTask(_taskIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/reviewTask/export', {
    ...queryParams.value
  }, `reviewTask_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
