// 게시글 관련 API 호출을 모아두는 파일
// View에서는 여기 함수만 불러다 쓰면 됩니다.
// TODO: 백엔드 주소/경로가 정해지면 BASE_URL과 경로를 맞춰주세요.

const BASE_URL = "/api/posts";

// 목록: type은 "guardian"(보호자) 또는 "helper"(도우미)
export async function getPosts(type) {
  const res = await fetch(`${BASE_URL}?type=${type}`);
  if (!res.ok) throw new Error("게시글 목록을 불러오지 못했어요");
  return res.json();
}

// 상세
export async function getPost(id) {
  const res = await fetch(`${BASE_URL}/${id}`);
  if (!res.ok) throw new Error("게시글을 불러오지 못했어요");
  return res.json();
}

// 작성
export async function createPost(data) {
  const res = await fetch(BASE_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error("게시글을 등록하지 못했어요");
  return res.json();
}
