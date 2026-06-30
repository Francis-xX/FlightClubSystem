<template>
  <div class="user-main">
    <!-- 欢迎横幅 - 增强版 -->
    <div class="welcome-banner">
      <div class="banner-bg-decoration"></div>
      <div class="banner-content">
        <div class="welcome-text">
          <h1 class="welcome-title">
            <span class="wave-emoji">👋</span>
            欢迎回来，{{ memberName }}！
          </h1>
          <p class="welcome-subtitle">这里是您的健身管理中心，开始今天的健身计划吧</p>
          <div class="member-badge">
            <el-icon><Trophy /></el-icon>
            <span>会员等级：{{ memberLevel }}</span>
          </div>
        </div>
        <div class="banner-illustration">
          <div class="floating-icon icon-1">💪</div>
          <div class="floating-icon icon-2">🏃</div>
          <div class="floating-icon icon-3">⚡</div>
        </div>
      </div>
    </div>

    <!-- 快捷卡片 - 增强版 -->
    <div class="quick-cards">
      <div class="quick-card gradient-primary" @click="goTo('/user/profile')">
        <div class="card-icon">
          <el-icon :size="32"><User /></el-icon>
        </div>
        <div class="card-info">
          <h3>个人信息</h3>
          <p>查看和编辑您的个人资料</p>
        </div>
        <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        <div class="card-glow"></div>
      </div>

      <div class="quick-card gradient-success" @click="goTo('/user/apply-class')">
        <div class="card-icon">
          <el-icon :size="32"><TrophyBase /></el-icon>
        </div>
        <div class="card-info">
          <h3>课程报名</h3>
          <p>选择并报名您感兴趣的课程</p>
        </div>
        <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        <div class="card-glow"></div>
      </div>

      <div class="quick-card gradient-info" @click="goTo('/user/classes')">
        <div class="card-icon">
          <el-icon :size="32"><Calendar /></el-icon>
        </div>
        <div class="card-info">
          <h3>我的课程</h3>
          <p>查看您已报名的课程安排</p>
        </div>
        <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        <div class="card-glow"></div>
      </div>

      <div class="quick-card gradient-warning">
        <div class="card-icon">
          <el-icon :size="32"><Clock /></el-icon>
        </div>
        <div class="card-info">
          <h3>剩余课时</h3>
          <h2 class="class-count">{{ remainingClasses }}</h2>
        </div>
        <div class="card-glow"></div>
      </div>
    </div>

    <!-- 通知中心 -->
    <div class="notifications-section custom-card">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><Bell /></el-icon>
          <span>通知中心</span>
        </h2>
        <div class="header-actions">
          <el-button size="small" @click="markAllRead">
            <el-icon><Check /></el-icon>
            全部标记为已读
          </el-button>
          <el-button size="small" type="primary" @click="loadNotifications">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </div>

      <div class="notifications-list">
        <el-empty v-if="notifications.length === 0" description="暂无通知" />
        
        <div
          v-for="notification in notifications"
          :key="notification.id"
          class="notification-item"
          :class="{ 'unread': !notification.read }"
          @click="viewNotification(notification)"
        >
          <div class="notification-icon" :class="`type-${notification.type}`">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="notification-content">
            <h4 class="notification-title">
              {{ notification.title }}
              <el-tag v-if="!notification.read" type="danger" size="small">新</el-tag>
            </h4>
            <p class="notification-message">{{ notification.message }}</p>
            <span class="notification-time">{{ notification.date }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 每日健身建议 - 全新设计 -->
    <div class="fitness-tips custom-card">
      <div class="tips-header">
        <h2 class="section-title">
          <el-icon><Star /></el-icon>
          <span>每日健身建议</span>
        </h2>
        <el-button size="small" @click="refreshTips">
          <el-icon><Refresh /></el-icon>
          换一批
        </el-button>
      </div>
      
      <div class="tips-grid">
        <div 
          v-for="(tip, index) in displayedTips" 
          :key="index"
          class="tip-card"
          :style="{ borderLeftColor: tip.color }"
        >
          <div class="tip-header">
            <div class="tip-icon-wrapper" :style="{ backgroundColor: tip.color + '20' }">
              <span class="tip-emoji">{{ tip.emoji }}</span>
            </div>
            <el-tag :type="tip.tagType" size="small">{{ tip.category }}</el-tag>
          </div>
          <h4 class="tip-title">{{ tip.title }}</h4>
          <p class="tip-content">{{ tip.content }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../store/auth'
import { ElMessage } from 'element-plus'
import {
  Trophy,
  User,
  TrophyBase,
  Calendar,
  Clock,
  Bell,
  Check,
  Refresh,
  Star,
  ArrowRight
} from '@element-plus/icons-vue'
import { 
  getMemberNotifications, 
  markNotificationAsRead, 
  markAllNotificationsAsRead 
} from '../../api/notification'

const router = useRouter()
const authStore = useAuthStore()

const notifications = ref([])
const loading = ref(false)

const memberName = computed(() => {
  return authStore.userInfo?.memberName || '用户'
})

const memberLevel = computed(() => {
  return authStore.userInfo?.cardClass || '普通会员'
})

const remainingClasses = computed(() => {
  return authStore.userInfo?.cardNextClass || 0
})

// 真实健身建议数据库
const fitnessTipsDatabase = [
  // 运动技巧类
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '🏋️',
    color: '#10B981',
    title: '热身很重要',
    content: '运动前进行5-10分钟热身，可以有效预防运动损伤，提高运动表现'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '📈',
    color: '#10B981',
    title: '循序渐进',
    content: '新手应从低强度开始，逐步增加运动量，避免过度训练导致受伤'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '💨',
    color: '#10B981',
    title: '正确呼吸',
    content: '力量训练时，用力时呼气，放松时吸气，保持呼吸节奏'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '✅',
    color: '#10B981',
    title: '动作标准',
    content: '宁可减少重量，也要保证动作标准，避免受伤'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '🧘',
    color: '#10B981',
    title: '拉伸放松',
    content: '运动后进行10-15分钟拉伸，帮助肌肉恢复，减少酸痛'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '🐢',
    color: '#10B981',
    title: '控制离心',
    content: '放下重量的过程要缓慢控制（离心收缩），这通常比举起更能刺激肌肉生长'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '🔄',
    color: '#10B981',
    title: '组间休息',
    content: '根据训练目标调整休息时间，增肌通常休息60-90秒，力量举则需3-5分钟'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '👣',
    color: '#10B981',
    title: '核心收紧',
    content: '不仅是练腹肌，在做深蹲、硬拉等复合动作时，始终收紧核心能保护脊柱'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '🏃',
    color: '#10B981',
    title: '有氧结合',
    content: '力量训练结束后进行20分钟低强度有氧，有助于燃脂且不流失肌肉'
  },
  {
    category: '运动技巧',
    tagType: 'success',
    emoji: '📝',
    color: '#10B981',
    title: '训练计划',
    content: '不要每次去健身房都随性练，制定周期性的训练计划会让进步更明显'
  },

  // 营养建议类
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🍎',
    color: '#F59E0B',
    title: '运动前补充',
    content: '运动前1-2小时适量进食，提供能量，避免空腹运动'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🥩',
    color: '#F59E0B',
    title: '蛋白质摄入',
    content: '力量训练后30分钟内补充蛋白质，促进肌肉生长和修复'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '💧',
    color: '#F59E0B',
    title: '水分补充',
    content: '运动中每15-20分钟补充150-200ml水分，保持身体水分平衡'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🥗',
    color: '#F59E0B',
    title: '均衡饮食',
    content: '保持碳水、蛋白质、脂肪的合理比例，营养全面均衡'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🍌',
    color: '#F59E0B',
    title: '运动后恢复',
    content: '运动后补充碳水化合物和蛋白质，加速身体恢复'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🥦',
    color: '#F59E0B',
    title: '膳食纤维',
    content: '每餐摄入足够的蔬菜，膳食纤维能增加饱腹感并维持肠道健康'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '☕',
    color: '#F59E0B',
    title: '黑咖啡',
    content: '运动前30分钟喝一杯无糖黑咖啡，可以提高代谢率和训练专注度'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🧂',
    color: '#F59E0B',
    title: '控制钠摄入',
    content: '避免过度加工食品，过多的盐分会导致身体水肿，影响代谢'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🍬',
    color: '#F59E0B',
    title: '控糖',
    content: '减少精制糖的摄入（如奶茶、蛋糕），它们是导致脂肪堆积的元凶'
  },
  {
    category: '营养建议',
    tagType: 'warning',
    emoji: '🍳',
    color: '#F59E0B',
    title: '优质脂肪',
    content: '不要害怕脂肪，适量摄入坚果、牛油果等优质脂肪对激素水平很重要'
  },

  // 恢复与休息类
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '😴',
    color: '#3B82F6',
    title: '充足睡眠',
    content: '每晚保证7-9小时睡眠，促进身体恢复和肌肉生长'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '🛌',
    color: '#3B82F6',
    title: '休息日',
    content: '每周至少安排1-2天休息，让肌肉充分恢复'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '🧊',
    color: '#3B82F6',
    title: '冰敷热敷',
    content: '急性损伤用冰敷，慢性酸痛用热敷，促进恢复'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '💆',
    color: '#3B82F6',
    title: '按摩放松',
    content: '使用泡沫轴进行肌肉放松，缓解肌肉紧张'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '👂',
    color: '#3B82F6',
    title: '听从身体',
    content: '感到过度疲劳或疼痛时，及时休息，不要勉强'
  },
{
    category: '恢复休息',
    tagType: 'info',
    emoji: '🚶',
    color: '#3B82F6',
    title: '动态恢复',
    content: '休息日不要完全躺平，散步或瑜伽等低强度活动能加速乳酸代谢'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '📱',
    color: '#3B82F6',
    title: '睡前远离屏幕',
    content: '睡前1小时减少手机使用，蓝光会抑制褪黑素分泌，影响睡眠质量'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '🛁',
    color: '#3B82F6',
    title: '温水澡',
    content: '运动后洗个温水澡可以促进血液循环，缓解肌肉紧张和疲劳'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '🌞',
    color: '#3B82F6',
    title: '晒晒太阳',
    content: '每天适当晒太阳补充维生素D，对骨骼健康和情绪调节都有帮助'
  },
  {
    category: '恢复休息',
    tagType: 'info',
    emoji: '💓',
    color: '#3B82F6',
    title: '监测心率',
    content: '关注晨起静息心率，如果突然升高，说明身体可能处于过度疲劳状态'
  },

  // 心理健康类
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '🎯',
    color: '#6366F1',
    title: '设定目标',
    content: '制定清晰可达成的健身目标，保持动力和方向'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '😊',
    color: '#6366F1',
    title: '享受过程',
    content: '选择自己喜欢的运动方式，让健身成为乐趣而非负担'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '👥',
    color: '#6366F1',
    title: '找伴同行',
    content: '和朋友一起健身，互相鼓励，增加坚持的动力'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '📊',
    color: '#6366F1',
    title: '记录进步',
    content: '记录训练数据，看到自己的进步，增强信心'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '💪',
    color: '#6366F1',
    title: '积极心态',
    content: '不要过分追求完美，享受健身带来的快乐和成就感'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '⏳',
    color: '#6366F1',
    title: '保持耐心',
    content: '身材改变需要时间，不要因为短期没看到变化就放弃，坚持是关键'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '🙅',
    color: '#6366F1',
    title: '拒绝比较',
    content: '不要和网红或他人比较，每个人的基础和基因不同，关注自己的进步'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '🧠',
    color: '#6366F1',
    title: '念动一致',
    content: '训练时专注感受目标肌肉的发力，而不是单纯地把重物举起来'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '🎉',
    color: '#6366F1',
    title: '自我奖励',
    content: '达成阶段性目标后，奖励自己一套新装备或一次放松，形成正向反馈'
  },
  {
    category: '心理健康',
    tagType: 'primary',
    emoji: '🗓️',
    color: '#6366F1',
    title: '习惯养成',
    content: '把运动变成像刷牙一样的习惯，而不是需要消耗意志力去完成的任务'
  },

  // 安全提示类
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '⚠️',
    color: '#EF4444',
    title: '检查器械',
    content: '使用前检查健身器械是否完好，确保安全'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '👟',
    color: '#EF4444',
    title: '穿着合适',
    content: '穿着运动服和运动鞋，避免穿拖鞋或不合适的服装'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '🚫',
    color: '#EF4444',
    title: '量力而行',
    content: '不要盲目攀比，根据自身情况选择合适的运动强度'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '🙋',
    color: '#EF4444',
    title: '及时求助',
    content: '遇到问题及时向教练求助，不要自己盲目尝试'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '🤒',
    color: '#EF4444',
    title: '身体不适',
    content: '感冒、发烧等身体不适时避免运动，优先恢复健康'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '🤝',
    color: '#EF4444',
    title: '寻求保护',
    content: '在大重量卧推或深蹲时，务必邀请教练或路人帮忙保护（Spot）'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '🧼',
    color: '#EF4444',
    title: '场地归位',
    content: '练完后将哑铃片归位，既是礼仪，也能防止自己或他人被绊倒受伤'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '🪞',
    color: '#EF4444',
    title: '利用镜子',
    content: '通过镜子观察自己的动作轨迹是否对称，及时纠正错误的体态'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '📱',
    color: '#EF4444',
    title: '专注训练',
    content: '组间休息不要沉迷玩手机，容易导致身体冷却，增加再次开始时的受伤风险'
  },
  {
    category: '安全提示',
    tagType: 'danger',
    emoji: '🍬',
    color: '#EF4444',
    title: '防止低血糖',
    content: '如果训练强度大，包里常备一颗糖或运动饮料，防止突发低血糖眩晕'
  },

  // 🥊 拳击格斗类 (新增)
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '🥊',
    color: '#DC2626',
    title: '下颚收紧',
    content: '时刻保持下颚收紧（Chin Down），这是保护头部最基本的防守姿态'
  },
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '🦶',
    color: '#DC2626',
    title: '步伐移动',
    content: '拳击不仅是手的运动，更是脚的艺术。保持移动，不要成为静止的靶子'
  },
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '🔄',
    color: '#DC2626',
    title: '转腰发力',
    content: '力量源于地面，通过转腰将力量传导至拳峰，不要只用手臂抡拳'
  },
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '🛡️',
    color: '#DC2626',
    title: '防守归位',
    content: '出拳后手必须迅速回到脸颊旁防守，"打完不收手"是新手最致命的习惯'
  },
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '💨',
    color: '#DC2626',
    title: '呼吸配合',
    content: '出拳时短促呼气（"施"），既能增加爆发力，又能收紧核心保护内脏'
  },
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '🤕',
    color: '#DC2626',
    title: '缠好绑带',
    content: '认真缠好护手绑带，它能固定手腕和指关节，比拳套更能防止骨折'
  },
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '🧠',
    color: '#DC2626',
    title: '冷静思考',
    content: '实战中保持冷静，观察对手的节奏和漏洞，愤怒只会让你动作变形'
  },
  {
    category: '格斗技巧',
    tagType: 'danger',
    emoji: '🥋',
    color: '#DC2626',
    title: '尊重对手',
    content: '格斗是绅士的运动，赛前赛后碰拳致意，尊重对手就是尊重自己'
  }
]

