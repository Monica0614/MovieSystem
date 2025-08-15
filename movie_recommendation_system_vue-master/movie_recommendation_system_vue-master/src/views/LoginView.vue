<template>
  <el-container>
    <movie-header class="header"/>
    
    <el-main class="main-content" style="padding: 0">
      <!--  <div class="bg" style="background-image: url('https://api.xygeng.cn/Bing/')"></div>-->
      <div class="bg"></div>
      <div class="login-container">
        <!-- 左侧图片区域 -->
        <div class="login-image-section">
          <img src="/image1.png" alt="登录图片" class="login-image" />
        
        </div>
        
        <!-- 右侧登录表单区域 -->
        <div class="login-form-section">
          <div
              name="animate__bounce"
              class="login-form my-border"
              @keyup.enter="postLogin" 
              style="background-color: rgba(255, 255, 255, 0); box-shadow: none;"
          >
            <div class="login-form-header">


              <div class="login-form-text">Sign in</div>
            </div>

            <el-form ref="loginFormRef" :model="loginForm" :rules="rules">
              <el-form-item label="账 号" prop="username">
                <el-input
                    class="login-form-input"
                    placeholder="账 号"
                    v-model="loginForm.username"
                    autofocus
                    autocomplete="off"
                >
                  <template #prefix>
                    <el-icon class="el-input__icon">
                      <icon-user/>
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item label="密 码" prop="password">
                <el-input
                    class="login-form-input"
                    placeholder="密 码"
                    v-model="loginForm.password"
                    show-password
                >
                  <template #prefix>
                    <el-icon class="el-input__icon">
                      <icon-lock/>
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <div class="scan-and-forget-div">
                <!--        <el-link href="/scanLogin" class="my-font" :underline="false">-->
                <!--          扫码登录-->
                <!--        </el-link>-->
                <el-link href="/forget" class="my-font" :underline="false">
                  忘记密码?
                </el-link>
              </div>

              <el-form-item>
                <el-button @click="postLogin" class="login-form-button" type="primary">登 录</el-button>
              </el-form-item>
            </el-form>

            <div class="login-form-footer">
              <el-link href="/register" class="my-font" style="font-size: 16px" :underline="false">
                还没有账号？去注册
                <i style="font-weight: bolder; font-size: 15px" class="el-icon-right"></i>
              </el-link>
            </div>
          </div>
        </div>
      </div>
    </el-main>

    <el-footer class="footer" style="padding: 0">
      <movie-footer/>
    </el-footer>
  </el-container>
</template>

<script>
import {Lock as IconLock, User as IconUser} from "@element-plus/icons";
import {reactive, ref, unref} from "vue";
import {useRouter} from "vue-router";
import {ErrorMessage, SuccessMessage} from "@/utils/my-message";
import userRequest from "@/api/user";
import {debounce} from "@/utils/debounce-throttle";
import MovieHeader from "@/components/layout/MovieHeader";
import MovieFooter from "@/components/layout/MovieFooter";

export default {
  name: 'LoginView',
  components: {
    IconUser,
    IconLock,
    MovieHeader,
    MovieFooter,
  },
  setup() {
    const router = useRouter()
    let remember = ref(false)
    const loginFormRef = ref('')

    const loginForm = reactive({
      username: '',
      password: '',
    })

    const rules = reactive({
      username: [
        {required: true, message: '请输入账号', trigger: 'blur'},
        {min: 4, max: 20, message: '长度在4到20个字符', trigger: 'blur'}
      ],
      password: [
        {required: true, message: '请输入密码', trigger: 'blur'},
        {min: 4, max: 20, message: '长度在4到20个字符', trigger: 'blur'}
      ],
    })

    const postLogin = debounce(async () => {
      const form = unref(loginFormRef)
      if (!form) {
        return
      }
      try {
        await form.validate()
        userRequest.login(loginForm).then(res => {
          if (res.code === 200) {
            localStorage.setItem("token", res.data.token)
            localStorage.setItem("userInfo", JSON.stringify(res.data.userInfo))
            SuccessMessage(res.msg)
            // 登录成功之后，进行页面跳转
            router.replace("/")
          } else {
            ErrorMessage(res.msg)
          }
        }).catch(err => {
          ErrorMessage(err)
        })
      } catch (err) {
        console.log(err)
      }
    })

    return {
      remember,
      loginFormRef,
      loginForm,
      rules,
      postLogin,
    }
  }
}
</script>

