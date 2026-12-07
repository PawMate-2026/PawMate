<script setup>
import PostItem from "./PostItem.vue";

// 부모가 넘겨준 게시글 배열을 그대로 그려주기만 하는 컴포넌트
defineProps({
  posts: { type: Array, default: () => [] },
});
</script>

<template>
  <ul class="post-list">
    <PostItem v-for="post in posts" :key="post.id" :post="post" />
    <li v-if="posts.length === 0" class="empty">아직 게시글이 없어요</li>
  </ul>
</template>

<style scoped>
.post-list {
  list-style: none;
  margin: 0;
  padding: 0;
}
.empty {
  padding: 40px 0;
  text-align: center;
  color: #999;
}
</style>