// 显示的建议（每次随机4条）
const displayedTips = ref([])

// 初始化建议
const initTips = () => {
  const shuffled = [...fitnessTipsDatabase].sort(() => 0.5 - Math.random())
  displayedTips.value = shuffled.slice(0, 4)
}

// 刷新建议
const refreshTips = () => {
  const shuffled = [...fitnessTipsDatabase].sort(() => 0.5 - Math.random())
  displayedTips.value = shuffled.slice(0, 4)
  ElMessage.success('已为您推荐新的健身建议')
}

const goTo = (path) => {
  router.push(path)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadNotifications = async () => {
  loading.value = true
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const memberAccount = userInfo.memberAccount
    
    if (!memberAccount) {
      ElMessage.warning('请先登录')
      loading.value = false
      return
    }
    
    const res = await getMemberNotifications(memberAccount)
    if (res.success) {
      notifications.value = (res.data || []).map(n => ({
        id: n.id,
        type: n.notificationType,
        title: n.title,
        message: n.message,
        date: formatDate(n.createTime),
        read: n.isRead
      }))
    } else {
      ElMessage.error(res.message || '加载通知失败')
    }
  } catch (error) {
    console.error('加载通知失败:', error)
    ElMessage.error('加载通知失败')
  } finally {
    loading.value = false
  }
}

