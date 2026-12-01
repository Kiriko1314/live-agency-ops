<template>
  <div class="p-2 biz-page">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="mb-[10px]">
        <el-card shadow="hover">
          <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="商品名称" prop="goodsName">
              <el-input v-model="queryParams.goodsName" placeholder="请输入商品名称" clearable @keyup.enter="handleQuery" />
            </el-form-item>
            <el-form-item label="商品类目" prop="category">
              <el-input v-model="queryParams.category" placeholder="请输入商品类目" clearable @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:orderGoods:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:orderGoods:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:orderGoods:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:orderGoods:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" border :data="orderGoodsList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="商单商品ID" align="center" prop="goodsId" v-if="true" show-overflow-tooltip/>
        <el-table-column label="商单ID" align="center" prop="orderId" show-overflow-tooltip/>
        <el-table-column label="商品名称" align="center" prop="goodsName" show-overflow-tooltip/>
        <el-table-column label="商品类目" align="center" prop="category" show-overflow-tooltip/>
        <el-table-column label="预检状态" align="center" prop="precheckStatus" show-overflow-tooltip :formatter="(_r, _c, v) => bizFmt('precheckStatus', v)"/>
        <el-table-column label="创建时间" align="center" prop="createdAt" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.createdAt, '{y}-{m}-{d}') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right"  class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:orderGoods:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:orderGoods:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改商单商品对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="orderGoodsFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商单ID" prop="orderId">
          <el-input v-model="form.orderId" placeholder="请输入商单ID" />
        </el-form-item>
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品类目" prop="category">
          <el-input v-model="form.category" placeholder="请输入商品类目" />
        </el-form-item>
              <el-form-item label="预检状态" prop="precheckStatus">
          <el-select v-model="form.precheckStatus" placeholder="请选择预检状态" clearable>
            <el-option v-for="o in bizOpt('precheckStatus')" :key="String(o.value)" :label="o.label" :value="o.value" />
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

<script setup name="OrderGoods" lang="ts">
import { listOrderGoods, getOrderGoods, delOrderGoods, addOrderGoods, updateOrderGoods } from '@/api/business/orderGoods';
import { bizOpt, bizFmt } from '@/views/business/biz-ui';
import { OrderGoodsVO, OrderGoodsQuery, OrderGoodsForm } from '@/api/business/orderGoods/types';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const orderGoodsList = ref<OrderGoodsVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const orderGoodsFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: OrderGoodsForm = {
  goodsId: undefined,
  orderId: undefined,
  goodsName: undefined,
  category: undefined,
  precheckStatus: undefined,
  createdAt: undefined,
  updatedAt: undefined,
  deleted: undefined
}
const data = reactive<PageData<OrderGoodsForm, OrderGoodsQuery>>({
  form: {...initFormData},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderId: undefined,
    goodsName: undefined,
    category: undefined,
    precheckStatus: undefined,
    createdAt: undefined,
    updatedAt: undefined,
    deleted: undefined,
    params: {
    }
  },
  rules: {
    goodsId: [
      { required: true, message: "商单商品ID不能为空", trigger: "blur" }
    ],
    orderId: [
      { required: true, message: "商单ID不能为空", trigger: "blur" }
    ],
    goodsName: [
      { required: true, message: "商品名称不能为空", trigger: "blur" }
    ],
    precheckStatus: [
      { required: true, message: "预检状态不能为空", trigger: "change" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询商单商品列表 */
const getList = async () => {
  loading.value = true;
  const res = await listOrderGoods(queryParams.value);
  orderGoodsList.value = res.rows;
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
  orderGoodsFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: OrderGoodsVO[]) => {
  ids.value = selection.map(item => item.goodsId);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加商单商品";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: OrderGoodsVO) => {
  reset();
  const _goodsId = row?.goodsId || ids.value[0]
  const res = await getOrderGoods(_goodsId);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改商单商品";
}

/** 提交按钮 */
const submitForm = () => {
  orderGoodsFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.goodsId) {
        await updateOrderGoods(form.value).finally(() =>  buttonLoading.value = false);
      } else {
        await addOrderGoods(form.value).finally(() =>  buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("操作成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: OrderGoodsVO) => {
  const _goodsIds = row?.goodsId || ids.value;
  await proxy?.$modal.confirm('是否确认删除商单商品编号为"' + _goodsIds + '"的数据项？').finally(() => loading.value = false);
  await delOrderGoods(_goodsIds);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/orderGoods/export', {
    ...queryParams.value
  }, `orderGoods_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
