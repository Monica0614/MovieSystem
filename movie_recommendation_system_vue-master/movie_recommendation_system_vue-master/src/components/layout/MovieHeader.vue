<template>
  <div class="navbar-reimagined">
    <div class="nav-left">
      <div class="logo">
        <img src="../../assets/newPic.png" alt="logo"/>
        <span class="title">Movie Recommendation System</span>
      </div>
    </div>

    <div class="nav-center">
      <div class="search-container">
        <el-autocomplete
            v-model="searchKeywords"
            :fetch-suggestions="querySearchAsync"
            placeholder="Search for movies..."
            @select="handleSelect"
            @keydown.enter="handleSearch"
        >
          <template #suffix>
            <search @click="handleSearch" width="20px" style="cursor: pointer"/>
          </template>
        </el-autocomplete>
      </div>
    </div>

    <div class="nav-right">
      <div class="desktop-links">
        <el-link @click="show('home')" :underline="false">Home</el-link>
        <el-link @click="show('classification')" :underline="false">Category</el-link>
      </div>

      <div class="user-section">
        <el-link
            class="login-link"
            v-if="!isLogin"
            @click="handleLogin"
            :underline="false">
          Log in
        </el-link>

        <el-dropdown class="login-dropdown" v-if="isLogin">
          <div class="avatar-wrapper">
            <el-avatar :src="user.avatar" @error="errorHandler">
              <img src="../../assets/default_avatar.png" alt="default avatar"/>
            </el-avatar>
            <span class="login-name">{{ user.nickname }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>
                <el-link :underline="false" @click="show('personal')">Me</el-link>
              </el-dropdown-item>
              <el-dropdown-item>
                <el-link :underline="false" @click="show('personalPlanet')">Movie Nebula</el-link>
              </el-dropdown-item>
              <el-dropdown-item>
                <el-link :underline="false" @click="show('setting')">Settings</el-link>
              </el-dropdown-item>
              <el-dropdown-item divided>
                <el-button type="text" @click="handleLogout" :underline="false">Log out</el-button>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>

      <div @click="handleMainMenu" class="menu-icon">
        <div ref="moreRef">
          <menu-icon :color="`${iconColor}`"></menu-icon>
        </div>
      </div>
    </div>
  </div>

  <transition
      name="animate__animated animate__bounce"
      appear
      enter-active-class="animate__fadeIn"
      leave-active-class="animate__fadeOut">
    <div
        v-if="isShowMenu"
        ref="mainMenuRef"
        class="mobile-menu">
      <el-link @click="show('home')" :underline="false">Home</el-link>
      <el-link @click="show('classification')" :underline="false">Category</el-link>
    </div>
  </transition>
</template>

<script>
import {onBeforeUnmount, reactive, ref, watch} from "vue";
import {useRouter} from 'vue-router'
import {Menu as MenuIcon} from "@element-plus/icons";
import userRequest from "@/api/user";
import {ErrorMessage, SuccessMessage} from "@/utils/my-message";
import emitter from "@/utils/event-bus";
import movieRequest from "@/api/movie";
import {Search} from "@element-plus/icons-vue";

export default {
  name: "MovieHeader",
  components: {Search, MenuIcon},
  setup() {
    const router = useRouter()
    let isLogin = ref(false)
    let isShowMenu = ref(false);
    let mainMenuRef = ref(null);
    let moreRef = ref(null);
    let iconColor = ref('white')
    let user = reactive({
      id: 0,
      nickname: '',
      avatar: '',
      sex: '',
    })

    // 展示名为name的页面
    let show = (name) => {
      router.push({
        name: name
      })
      isShowMenu.value = false;
    }

    // 控制主菜单显示
    let handleMainMenu = () => {
      isShowMenu.value = !isShowMenu.value;
    }
    // 监测主菜单显示变量，根据展示与否改变图标颜色
    watch(isShowMenu, (newValue) => {
      if (newValue === true) {
        iconColor.value = '#efeaea';
      } else {
        iconColor.value = 'white'
      }
    })

    // 跳转到登录界面
    let handleLogin = () => {
      router.push('/login');
    }

    // 登出
    let handleLogout = () => {
      userRequest.logout().then(res => {
        if (res.code === 200) {
          SuccessMessage(res.msg)
          // 用户注销时将缓存中的token和userInfo删除
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          isLogin.value = false
          router.replace({
            name: 'home'
          })
        } else {
          ErrorMessage(res.msg)
        }
      }).catch(err => {
        ErrorMessage(err)
      })
    }

    /**
     * 每次初始化界面是判断token是否过期，如果没有过期，则显示登录基本信息
     */
    userRequest.getUserInfo().then(res => {
      if (res.code === 200) {
        isLogin.value = true
        let userInfo = res.data
        user.nickname = userInfo.nickname
        user.id = userInfo.id
        user.avatar = userInfo.avatar
        user.sex = userInfo.sex
      } else {
        isLogin.value = false
      }
    }).catch(err => {
      console.log(err)
    })

    /**
     * 图片错误句柄
     * @returns {boolean}
     */
    const errorHandler = () => true

    /**
     * 监听nickname和avatar的改变
     */
    emitter.on('handleHeaderNicknameChange', data => {
      user.nickname = data.nickname
    })
    emitter.on('handleHeaderAvatarChange', data => {
      user.avatar = data.avatar
    })

    /**
     * 将搜索记录存储到localStorage中
     * @param keyword 搜索关键词
     */
    function storeHistorySearchRecords(keyword) {
      if (!keyword) return;
      let records = JSON.parse(localStorage.getItem("historySearchRecords")) || [];
      keyword = keyword.trim()
      records = records.filter(record => record !== keyword);
      if (keyword.length !== 0) {
        records.unshift(keyword);
      }
      const len = Math.min(10, records.length);
      localStorage.setItem("historySearchRecords", JSON.stringify(records.slice(0, len)));
    }

    // 搜索
    let searchKeywords = ref('')
    const querySearchAsync = (queryString, cb) => {
      if (!queryString) {
        const historySearchRecords = JSON.parse(localStorage.getItem("historySearchRecords")) || [];
        const result = historySearchRecords.map(name => ({'value': name}));
        cb(result);
        return;
      }
      movieRequest.getMatchMovieName(queryString).then(res => {
        if (res.code === 200) {
          const result = res.data.map(name => ({'value': name}));
          cb(result)
        }
      }).catch(err => {
        console.error(err)
      })
    }
    const handleSearch = () => {
      isShowMenu.value = false
      router.push({
        name: 'classification',
        query: {
          keywords: searchKeywords.value
        }
      })
      emitter.emit('handleSearch', {
        searchKeywords: searchKeywords.value
      })
      storeHistorySearchRecords(searchKeywords.value)
    }
    const handleSelect = (item) => {
      searchKeywords.value = item.value
      handleSearch()
    }

    onBeforeUnmount(() => {
      emitter.off('handleHeaderNicknameChange')
      emitter.off('handleHeaderAvatarChange')
      emitter.off('handleSearch')
    })

    return {
      isLogin,
      isShowMenu,
      mainMenuRef,
      iconColor,
      moreRef,
      user,
      show,
      handleMainMenu,
      handleLogin,
      handleLogout,
      errorHandler,
      searchKeywords,
      querySearchAsync,
      handleSearch,
      handleSelect
    }
  }
}
</script>

<style lang="less" scoped>
// ----------------------------------------
// 全新设计的样式，更现代、更易维护
// ----------------------------------------

.navbar-reimagined {
  z-index: 500;
  height: 64px; /* 增加高度，更大气 */
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #121212;
  border-bottom: 1px solid #282828;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  position: relative; /* 为移动端菜单定位 */
}

// --- 1. 左侧区域 ---
.nav-left {
  flex-shrink: 0; /* 防止被压缩 */
  .logo {
    display: flex;
    align-items: center;
    cursor: pointer;
    img {
      width: 40px;
      height: 40px;
      transition: transform 0.4s ease;
    }
    .title {
      font-family: 'Playfair Display', serif;
      font-size: 24px;
      color: #D1BFA7;
      margin-left: 12px;
      letter-spacing: 1px;
    }
    &:hover img {
      transform: rotate(-15deg);
    }
  }
}

// --- 2. 中心区域 ---
.nav-center {
  flex-grow: 1; /* 占据所有剩余空间 */
  display: flex;
  justify-content: center; /* 内部元素居中 */
  padding: 0 24px; /* 与两边保持间距 */

  .search-container {
    width: 100%;
    max-width: 550px; /* 限制最大宽度，防止过宽 */

    // 重写 Element Plus 搜索框样式
    :deep(.el-autocomplete) {
      width: 100%;
      .el-input__wrapper {
        background-color: #2a2a2a;
        border: 1px solid #444;
        border-radius: 20px; /* 圆角 */
        box-shadow: none;
        transition: all 0.3s ease;
        &:hover {
          border-color: #D1BFA7;
        }
        &:focus-within {
          border-color: #D1BFA7;
          box-shadow: 0 0 10px rgba(209, 191, 167, 0.3);
        }
      }
      .el-input__inner {
        color: #e0e0e0;
        height: 38px;
        &::placeholder {
          color: #777;
        }
      }
    }
  }
}


// --- 3. 右侧区域 ---
.nav-right {
  flex-shrink: 0; /* 防止被压缩 */
  display: flex;
  align-items: center;
  gap: 24px; /* 统一设置元素间距 */

  .desktop-links {
    display: flex;
    gap: 24px;
    a {
      font-family: 'Noto Sans SC', sans-serif;
      font-size: 16px;
      color: #e0e0e0;
      text-decoration: none;
      transition: color 0.3s ease;
      &:hover {
        color: #D1BFA7;
      }
    }
  }

  .user-section {
    .login-link {
      font-size: 16px;
      color: #e0e0e0;
      &:hover {
        color: #D1BFA7;
      }
    }
    .login-dropdown {
      .avatar-wrapper {
        display: flex;
        align-items: center;
        cursor: pointer;
        gap: 8px;
        .login-name {
          color: #e0e0e0;
          font-weight: 500;
        }
      }
    }
  }

  .menu-icon {
    display: none; /* 桌面端默认隐藏 */
    cursor: pointer;
  }
}


// --- 4. 移动端菜单 ---
.mobile-menu {
  position: absolute;
  top: 64px; /* 紧贴导航栏下方 */
  left: 0;
  width: 100%;
  z-index: 499; /* 比 navbar 低一层 */
  background-color: rgba(18, 18, 18, 0.95); /* 半透明背景 */
  backdrop-filter: blur(5px);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #282828;
  gap: 16px;

  a {
    font-size: 18px;
    color: white;
  }
}

// ----------------------------------------
// 响应式布局
// ----------------------------------------

/* 小于 992px 时，切换为移动端布局 */
@media screen and (max-width: 992px) {
  .navbar-reimagined {
    padding: 0 16px;
  }

  // 隐藏桌面端元素
  .nav-left .title,
  .nav-right .desktop-links,
  .nav-right .login-name {
    display: none;
  }

  // 显示移动端元素
  .nav-right .menu-icon {
    display: block;
  }

  // 中心区域调整
  .nav-center {
    padding: 0 16px;
  }
}

/* 小于 576px 时，进一步简化 */
@media screen and (max-width: 576px) {
  .nav-left {
    display: none; /* 直接隐藏 Logo，为搜索框和右侧图标腾出空间 */
  }
  .nav-center {
    padding-left: 0;
  }
}

// 修复 el-dropdown 在新布局下的样式
:deep(.el-dropdown-menu__item .el-button) {
  padding: 0;
  color: #606266;
  &:hover {
    color: #D1BFA7;
  }
}
:deep(.el-dropdown-menu__item .el-link) {
  padding: 0;
  color: #606266;
  &:hover {
    color: #D1BFA7;
  }
}
</style>