<style lang="less" scoped>
.bg {
  height: 100%;
  width: 100%;
  position: absolute;
  background-size: cover;
}

/* 让header吸顶 */
.header {
  position: sticky;
  /* 兼容 -webkit 内核的浏览器 */
  position: -webkit-sticky;
  /* 必须设一个值，否则不生效 */
  top: 0;
}

/* 让main内容区域占据剩余空间 */
.main-content {
  min-height: calc(100vh - 80px);
  position: relative;
}

.footer {
  height: 54px;
}

.login-container {
  display: flex;
  height: calc(100vh - 80px);
  width: 100%;
}

.login-image-section {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.login-image {
  width: auto;
  height: 100%;
  object-fit: contain;
  max-width: 100%;
}

.image-overlay-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: white;
  font-size: 3rem;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
  letter-spacing: 3px;
  z-index: 10;
}

.login-form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
}

.login-form {
  width: 28rem;
  max-width: 90vw;
  padding: 2rem;
  letter-spacing: 2px;
  position: relative;
  box-sizing: border-box;
}

.login-form-header {
  height: 20px;

  padding-bottom: 100px;
}

.login-form-text {
  color:rgba(0, 0, 0, 0.721);
  font-weight: bold;
  font-size: 3.6rem;
  padding-top: 15px;
}

.login-form-input {
  margin-bottom: 10px;

}

.login-form-button {
  border-radius: 3px;
  width: 100%;
  font-weight: 600;
  font-size: 15px;
  letter-spacing: 2px;
  height: 3.5rem;
  background: #000000ae;
  margin-top: 35px;
  border: none;
  color: #ffffff;
}

.login-form-button:hover {
  background: #333333;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
  transition: 0.3s;
  transform: translateY(-2px);
}

.scan-and-forget-div {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
}

.my-font {
  font-weight: bolder;
  font-size: 14px;
  color: #91949c;
}

.my-font:hover {
  color: #5a84fd;
}

.login-form-footer {
  font-weight: bolder;
  color: #91949c;
  padding-top: 1.5rem;
  text-align: center;
}

/deep/ .el-input__inner {
  height: 3rem;
  background-color: #f5f5f5;
}

.el-checkbox {
  color: #91949c;
  font-weight: bolder;
  font-size: 15px;
}

/deep/ .el-form-item__label {
  color: #91949c;
  font-weight: bold;
}

/deep/ .el-form-item {
  align-items: baseline;
}

.bg-change {
  background-color: #e74c3c;
  animation: bg-color 20s infinite;
  -webkit-animation: bg-color 20s infinite;
}

@-webkit-keyframes bg-color {
  0% {
    background-color: #f18f87;
  }
  20% {
    background-color: #ead18c;
  }
  40% {
    background-color: #8be1d1;
  }
  60% {
    background-color: #8cbee1;
  }
  80% {
    background-color: #cba2e1;
  }
  100% {
    background-color: #f18f87;
  }
}

@keyframes bg-color {
  0% {
    background-color: #f18f87;
  }
  20% {
    background-color: #ead18c;
  }
  40% {
    background-color: #8be1d1;
  }
  60% {
    background-color: #8cbee1;
  }
  80% {
    background-color: #cba2e1;
  }
  100% {
    background-color: #f18f87;
  }
}

@media screen and (max-width: 768px) {
  .login-container {
    flex-direction: column;
    height: auto;
    min-height: calc(100vh - 80px);
  }
  
  .login-image-section,
  .login-form-section {
    flex: none;
    width: 100%;
  }
  
  .login-image-section {
    height: 40vh;
    min-height: 200px;
  }
  
  .login-form-section {
    padding: 1rem;
  }
  
  .login-form {
    width: 100%;
    max-width: 400px;
    padding: 1.5rem;
  }
}

@media screen and (max-width: 450px) {
  .footer {
    height: 73px;
  }
  
  .main-content {
    min-height: calc(100vh - 99px);
  }
  
  .login-container {
    min-height: calc(100vh - 99px);
  }
  
  .login-form {
    padding: 1rem;
  }
  
  .login-form-header {
    padding-left: 20px;
    padding-bottom: 50px;
  }
}
</style>
