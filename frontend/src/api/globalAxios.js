import axios from 'axios'

const globalAxios = axios.create({
    baseURL: import.meta.env.VITE_API_SERVER_URL,
    headers: {
        'Content-Type' : 'application/json'
    },

});

globalAxios.interceptors.request.use((config)=>{
    const token = localStorage.getAccess()
    if(token) config.headers.Authorization = `Bearer ${token}`

    return config
})

export default globalAxios