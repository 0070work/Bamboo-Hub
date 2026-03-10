<template>
  <el-card :class="['base-card', cardClass]" :shadow="shadow" :body-style="bodyStyle">
    <template v-if="title || $slots.header" #header>
      <div class="card-header">
        <span v-if="title" class="card-title">{{ title }}</span>
        <slot v-else name="header"></slot>
        <div v-if="$slots.header - actions" class="header-actions">
          <slot name="header-actions"></slot>
        </div>
      </div>
    </template>
    <slot></slot>
  </el-card>
</template>

<script setup>
import { defineProps } from 'vue';

const props = defineProps({
  title: {
    type: String,
    default: '',
  },
  cardClass: {
    type: String,
    default: '',
  },
  shadow: {
    type: String,
    default: 'hover',
  },
  bodyStyle: {
    type: Object,
    default: () => ({}),
  },
});
</script>

<style scoped>
.base-card {
  border-radius: 12px;
  border: none;
  box-shadow:
    0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.base-card:hover {
  transform: translateY(-2px);
  box-shadow:
    0 10px 15px -3px rgba(0, 0, 0, 0.1),
    0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.base-card .el-card__body {
  padding: 20px;
}
</style>
