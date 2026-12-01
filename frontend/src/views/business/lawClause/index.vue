<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="法规名称" prop="lawName">
              <el-input v-model="queryParams.lawName" placeholder="请输入法规名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="条款号" prop="articleNo">
              <el-input v-model="queryParams.articleNo" placeholder="请输入条款号" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:lawClause:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:lawClause:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:lawClause:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:lawClause:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="lawClauseList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="法条ID" align="center" prop="clauseId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="法规名称" align="center" prop="lawName" show-overflow-tooltip/>
        <el-table-column label="条款号" align="center" prop="articleNo" show-overflow-tooltip/>
        <el-table-column label="条款全文" align="center" prop="fullText" show-overflow-tooltip/>
        <el-table-column label="适用违规类别" align="center" prop="category" show-overflow-tooltip/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:lawClause:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:lawClause:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改法规条款库对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="lawClauseFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="法规名称" prop="lawName">
          <el-input v-model="form.lawName" placeholder="请输入法规名称" />
        </el-form-item>
        <el-form-item label="条款号" prop="articleNo">
          <el-input v-model="form.articleNo" placeholder="请输入条款号" />
        </el-form-item>
        <el-form-item label="条款全文" prop="fullText">
            <el-input v-model="form.fullText" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="适用违规类别" prop="category">
          <el-input v-model="form.category" placeholder="请输入适用违规类别" />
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

<script setup name="LawClause" lang="ts">
import { listLawClause, getLawClause, delLawClause, addLawClause, updateLawClause } from '@/api/business/lawClause';
import { LawClauseVO, LawClauseQuery, LawClauseForm } from '@/api/business/lawClause/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const lawClauseList = ref<LawClauseVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const lawClauseFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: LawClauseForm = {
  clauseId: undefined,
  lawName: undefined,
  articleNo: undefined,
  fullText: undefined,
  category: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<LawClauseForm, LawClauseQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    lawName: undefined,
    articleNo: undefined,
    fullText: undefined,
    category: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    clauseId: [
      { required: true, message: "法条ID不能为空", trigger: "blur" }
    ],
    lawName: [
      { required: true, message: "法规名称不能为空", trigger: "blur" }
    ],
    fullText: [
      { required: true, message: "条款全文不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询法规条款库列表 */
const getList = async () => {
  loading.value = true;
  const res = await listLawClause(queryParams.value);
  lawClauseList.value = res.rows;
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
  lawClauseFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: LawClauseVO[]) => {
  ids.value = selection.map(item => item.clauseId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加法规条款库";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: LawClauseVO) => {
  reset();
  const _clauseId = row?.clauseId || ids.value[0]
  const res = await getLawClause(_clauseId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改法规条款库";
}

/** 提交按钮 */
const submitForm = () => {
  lawClauseFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.clauseId) {
        await updateLawClause(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addLawClause(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: LawClauseVO) => {
  const _clauseIds = row?.clauseId || ids.value;
  await proxy?.$modal.confirm('是否确认删除法规条款库编号为"' + _clauseIds + '"的数据项？').finally(() => loading.value = false);
  await delLawClause(_clauseIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/lawClause/export', {
    ...queryParams.value
  }, `lawClause_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
