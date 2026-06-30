<template>
  <div class="login-container member-theme">
    <div class="background-effects">
      <div class="glow glow-a"></div>
      <div class="glow glow-b"></div>
      <div class="glow glow-c"></div>
      <div class="mesh-overlay"></div>
      <div class="spotlight left"></div>
      <div class="spotlight right"></div>
      <div class="rope rope-top"></div>
      <div class="rope rope-mid"></div>
      <div class="rope rope-bottom"></div>
      <div class="badge-panel badge-left">READY FOR TRAINING</div>
      <div class="badge-panel badge-right">SPEED · STRENGTH · RHYTHM</div>
      <div class="dust" v-for="i in 12" :key="i" :class="`dust-${i}`"></div>
    </div>

    <div class="login-stage reverse-layout">
      <section class="hero-copy">
        <div class="hero-badge">SHUAI FENG FIGHT CLUB</div>
        <h1 class="fight-title">
          <span>搏击俱乐部管理系统</span>
        </h1>
        <p class="hero-subtitle">会员训练营 · 热血登录入口</p>
        <div class="hero-divider"></div>
        <div class="hero-tags">
          <span>MEMBER ACCESS</span>
          <span>TRAINING CAMP</span>
          <span>FIGHT MODE</span>
        </div>
      </section>

      <div class="login-wrapper">
        <div class="login-card">
          <div class="card-topline"></div>
          <div class="card-corner left-top"></div>
          <div class="card-corner right-bottom"></div>

          <div class="login-header">
            <div class="header-badge">MEMBER PORTAL</div>
            <h2>进入训练营</h2>
            <p>会员登录系统</p>
          </div>

          <el-form ref="loginFormRef" :model="loginForm" :rules="rules" class="login-form" @submit.prevent="handleLogin">
            <el-form-item prop="memberAccount">
              <el-input v-model="loginForm.memberAccount" placeholder="会员账号" size="large" :prefix-icon="User" class="form-input" />
            </el-form-item>

            <el-form-item prop="memberPassword">
              <el-input v-model="loginForm.memberPassword" type="password" placeholder="密码" size="large" :prefix-icon="Lock" show-password class="form-input" />
            </el-form-item>

            <el-form-item class="form-meta-row">
              <el-checkbox v-model="rememberPassword" class="remember-check">记住密码</el-checkbox>
              <span class="meta-chip">READY TO FIGHT</span>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" size="large" :loading="loading" class="login-btn" @click="handleLogin">
                <span class="btn-text">进入会员中心</span>
              </el-button>
            </el-form-item>

            <el-form-item>
              <el-button size="large" class="switch-btn" @click="goToAdminLogin">切换到管理员登录</el-button>
            </el-form-item>
          </el-form>

          <div class="security-info">
            <el-icon><Warning /></el-icon>
            <span>连续 5 次失败将锁定账户 30 分钟</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'
import { User, Lock, Warning } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const loginFormRef = ref(null)
const loading = ref(false)
const rememberPassword = ref(false)

const loginForm = reactive({ memberAccount: '', memberPassword: '' })

const rules = {
  memberAccount: [{ required: true, message: '请输入会员账号', trigger: 'blur' }],
  memberPassword: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await authStore.userLogin(loginForm)
    } finally {
      loading.value = false
    }
  })
}

const goToAdminLogin = () => router.push('/login')
</script>