const markAllRead = async () => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const memberAccount = userInfo.memberAccount
    
    if (!memberAccount) {
      ElMessage.warning('请先登录')
      return
    }
    
    const res = await markAllNotificationsAsRead(memberAccount)
    if (res.success) {
      notifications.value.forEach(n => n.read = true)
      ElMessage.success('已全部标记为已读')
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    console.error('标记失败:', error)
    ElMessage.error('操作失败')
  }
}

const viewNotification = async (notification) => {
  if (!notification.read) {
    try {
      const res = await markNotificationAsRead(notification.id)
      if (res.success) {
        notification.read = true
      }
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

onMounted(() => {
  loadNotifications()
  initTips()
})
</script>

<style scoped>
.user-main {
  max-width: 1400px;
  margin: 0 auto;
  padding-bottom: 2rem;
}

/* ========== 欢迎横幅 - 增强版 ========== */
.welcome-banner {
  position: relative;
  margin-bottom: 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 3rem 2rem;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.3);
  animation: gradient-shift 15s ease infinite;
}

@keyframes gradient-shift {
  0%, 100% {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
  50% {
    background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  }
}

.banner-bg-decoration {
  position: absolute;
  top: -50%;
  right: -10%;
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  border-radius: 50%;
  animation: float 20s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  33% { transform: translate(30px, -30px) rotate(120deg); }
  66% { transform: translate(-20px, 20px) rotate(240deg); }
}

.banner-content {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 1;
}

.welcome-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin: 0 0 0.5rem 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.wave-emoji {
  display: inline-block;
  animation: wave 2s ease-in-out infinite;
}

@keyframes wave {
  0%, 100% { transform: rotate(0deg); }
  10%, 30% { transform: rotate(14deg); }
  20% { transform: rotate(-8deg); }
  40% { transform: rotate(0deg); }
}

.welcome-subtitle {
  font-size: 1.125rem;
  opacity: 0.95;
  margin: 0 0 1rem 0;
}

.member-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(255, 255, 255, 0.2);
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.875rem;
  backdrop-filter: blur(10px);
}

.banner-illustration {
  position: relative;
  width: 150px;
  height: 150px;
}

.floating-icon {
  position: absolute;
  font-size: 3rem;
  animation: float-icon 3s ease-in-out infinite;
}

.icon-1 {
  top: 0;
  left: 0;
  animation-delay: 0s;
}

.icon-2 {
  top: 50px;
  right: 20px;
  animation-delay: 1s;
}

.icon-3 {
  bottom: 0;
  left: 50px;
  animation-delay: 2s;
}

@keyframes float-icon {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-20px); }
}

