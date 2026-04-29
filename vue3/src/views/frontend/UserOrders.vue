<template>
  <div class="user-orders-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <router-link to="/home">首页</router-link>
          <span class="separator">&gt;</span>
          <span class="current">我的订单</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">我的订单</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <span class="divider-line"></span>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
        </div>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="page-body">
      <!-- 订单状态筛选 -->
      <div class="order-filter">
        <button
          v-for="tab in statusTabs"
          :key="tab.value"
          class="filter-tag"
          :class="{ active: currentStatus === tab.value }"
          @click="handleStatusChange(tab.value)"
        >{{ tab.label }}</button>
      </div>

      <!-- 订单表格 -->
      <table v-if="orderList.length > 0" class="orders-table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>商品</th>
            <th style="width:100px">数量</th>
            <th style="width:120px">金额</th>
            <th style="width:100px">状态</th>
            <th style="width:100px">下单时间</th>
            <th style="width:140px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orderList" :key="order.id">
            <td class="cell-no">{{ order.orderNo }}</td>
            <td class="cell-title">{{ order.mainProductTitle }}</td>
            <td class="cell-center">{{ order.itemCount }}件</td>
            <td class="cell-price">¥{{ order.payAmount }}</td>
            <td class="cell-center">
              <span class="status-tag" :class="'status-' + order.status">{{ order.statusName }}</span>
              <span v-if="order.refundStatus !== null && order.refundStatus !== undefined" class="refund-tag">{{ order.refundStatusName }}</span>
            </td>
            <td class="cell-center cell-time">{{ formatDate(order.createTime) }}</td>
            <td class="cell-center">
              <a class="table-link" @click="viewOrderDetail(order.id)">详情</a>
              <a v-if="order.status === 0" class="table-link danger" @click="handleCancelOrder(order.id)">取消</a>
              <a v-if="order.status === 2" class="table-link" @click="handleConfirmOrder(order.id)">确认收货</a>
            </td>
          </tr>
        </tbody>
      </table>

      <a-empty v-else description="暂无订单" style="padding: 60px 0;" />

      <!-- 分页 -->
      <div class="page-pagination" v-if="total > 0">
        <a-pagination
          v-model:current="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          show-size-changer
          @change="loadOrderList"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { Modal } from 'ant-design-vue';
import { getUserOrderPage, cancelOrder, confirmOrder } from '@/api/OrderApi';
import '@/styles/scroll-header.css';

const router = useRouter();

const orderList = ref([]);
const currentStatus = ref(null);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const statusTabs = [
  { label: '全部订单', value: null },
  { label: '待支付', value: 0 },
  { label: '已支付', value: 1 },
  { label: '已发货', value: 2 },
  { label: '已完成', value: 3 },
  { label: '已关闭', value: 4 },
];

const loadOrderList = () => {
  const params = { current: currentPage.value, size: pageSize.value };
  if (currentStatus.value !== null) params.status = currentStatus.value;
  getUserOrderPage(params, {
    onSuccess: (res) => { orderList.value = res.records || []; total.value = res.total || 0; }
  });
};

const handleStatusChange = (val) => {
  currentStatus.value = val;
  currentPage.value = 1;
  loadOrderList();
};

const viewOrderDetail = (orderId) => { router.push(`/orders/${orderId}`); };

const handleCancelOrder = (orderId) => {
  Modal.confirm({ title: '确认取消', content: '确定要取消该订单吗？',
    onOk: () => { cancelOrder(orderId, { successMsg: '订单已取消', onSuccess: () => { loadOrderList(); } }); }
  });
};

const handleConfirmOrder = (orderId) => {
  Modal.confirm({ title: '确认收货', content: '确定已收到商品吗？',
    onOk: () => { confirmOrder(orderId, { successMsg: '已确认收货', onSuccess: () => { loadOrderList(); } }); }
  });
};

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
};

onMounted(() => { loadOrderList(); });
</script>

<style scoped>
.user-orders-page { min-height: 100vh; }

/* 筛选栏 */
.order-filter { display: flex; gap: 12px; flex-wrap: wrap; margin-bottom: 28px; }

/* 订单表格 */
.orders-table { width: 100%; border-collapse: collapse; border: 1px solid #e8e0d4; }
.orders-table thead tr { background: url('@/assets/table-head.png') center/cover no-repeat; }
.orders-table th { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; font-size: 14px; color: #fff; letter-spacing: 2px; padding: 14px 16px; text-align: center; border: 1px solid rgba(255,255,255,0.15); }
.orders-table td { font-size: 14px; color: #555; padding: 14px 16px; border: 1px solid #e8e0d4; background: #fff; }
.orders-table tbody tr:hover td { background: #faf8f3; }

.cell-center { text-align: center; }
.cell-no { font-size: 13px; color: #999; }
.cell-title { font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; color: #2C2C2C; letter-spacing: 1px; }
.cell-price { text-align: center; font-size: 16px; font-weight: 600; color: #c5a572; }
.cell-time { font-size: 12px; color: #999; }

/* 状态标签 */
.status-tag { display: inline-block; font-size: 12px; padding: 2px 10px; border: 1px solid #e8e0d4; color: #999; font-family: 'FZQingKeBenYueSong','Noto Serif SC',serif; letter-spacing: 1px; }
.status-0 { border-color: #e6a23c; color: #e6a23c; }
.status-1 { border-color: #409eff; color: #409eff; }
.status-2 { border-color: #13c2c2; color: #13c2c2; }
.status-3 { border-color: #52c41a; color: #52c41a; }
.status-4 { border-color: #ccc; color: #ccc; }

.refund-tag { display: inline-block; font-size: 11px; padding: 1px 6px; border: 1px solid #D4282D; color: #D4282D; margin-left: 4px; }

/* 操作链接 */
.table-link { color: #D4282D; cursor: pointer; font-size: 13px; letter-spacing: 1px; margin: 0 4px; }
.table-link:hover { text-decoration: underline; }
.table-link.danger { color: #c5322d; }

/* 响应式 */
@media (max-width: 768px) {
  .orders-table th, .orders-table td { padding: 8px 10px; font-size: 12px; }
  .order-filter { gap: 8px; }
}
</style>