<style scoped>
.login-container {
  --bg1:#090909; --bg2:#171717; --panel:rgba(18,18,18,.86); --line:rgba(255,255,255,.09);
  --red:#bb232d; --red2:#ff6a57; --text:#f5efe7; --soft:rgba(245,239,231,.72); --dim:rgba(245,239,231,.48);
  position:relative; min-height:100vh; overflow:hidden;
  background:radial-gradient(circle at 18% 22%, rgba(187,35,45,.18), transparent 26%), radial-gradient(circle at 82% 16%, rgba(255,106,87,.12), transparent 22%), linear-gradient(135deg,#070707 0%,#101010 45%,#1c1c1c 100%);
}
.background-effects{position:absolute;inset:0;pointer-events:none}
.glow{position:absolute;border-radius:50%;filter:blur(90px)}
.glow-a{width:360px;height:360px;left:-60px;top:-90px;background:rgba(187,35,45,.28);animation:drift 12s ease-in-out infinite}
.glow-b{width:420px;height:420px;right:-120px;top:14%;background:rgba(118,118,118,.18);animation:drift 16s ease-in-out infinite reverse}
.glow-c{width:280px;height:280px;left:46%;bottom:-80px;background:rgba(255,106,87,.16);animation:drift 14s ease-in-out infinite}
.mesh-overlay{position:absolute;inset:0;background-image:linear-gradient(rgba(255,255,255,.04) 1px,transparent 1px),linear-gradient(90deg,rgba(255,255,255,.04) 1px,transparent 1px);background-size:72px 72px;mask-image:radial-gradient(circle at center, black 45%, transparent 88%);opacity:.28}
.spotlight{position:absolute;top:-16%;width:38vw;height:70vh;background:linear-gradient(to bottom, rgba(255,255,255,.11), transparent 70%);filter:blur(12px);opacity:.2}
.spotlight.left{left:-8%;transform:rotate(-18deg)} .spotlight.right{right:-8%;transform:rotate(18deg)}
.rope{position:absolute;left:0;width:100%;height:3px;background:linear-gradient(90deg,transparent,rgba(255,106,87,.52),transparent);box-shadow:0 0 12px rgba(187,35,45,.32)}
.rope-top{top:18%}.rope-mid{top:48%;opacity:.48}.rope-bottom{top:78%;opacity:.36}
.badge-panel{position:absolute;padding:10px 16px;border:1px solid rgba(255,255,255,.08);background:rgba(10,10,10,.44);color:rgba(245,239,231,.38);font-size:12px;letter-spacing:3px}
.badge-left{left:30px;top:30px}.badge-right{right:30px;bottom:30px}
.dust{position:absolute;width:4px;height:4px;border-radius:50%;background:rgba(255,255,255,.45);box-shadow:0 0 8px rgba(255,255,255,.2);animation:dustFloat linear infinite}
.dust-1{left:8%;top:20%;animation-duration:10s}.dust-2{left:16%;top:66%;animation-duration:14s}.dust-3{left:24%;top:40%;animation-duration:12s}.dust-4{left:35%;top:18%;animation-duration:11s}.dust-5{left:42%;top:78%;animation-duration:13s}.dust-6{left:53%;top:30%;animation-duration:15s}.dust-7{left:61%;top:60%;animation-duration:10s}.dust-8{left:69%;top:16%;animation-duration:12s}.dust-9{left:76%;top:52%;animation-duration:14s}.dust-10{left:84%;top:24%;animation-duration:11s}.dust-11{left:90%;top:70%;animation-duration:13s}.dust-12{left:47%;top:12%;animation-duration:9s}
.login-stage{position:relative;z-index:1;min-height:100vh;display:flex;align-items:center;justify-content:center;gap:72px;padding:48px 6vw}.reverse-layout{flex-direction:row-reverse}
.hero-copy{max-width:none;color:var(--text);flex:0 1 auto}
.hero-badge{display:inline-block;margin-bottom:18px;padding:8px 14px;border:1px solid rgba(255,255,255,.12);background:rgba(255,255,255,.04);color:var(--soft);letter-spacing:3px;font-size:12px}
.hero-copy h1,.login-header h2{margin:0;font-family:Impact,Haettenschweiler,'Arial Black','Microsoft YaHei',sans-serif;letter-spacing:2px;color:#f8f1e7;text-shadow:0 0 30px rgba(187,35,45,.18)}
.fight-title{position:relative;display:inline-flex;align-items:center;justify-content:center;padding:.08em .16em .14em;isolation:isolate}
.fight-title::before{content:'';position:absolute;inset:18% -2% 12%;background:linear-gradient(180deg, rgba(255,255,255,.16), rgba(255,255,255,0) 42%);opacity:.35;transform:skewX(-10deg);z-index:0}
.fight-title::after{content:'';position:absolute;left:2%;right:2%;bottom:.06em;height:.2em;background:linear-gradient(90deg, transparent, rgba(187,35,45,.65), rgba(255,106,87,.9), rgba(187,35,45,.65), transparent);filter:blur(4px);z-index:0}
.fight-title span{position:relative;z-index:1;display:block;font-family:'Arial Black','Microsoft YaHei',sans-serif;font-weight:900;font-size:clamp(2.55rem,4.6vw,5.1rem);line-height:.95;white-space:nowrap;letter-spacing:.08em;color:#f4ede5;text-transform:uppercase;text-shadow:0 1px 0 rgba(255,255,255,.35),0 3px 0 rgba(124,124,124,.5),0 5px 0 rgba(78,78,78,.55),0 7px 18px rgba(0,0,0,.58),0 0 24px rgba(187,35,45,.22);background:linear-gradient(180deg,#fff8f0 0%,#f0e5d5 24%,#d7c9b8 45%,#7d7a76 68%,#f8ede0 100%);-webkit-background-clip:text;background-clip:text;-webkit-text-fill-color:transparent;filter:drop-shadow(0 0 12px rgba(187,35,45,.22))}
.hero-copy h1{font-size:clamp(2.4rem,4.2vw,4.8rem);line-height:1;white-space:nowrap;display:block}
.hero-subtitle{margin-top:18px;color:#ff927e;font-size:18px;letter-spacing:4px;font-weight:700}
.hero-divider{width:120px;height:4px;margin:24px 0 22px;background:linear-gradient(90deg,var(--red),var(--red2),transparent)}
.hero-description{max-width:460px;color:var(--soft);font-size:16px;line-height:1.9}
.hero-tags{display:flex;flex-wrap:wrap;gap:12px;margin-top:28px}
.hero-tags span{padding:8px 14px;border-radius:999px;border:1px solid rgba(187,35,45,.38);background:rgba(187,35,45,.08);color:#f4d0cc;font-size:12px;letter-spacing:1px}
.login-card{position:relative;width:430px;padding:40px 34px 30px;border:1px solid var(--line);border-radius:24px;background:linear-gradient(180deg, rgba(255,255,255,.04), transparent 24%), linear-gradient(145deg, rgba(187,35,45,.1), rgba(16,16,16,.92) 36%, rgba(26,26,26,.96) 100%);box-shadow:0 30px 80px rgba(0,0,0,.45), inset 0 1px 0 rgba(255,255,255,.08), inset 0 0 30px rgba(187,35,45,.08);backdrop-filter:blur(12px)}
.card-topline{position:absolute;top:0;left:24px;right:24px;height:4px;border-radius:999px;background:linear-gradient(90deg,transparent,var(--red),var(--red2),transparent);box-shadow:0 0 16px rgba(187,35,45,.28)}
.card-corner{position:absolute;width:44px;height:44px}.left-top{top:14px;left:14px;border-top:2px solid rgba(255,255,255,.24);border-left:2px solid rgba(255,255,255,.24)}.right-bottom{right:14px;bottom:14px;border-right:2px solid rgba(187,35,45,.42);border-bottom:2px solid rgba(187,35,45,.42)}
.login-header{text-align:center;margin-bottom:30px}.header-badge{display:inline-flex;align-items:center;justify-content:center;min-width:150px;height:34px;margin-bottom:18px;padding:0 18px;border-radius:999px;background:linear-gradient(90deg, rgba(187,35,45,.16), rgba(255,106,87,.12));border:1px solid rgba(187,35,45,.42);color:#ffab9f;font-size:12px;font-weight:800;letter-spacing:2px}
.login-header h2{font-size:34px}.login-header p{margin-top:10px;color:var(--dim);font-size:13px;letter-spacing:2px}
:deep(.el-form-item){margin-bottom:20px}
:deep(.form-input .el-input__wrapper){min-height:48px;border-radius:14px;background:rgba(255,255,255,.05);box-shadow:inset 0 0 0 1px rgba(255,255,255,.06);transition:.25s ease}
:deep(.form-input .el-input__wrapper:hover){background:rgba(255,255,255,.07);box-shadow:inset 0 0 0 1px rgba(187,35,45,.28),0 0 18px rgba(187,35,45,.12)}
:deep(.form-input .el-input__wrapper.is-focus){background:rgba(255,255,255,.08);box-shadow:inset 0 0 0 1px rgba(255,106,87,.55),0 0 22px rgba(187,35,45,.2)}
:deep(.form-input .el-input__inner){color:var(--text);font-size:14px}
:deep(.form-input .el-input__inner::placeholder){color:rgba(245,239,231,.36)}
:deep(.form-input .el-icon),:deep(.form-input .el-input__password .el-icon){color:rgba(245,239,231,.56)}
.form-meta-row :deep(.el-form-item__content){display:flex;align-items:center;justify-content:space-between}.remember-check{font-size:13px}
:deep(.remember-check .el-checkbox__label){color:var(--soft)} :deep(.remember-check .el-checkbox__inner){background:rgba(255,255,255,.03);border-color:rgba(255,255,255,.18)} :deep(.remember-check .el-checkbox__input.is-checked .el-checkbox__inner){background-color:var(--red);border-color:var(--red)}
.meta-chip{padding:6px 10px;border-radius:999px;background:rgba(255,255,255,.04);border:1px solid rgba(255,255,255,.08);color:#cfcfcf;font-size:11px;letter-spacing:1.1px}
.login-btn,.switch-btn{width:100%;height:48px;border-radius:14px;font-size:15px;font-weight:700;letter-spacing:1px}.login-btn{border:none;background:linear-gradient(135deg,#a71720 0%,#bb232d 48%,#ff6a57 100%);box-shadow:0 16px 30px rgba(167,23,32,.28)}.login-btn:hover{transform:translateY(-1px);box-shadow:0 18px 34px rgba(167,23,32,.34)}.btn-text{color:#fff7f6}.switch-btn{border:1px solid rgba(255,255,255,.1);color:var(--text);background:rgba(255,255,255,.04)}.switch-btn:hover{color:#fff;border-color:rgba(255,106,87,.35);background:rgba(255,106,87,.08)}
.security-info{display:flex;align-items:center;justify-content:center;gap:8px;margin-top:10px;color:var(--dim);font-size:12px;letter-spacing:.6px}
@keyframes drift{0%,100%{transform:translate3d(0,0,0)}50%{transform:translate3d(0,24px,0)}}
@keyframes dustFloat{0%,100%{transform:translateY(0) scale(1);opacity:.15}50%{transform:translateY(-18px) scale(1.6);opacity:.65}}
@media (max-width:1180px){.login-stage{flex-direction:column;gap:36px;padding:40px 24px}.hero-copy{max-width:none;text-align:center}.fight-title span,.hero-copy h1{white-space:normal}.hero-divider{margin-left:auto;margin-right:auto}.hero-tags{justify-content:center}}
@media (max-width:640px){.badge-panel,.rope{display:none}.login-stage{padding:28px 16px}.login-card{width:100%;padding:32px 22px 24px;border-radius:20px}.hero-badge,.hero-subtitle,.hero-tags{display:none}.login-header h2{font-size:28px}}
</style>
