<script setup>
// 폼 한 칸: 라벨 + (오른쪽 옵션) + 입력칸
// 사용법:
// <FormField label="산책 시간">
//   <template #action> 오른쪽에 둘 것 </template>
//   입력칸
// </FormField>
defineProps({
  label: { type: String, required: true },
});
</script>

<template>
  <section class="form-field">
    <div class="field-head">
      <span class="label">{{ label }}</span>
      <slot name="action" />
    </div>
    <slot />
  </section>
</template>

<style scoped>
.form-field {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.field-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.label {
  font-size: 16px;
  font-weight: 500;
}
</style>
