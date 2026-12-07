<script setup>
import { useRouter } from "vue-router";

// 게시글 카드 하나. 누르면 상세 화면(/posts/:id)으로 이동합니다.
const props = defineProps({
  post: { type: Object, required: true },
});

const router = useRouter();

function goDetail() {
  router.push({ name: "postDetail", params: { id: props.post.id } });
}
</script>

<template>
  <li class="post-item" @click="goDetail">
    <h3>{{ post.title }}</h3>
    <p>{{ post.content }}</p>
  </li>
</template>

<style scoped>
.post-item {
  padding: 16px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
}
.post-item h3 {
  margin: 0 0 4px;
  font-size: 16px;
}
.post-item p {
  margin: 0;
  color: #666;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
</style>
