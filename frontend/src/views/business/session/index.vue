<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:session:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:session:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:session:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:session:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="sessionList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="场次ID" align="center" prop="sessionId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="主播ID" align="center" prop="anchorId" show-overflow-tooltip/>
        <el-table-column label="关联商单ID" align="center" prop="orderId" show-overflow-tooltip/>
        <el-table-column label="关联排期ID" align="center" prop="scheduleId" show-overflow-tooltip/>
        <el-table-column label="开播时间" align="center" prop="startTime" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.startTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="下播时间" align="center" prop="endTime" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.endTime, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="归档状态" align="center" prop="archiveStatus" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('archiveStatus', v)"/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:session:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:session:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改直播场次档案对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="sessionFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="主播ID" prop="anchorId">
          <el-input v-model="form.anchorId" placeholder="请输入主播ID" />
        </el-form-item>
        <el-form-item label="关联商单ID" prop="orderId">
          <el-input v-model="form.orderId" placeholder="请输入关联商单ID" />
        </el-form-item>
        <el-form-item label="关联排期ID" prop="scheduleId">
          <el-input v-model="form.scheduleId" placeholder="请输入关联排期ID" />
        </el-form-item>
        <el-form-item label="开播时间" prop="startTime">
          <el-date-picker clearable
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择开播时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="下播时间" prop="endTime">
          <el-date-picker clearable
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择下播时间">
          </el-date-picker>
        </el-form-item>
              <el-form-item label="归档状态" prop="archiveStatus">
          <el-select v-model="form.archiveStatus" placeholder="请选择归档状态" clearable>
            <el-option v-for="o in bizOpt('archiveStatus')" :key="String(o.value)" :label="o.label" :value="o.value" />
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

<script setup name="Session" lang="ts">
import { listSession, getSession, delSession, addSession, updateSession } from '@/api/business/session';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { SessionVO, SessionQuery, SessionForm } from '@/api/business/session/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const sessionList = ref<SessionVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const sessionFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: SessionForm = {
  sessionId: undefined,
  anchorId: undefined,
  orderId: undefined,
  scheduleId: undefined,
  startTime: undefined,
  endTime: undefined,
  archiveStatus: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<SessionForm, SessionQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    anchorId: undefined,
    orderId: undefined,
    scheduleId: undefined,
    startTime: undefined,
    endTime: undefined,
    archiveStatus: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    sessionId: [
      { required: true, message: "场次ID不能为空", trigger: "blur" }
    ],
    anchorId: [
      { required: true, message: "主播ID不能为空", trigger: "blur" }
    ],
    archiveStatus: [
      { required: true, message: "归档状态不能为空", trigger: "change" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询直播场次档案列表 */
const getList = async () => {
  loading.value = true;
  const res = await listSession(queryParams.value);
  sessionList.value = res.rows;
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
  sessionFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: SessionVO[]) => {
  ids.value = selection.map(item => item.sessionId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加直播场次档案";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: SessionVO) => {
  reset();
  const _sessionId = row?.sessionId || ids.value[0]
  const res = await getSession(_sessionId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改直播场次档案";
}

/** 提交按钮 */
const submitForm = () => {
  sessionFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.sessionId) {
        await updateSession(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addSession(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: SessionVO) => {
  const _sessionIds = row?.sessionId || ids.value;
  await proxy?.$modal.confirm('是否确认删除直播场次档案编号为"' + _sessionIds + '"的数据项？').finally(() => loading.value = false);
  await delSession(_sessionIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/session/export', {
    ...queryParams.value
  }, `session_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
