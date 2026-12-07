<script setup>
import { ref, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import PostTabs from "../../components/post/PostTabs.vue";
import PostList from "../../components/post/PostList.vue";
import { getPosts } from "../../api/post.js";

const route = useRoute();
const router = useRouter();

// 탭 값은 URL 쿼리(?type=guardian)에 저장해요.
// 상세 화면에서 뒤로가기 해도 보던 탭이 유지됩니다.
const type = computed({
  get: () => route.query.type || "guardian",
  set: (value) => router.replace({ query: { type: value } }),
});

const posts = ref([]);

async function loadPosts() {
  try {
    posts.value = await getPosts(type.value);
  } catch (e) {
    console.error(e);
    posts.value = [];
  }
}

// 탭이 바뀔 때마다(그리고 처음 들어왔을 때) 목록을 다시 불러옴
watch(type, loadPosts, { immediate: true });

function goWrite() {
  router.push({ name: "postWrite", query: { type: type.value } });
}
</script>

<template>
  <div class="home">
    <PostTabs v-model="type" />
    <PostList :posts="posts" />
    <button class="write-btn" @click="goWrite">글쓰기</button>
  </div>
</template>

<style scoped>
.write-btn {
  position: fixed;
  right: 20px;
  bottom: 80px;
  padding: 12px 18px;
  border: none;
  border-radius: 24px;
  cursor: pointer;
}
</style>
