import globalAxios from "./globalAxios";

export const login = (email, password) => globalAxios.post('/auth/login', {email, password})