/* ========== 快捷卡片 - 增强版 ========== */
.quick-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.quick-card {
  position: relative;
  padding: 1.5rem;
  border-radius: 16px;
  color: white;
  display: flex;
  align-items: center;
  gap: 1rem;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.quick-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: inherit;
  transition: transform 0.3s ease;
}

.quick-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
}

.quick-card:hover::before {
  transform: scale(1.1);
}

.card-glow {
  position: absolute;
  top: -50%;
  right: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.3) 0%, transparent 70%);
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}

.quick-card:hover .card-glow {
  opacity: 1;
  animation: glow-pulse 2s ease-in-out infinite;
}

@keyframes glow-pulse {
  0%, 100% { transform: scale(1); opacity: 0.3; }
  50% { transform: scale(1.1); opacity: 0.5; }
}

.card-icon {
  flex-shrink: 0;
  z-index: 1;
}

.card-info {
  flex: 1;
  z-index: 1;
}

.card-info h3 {
  margin: 0 0 0.25rem 0;
  font-size: 1.125rem;
  font-weight: 600;
}

.card-info p {
  margin: 0;
  font-size: 0.875rem;
  opacity: 0.9;
}

.class-count {
  font-size: 2.5rem;
  font-weight: 700;
  margin: 0.5rem 0 0 0;
  background: linear-gradient(45deg, #fff 30%, rgba(255,255,255,0.7) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.arrow-icon {
  flex-shrink: 0;
  opacity: 0.7;
  transition: transform 0.3s ease;
  z-index: 1;
}

.quick-card:hover .arrow-icon {
  transform: translateX(8px);
  opacity: 1;
}

/* ========== 通知中心 ========== */
.notifications-section {
  margin-bottom: 2rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid var(--border-color);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--text-primary);
}

