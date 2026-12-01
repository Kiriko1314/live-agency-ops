<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="裁定" prop="verdict">
              <el-select v-model="queryParams.verdict" placeholder="请选择裁定" clearable>
                <el-option v-for="o in bizOpt('verdict')" :key="String(o.value)" :label="o.label" :value="o.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="入评测集" prop="inEvalSet">
              <el-input v-model="queryParams.inEvalSet" placeholder="请输入入评测集" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:recheckMark:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:recheckMark:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:recheckMark:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:recheckMark:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="recheckMarkList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="标注ID" align="center" prop="markId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="审查任务ID" align="center" prop="taskId" show-overflow-tooltip/>
        <el-table-column label="违规项ID" align="center" prop="violationId" show-overflow-tooltip/>
        <el-table-column label="裁定" align="center" prop="verdict" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('verdict', v)"/>
        <el-table-column label="复核员" align="center" prop="markerId" show-overflow-tooltip/>
        <el-table-column label="入评测集" align="center" prop="inEvalSet" show-overflow-tooltip/>
        <el-table-column label="标注时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:recheckMark:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:recheckMark:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改复核标注对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="recheckMarkFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="审查任务ID" prop="taskId">
          <el-input v-model="form.taskId" placeholder="请输入审查任务ID" />
        </el-form-item>
        <el-form-item label="违规项ID" prop="violationId">
          <el-input v-model="form.violationId" placeholder="请输入违规项ID" />
        </el-form-item>
        <el-form-item label="裁定" prop="verdict">
          <el-select v-model="form.verdict" placeholder="请选择裁定" clearable>
            <el-option v-for="o in bizOpt('verdict')" :key="String(o.value)" :label="o.label" :value="o.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="复核员" prop="markerId">
          <el-input v-model="form.markerId" placeholder="请输入复核员" />
        </el-form-item>
        <el-form-item label="入评测集" prop="inEvalSet">
          <el-input v-model="form.inEvalSet" placeholder="请输入入评测集" />
        </el-form-item>
        <el-form-item label="标注时间" prop="createdAt">
          <el-date-picker clearable
            v-model="form.createdAt"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择标注时间">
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

<script setup name="RecheckMark" lang="ts">
import { listRecheckMark, getRecheckMark, delRecheckMark, addRecheckMark, updateRecheckMark } from '@/api/business/recheckMark';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { RecheckMarkVO, RecheckMarkQuery, RecheckMarkForm } from '@/api/business/recheckMark/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const recheckMarkList = ref<RecheckMarkVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const recheckMarkFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: RecheckMarkForm = {
  markId: undefined,
  taskId: undefined,
  violationId: undefined,
  verdict: undefined,
  markerId: undefined,
  inEvalSet: undefined,
  createdAt: undefined
}
const data = reactive<PageData<RecheckMarkForm, RecheckMarkQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    taskId: undefined,
    violationId: undefined,
    verdict: undefined,
    markerId: undefined,
    inEvalSet: undefined,
    createdAt: undefined,
    params: {
    }
  },
  rules: {
    markId: [
      { required: true, message: "标注ID不能为空", trigger: "blur" }
    ],
    taskId: [
      { required: true, message: "审查任务ID不能为空", trigger: "blur" }
    ],
    verdict: [
      { required: true, message: "裁定不能为空", trigger: "blur" }
    ],
    inEvalSet: [
      { required: true, message: "入评测集不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询复核标注列表 */
const getList = async () => {
  loading.value = true;
  const res = await listRecheckMark(queryParams.value);
  recheckMarkList.value = res.rows;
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
  recheckMarkFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: RecheckMarkVO[]) => {
  ids.value = selection.map(item => item.markId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加复核标注";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: RecheckMarkVO) => {
  reset();
  const _markId = row?.markId || ids.value[0]
  const res = await getRecheckMark(_markId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改复核标注";
}

/** 提交按钮 */
const submitForm = () => {
  recheckMarkFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.markId) {
        await updateRecheckMark(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addRecheckMark(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: RecheckMarkVO) => {
  const _markIds = row?.markId || ids.value;
  await proxy?.$modal.confirm('是否确认删除复核标注编号为"' + _markIds + '"的数据项？').finally(() => loading.value = false);
  await delRecheckMark(_markIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/recheckMark/export', {
    ...queryParams.value
  }, `recheckMark_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
