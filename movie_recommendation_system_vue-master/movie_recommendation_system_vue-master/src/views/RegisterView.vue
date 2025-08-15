<template>
  <el-container>
    <movie-header class="header"/>
    
    <el-main class="main-content" style="padding: 0">
      <div class="bg"></div>
      <div class="login-container">
        <!-- 左侧图片区域 -->
        <div class="login-image-section">
          <img src="/image1.png" alt="注册图片" class="login-image" />
        </div>
        
        <!-- 右侧注册表单区域 -->
        <div class="login-form-section">
          <div
              name="animate__bounce"
              class="login-form my-border"
              @keyup.enter="postRegister" 
              style="background-color: rgba(255, 255, 255, 0); box-shadow: none;"
          >
            <div class="login-form-header">
              <div class="login-form-text">Sign up</div>
            </div>

            <el-form ref="registerFormRef" :model="registerForm" :rules="rules">
              <el-form-item label="账 号" prop="username">
                <el-input
                    class="login-form-input"
                    placeholder="账 号"
                    v-model="registerForm.username"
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
                    v-model="registerForm.password"
                    show-password
                >
                  <template #prefix>
                    <el-icon class="el-input__icon">
                      <icon-lock/>
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item label="确 认" prop="checkPass">
                <el-input
                    class="login-form-input"
                    placeholder="密 码 确 认"
                    v-model="registerForm.checkPass"
                    show-password
                >
                  <template #prefix>
                    <el-icon class="el-input__icon">
                      <icon-lock/>
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item prop="agree">
                <el-checkbox v-model="agree">我已同意"电影推荐系统"用户注册协议!</el-checkbox>
              </el-form-item>

              <el-form-item>
                <el-button @click="postRegister" class="login-form-button" type="primary">注 册</el-button>
              </el-form-item>
            </el-form>

            <div class="login-form-footer">
              <el-link href="/login" class="my-font" style="font-size: 16px" :underline="false">
                我有账号 去登录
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
  name: 'RegisterView',
  components: {
    IconUser,
    IconLock,
    MovieHeader,
    MovieFooter,
  },
  setup() {
    let router = useRouter()
    let agree = ref(false)
    const registerFormRef = ref('')

    const registerForm = reactive({
      username: '',
      password: '',
      checkPass: '',
    })

    const validateUser = (rule, value, callback) => {
      const reg = /^[a-zA-Z0-9]+$/
      if (value === '') {
        callback(new Error('请输入账号'))
      } else if (value.length < 4 || value.length > 20) {
        callback(new Error('长度在4到20个字符'))
      } else if (!reg.test(value)) {
        callback(new Error('只允许填写数字、字母'))
      } else {
        callback()
      }
    }
    const validateUserChange = (rule, value, callback) => {
      const reg = /^[a-zA-Z0-9]+$/
      if (!reg.test(value)) {
        callback(new Error('只允许填写数字、字母'))
      } else {
        callback()
      }
    }
    const validatePassBlur = (rule, value, callback) => {
      const reg = /^[a-zA-Z0-9_!.@]+$/
      if (value === '') {
        callback(new Error('请输入密码'))
      } else if (value.length < 4 || value.length > 20) {
        callback(new Error('长度在4到20个字符'))
      } else if (!reg.test(value)) {
        callback(new Error('只允许填写数字、字母、符号(_、!、.、@)'))
      } else {
        callback()
      }
    }
    const validatePassChange = (rule, value, callback) => {
      const reg = /^[a-zA-Z0-9_!.@]+$/
      if (!reg.test(value)) {
        callback(new Error('只允许填写数字、字母、符号(_、!、.、@)'))
      } else {
        callback()
      }
    }
    const validatePassAgainBlur = (rule, value, callback) => {
      const reg = /^[a-zA-Z0-9_!.@]+$/
      if (value === '') {
        callback(new Error('请再次输入密码'))
      } else if (value.length < 4 || value.length > 20) {
        callback(new Error('长度在4到20个字符'))
      } else if (!reg.test(value)) {
        callback(new Error('只允许填写数字、字母、符号(_、!、.、@)'))
      } else if (value !== registerForm.password) {
        callback(new Error("两次密码输入不一致"))
      } else {
        callback()
      }
    }
    const validateAgreeBlur = (rule, value, callback) => {
      if (!agree.value) {
        callback(new Error('您需要同意《注册协议》才能注册'))
      } else {
        callback()
      }
    }
    const rules = reactive({
      username: [
        {required: true, validator: validateUser, trigger: 'blur'},
        {validator: validateUserChange, trigger: 'change'}
      ],
      password: [
        {required: true, validator: validatePassBlur, trigger: 'blur'},
        {validator: validatePassChange, trigger: 'change'}
      ],
      checkPass: [
        {required: true, validator: validatePassAgainBlur, trigger: 'blur'},
        {validator: validatePassChange, trigger: 'change'}
      ],
      agree: [
        {required: true, validator: validateAgreeBlur, trigger: 'blur'}
      ]
    })

    const postRegister = debounce(async () => {
      const form = unref(registerFormRef)
      if (!form) {
        console.warn('注册表单未获取到 registerFormRef')
        return
      }

      try {
        console.log('开始校验注册表单...')
        await form.validate()
        console.log('表单校验通过，准备发起注册请求:', registerForm)

        userRequest.register(registerForm)
            .then(res => {
              console.log('注册请求返回结果:', res)
              if (res.code === 200) {
                SuccessMessage(res.msg)
                console.log('注册成功，准备跳转到 /login 页面')
                router.replace("/login")
              } else {
                console.warn('注册失败，后端返回的错误信息:', res.msg)
                ErrorMessage(res.msg)
              }
            })
            .catch(err => {
              console.error('注册请求发生异常:', err)
              ErrorMessage(err)
            })

      } catch (err) {
        console.error('表单校验未通过或其他异常:', err)
      }
    })

    return {
      agree,
      registerFormRef,
      registerForm,
      rules,
      postRegister,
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
  color: rgba(0, 0, 0, 0.721);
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
  background: #000000;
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
