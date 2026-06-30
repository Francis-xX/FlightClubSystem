import { ref, onMounted } from 'vue'

export function useDarkTheme() {
    const isDark = ref(false)

    const toggleDark = () => {
        isDark.value = !isDark.value
        updateTheme()
    }

    const updateTheme = () => {
        const html = document.documentElement
        if (isDark.value) {
            html.classList.add('dark')
            localStorage.setItem('theme', 'dark')
        } else {
            html.classList.remove('dark')
            localStorage.setItem('theme', 'light')
        }
    }

    onMounted(() => {
        const savedTheme = localStorage.getItem('theme')
        const systemDark = window.matchMedia('(prefers-color-scheme: dark)').matches

        if (savedTheme === 'dark' || (!savedTheme && systemDark)) {
            isDark.value = true
            document.documentElement.classList.add('dark')
        } else {
            isDark.value = false
            document.documentElement.classList.remove('dark')
        }
    })

    return {
        isDark,
        toggleDark
    }
}
