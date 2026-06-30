import { defineStore } from 'pinia'
import { adminLogin, userLogin, logout } from '../api/auth'
import { ElMessage } from 'element-plus'
import router from '../router'

export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || '',
        userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
        userType: localStorage.getItem('userType') || '' // 'admin' or 'user'
    }),

    getters: {
        isLoggedIn: (state) => !!state.token,
        isAdmin: (state) => state.userType === 'admin',
        isUser: (state) => state.userType === 'user'
    },

    actions: {
        // 管理员登录
        async adminLogin(loginData) {
            try {
                const response = await adminLogin(loginData)
                if (response.success) {
                    this.token = response.data.token
                    this.userInfo = response.data.userInfo
                    this.userType = 'admin'

                    localStorage.setItem('token', this.token)
                    localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
                    localStorage.setItem('userType', 'admin')

                    ElMessage.success('登录成功')
                    router.push('/admin/dashboard')
                    return true
                } else {
                    ElMessage.error(response.message || '登录失败')
                    return false
                }
            } catch (error) {
                ElMessage.error('登录失败，请检查网络连接')
                return false
            }
        },

        // 会员登录
        async userLogin(loginData) {
            try {
                console.log('Starting user login...')
                const response = await userLogin(loginData)
                console.log('Login response:', response)

                if (response.success) {
                    this.token = response.data.token
                    this.userInfo = response.data.userInfo
                    this.userType = 'user'

                    localStorage.setItem('token', this.token)
                    localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
                    localStorage.setItem('userType', 'user')

                    console.log('After login - state:', {
                        token: this.token,
                        userInfo: this.userInfo,
                        userType: this.userType,
                        isLoggedIn: this.isLoggedIn,
                        isUser: this.isUser
                    })

                    ElMessage.success('登录成功')

                    // 使用 setTimeout 确保状态已更新
                    setTimeout(() => {
                        router.push('/user/main')
                    }, 100)

                    return true
                } else {
                    ElMessage.error(response.message || '登录失败')
                    return false
                }
            } catch (error) {
                console.error('Login error:', error)
                ElMessage.error('登录失败，请检查网络连接')
                return false
            }
        },

        // 退出登录
        async logout() {
            try {
                await logout()
            } catch (error) {
                console.error('退出登录失败:', error)
            } finally {
                this.token = ''
                this.userInfo = null
                this.userType = ''

                localStorage.removeItem('token')
                localStorage.removeItem('userInfo')
                localStorage.removeItem('userType')

                router.push('/login')
                ElMessage.success('已退出登录')
            }
        }
    }
})
