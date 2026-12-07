<script setup>
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getPost } from "../../api/post.js";

const route = useRoute();
const router = useRouter();

const post = ref(null);

// 주소의 /posts/:id 에서 id를 꺼내 해당 글을 불러옴
onMounted(async () => {
  try {
    post.value = await getPost(route.params.id);
  } catch (e) {
    console.error(e);
  }
});
</script>

<template>
  <div class="post-detail">
    <button @click="router.back()">← 뒤로</button>
    <template v-if="post">
      <h2>{{ post.title }}</h2>
      <p>{{ post.content }}</p>
    </template>
    <p v-else>불러오는 중...</p>
  </div>
</template>

<style scoped>
.post-detail {
  padding: 16px;
}
</style>
