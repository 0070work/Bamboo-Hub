<template>
  <div class="base-table">
    <div v-if="$slots.toolbar" class="table-toolbar">
      <slot name="toolbar"></slot>
    </div>
    <el-table
      v-loading="loading"
      :data="tableData"
      :height="height"
      :max-height="maxHeight"
      :stripe="stripe"
      :border="border"
      :size="size"
      :default-sort="defaultSort"
      :row-key="rowKey"
      @sort-change="handleSortChange"
      @selection-change="handleSelectionChange"
      @row-click="handleRowClick"
      class="table"
    >
      <el-table-column
        v-if="showSelection"
        type="selection"
        width="55"
        :reserve-selection="reserveSelection"
      />
      <template v-for="column in columns" :key="column.prop">
        <el-table-column
          v-if="!column.type"
          :prop="column.prop"
          :label="column.label"
          :width="column.width"
          :min-width="column.minWidth"
          :sortable="column.sortable"
          :fixed="column.fixed"
          :align="column.align"
          :header-align="column.headerAlign"
        >
          <template v-if="column.template" #default="scope">
            <slot :name="column.template" :scope="scope"></slot>
          </template>
        </el-table-column>
        <el-table-column
          v-else
          :type="column.type"
          :label="column.label"
          :width="column.width"
          :fixed="column.fixed"
        >
          <template v-if="column.template" #default="scope">
            <slot :name="column.template" :scope="scope"></slot>
          </template>
        </el-table-column>
      </template>
    </el-table>
    <div v-if="showPagination" class="table-pagination">
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="pagination.pageSizes"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue';

const props = defineProps({
  loading: {
    type: Boolean,
    default: false,
  },
  tableData: {
    type: Array,
    default: () => [],
  },
  columns: {
    type: Array,
    default: () => [],
  },
  height: {
    type: [String, Number],
    default: '',
  },
  maxHeight: {
    type: [String, Number],
    default: '',
  },
  stripe: {
    type: Boolean,
    default: true,
  },
  border: {
    type: Boolean,
    default: false,
  },
  size: {
    type: String,
    default: 'medium',
  },
  defaultSort: {
    type: Object,
    default: () => ({}),
  },
  rowKey: {
    type: [String, Function],
    default: '',
  },
  showSelection: {
    type: Boolean,
    default: false,
  },
  reserveSelection: {
    type: Boolean,
    default: false,
  },
  showPagination: {
    type: Boolean,
    default: true,
  },
  pagination: {
    type: Object,
    default: () => ({
      currentPage: 1,
      pageSize: 10,
      pageSizes: [10, 20, 50, 100],
      total: 0,
    }),
  },
});

const emit = defineEmits([
  'sort-change',
  'selection-change',
  'row-click',
  'size-change',
  'current-change',
]);

const handleSortChange = (sort) => {
  emit('sort-change', sort);
};

const handleSelectionChange = (selection) => {
  emit('selection-change', selection);
};

const handleRowClick = (row, event, column) => {
  emit('row-click', row, event, column);
};

const handleSizeChange = (size) => {
  emit('size-change', size);
};

const handleCurrentChange = (current) => {
  emit('current-change', current);
};
</script>

<style scoped>
.base-table {
  width: 100%;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.table-toolbar {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  background-color: #fafafa;
}

.table {
  width: 100%;
}

.table-pagination {
  padding: 16px;
  border-top: 1px solid #f0f0f0;
  background-color: #fafafa;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}
</style>