.header-actions {
  display: flex;
  gap: 0.5rem;
}

.notifications-list {
  padding: 1rem;
}

.notification-item {
  display: flex;
  gap: 1rem;
  padding: 1rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 0.75rem;
}

.notification-item:hover {
  background: var(--bg-secondary);
  transform: translateX(4px);
}

.notification-item.unread {
  background: rgba(79, 70, 229, 0.05);
  border-left: 3px solid var(--primary-color);
}

.notification-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: var(--primary-color);
  color: white;
}

.notification-icon.type-warning {
  background: var(--warning-color);
}

.notification-content {
  flex: 1;
}

.notification-title {
  margin: 0 0 0.25rem 0;
  font-size: 1rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.notification-message {
  margin: 0 0 0.5rem 0;
  color: var(--text-secondary);
  font-size: 0.875rem;
}

.notification-time {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

/* ========== 健身建议 - 全新设计 ========== */
.fitness-tips {
  padding: 1.5rem;
}

.tips-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.tips-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.tip-card {
  padding: 1.5rem;
  background: var(--bg-secondary);
  border-radius: 12px;
  border-left: 4px solid #10B981;
  transition: all 0.3s ease;
  cursor: default;
}

.tip-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.tip-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.tip-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.tip-emoji {
  font-size: 1.5rem;
}

.tip-title {
  margin: 0 0 0.75rem 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-primary);
}

.tip-content {
  margin: 0;
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.6;
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .welcome-banner {
    padding: 2rem 1.5rem;
  }

  .welcome-title {
    font-size: 1.75rem;
  }

  .banner-illustration {
    display: none;
  }

  .quick-cards {
    grid-template-columns: 1fr;
  }

  .tips-grid {
    grid-template-columns: 1fr;
  }

  .tips-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
}
</style>
