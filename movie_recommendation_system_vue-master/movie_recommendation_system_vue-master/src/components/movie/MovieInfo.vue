<template>
  <div class="blur-bg" :style="`background-image: url(${movie.pic})`"></div>
  <div class="movie-info-top">
    <div class="background">
      <el-row>
        <el-col :span="8">
          <div class="movie-info-top-left">
            <img class="image" :src="movie.pic"/>
          </div>
        </el-col>

        <el-col :span="16">
          <div class="movie-info-top-right">
            <!-- 电影名 -->
            <div class="movie-name">
              {{ movie.name }}
            </div>

            <!-- 基本信息 + 评分 -->
            <el-row>
              <el-col :span="8">
                <div class="each">
                  <span>导演：</span>
                  <span>{{ movie.directors }}</span>
                </div>
                <div class="each">
                  <span>类型：</span>
                  <span>{{ movie.types }}</span>
                </div>
                <div class="each">
                  <span>制片国家/地区：</span>
                  <span>{{ movie.regions }}</span>
                </div>
                <div class="each">
                  <span>语言：</span>
                  <span>{{ movie.languages }}</span>
                </div>
              </el-col>

              <el-col :span="16">
                <div class="modern-rating">
                  <!-- 简约星级区域 -->
                  <div class="star-section">
                    <div class="score-display">
                      <span class="score-value">{{ movie.score }}</span>
                      <div class="score-details">
                        <el-rate
                            v-model="score"
                            disabled
                            size="small"
                            text-color="#ffdb34"
                            :score-template="`${movie.score}`"
                            class="clean-rate"
                            :show-text="false"
                        />
                        <span class="score-text">{{ movie.score }} 分</span>
                      </div>
                    </div>
                  </div>
                  
                  <!-- 评分分布 -->
                  <div class="rating-breakdown">
                    <el-row class="rating-row" v-for="(p,index) in percentages" :key="index">
                      <el-col :span="4" class="rating-label">
                        {{ p.text }}
                      </el-col>
                      <el-col :span="20">
                        <div class="progress-container">
                          <el-progress 
                            :percentage="p.percentage" 
                            :color="p.color"
                            :stroke-width="3"
                            :show-text="false"
                            class="modern-progress"
                          />
                          <span class="percentage-label">{{ p.percentage }}%</span>
                        </div>
                      </el-col>
                    </el-row>
                  </div>
                </div>
              </el-col>
            </el-row>
            <!-- 主演 + 电影简介 展现形式1 -->
            <div class="show-first">
              <el-row class="actors-and-introduction">
                <el-col :span="8">
                  <span>主演：</span>
                  <span class="actors">{{ movie.actors }}</span>
                </el-col>
                <el-col :span="16">
                  <div class="modern-introduction">
                    <div class="intro-header" @click="toggleIntroduction">
                      <span class="intro-title">INTRODUCTION</span>
                      <i class="intro-icon" :class="{ 'expanded': showIntroduction }">▼</i>
                    </div>
                    <div class="intro-content" :class="{ 'show': showIntroduction }">
                      <p class="intro-text">{{ movie.introduction }}</p>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </div>
            <!-- 主演 + 电影简介 展现形式2 -->
            <div class="show-second">
              <el-row class="actors-and-introduction">
                <el-col :span="8">
                  <el-button class="actors-second" type="text" @click="actorsDialogVisible = true">主演...</el-button>
                  <el-dialog
                      v-model="actorsDialogVisible"
                      title="主演"
                      width="25rem"
                      :lock-scroll="false">
                    <span>{{ movie.actors }}</span>
                    <template #footer>
                    <span class="dialog-footer">
                      <el-button type="primary" @click="actorsDialogVisible = false">确认</el-button>
                    </span>
                    </template>
                  </el-dialog>
                </el-col>

                <el-col :span="16">
                  <el-button class="introduction-second" type="text" @click="introductionDialogVisible = true">电影简介...
                  </el-button>
                  <el-dialog
                      v-model="introductionDialogVisible"
                      title="电影简介"
                      width="25rem"
                      :lock-scroll="false">
                    <span>{{ movie.introduction }}</span>
                    <template #footer>
                    <span class="dialog-footer">
                      <el-button type="primary" @click="introductionDialogVisible = false">确认</el-button>
                    </span>
                    </template>
                  </el-dialog>
                </el-col>
              </el-row>
            </div>

          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import {ref} from "vue";
import {useRouter} from "vue-router";
import movieRequest from "@/api/movie";
import {ErrorMessage} from "@/utils/my-message";

export default {
  name: 'MovieInfo',
  setup() {
    const router = useRouter();
    let actorsDialogVisible = ref(false);
    let introductionDialogVisible = ref(false);
    let movie = ref({
      actors: '',
      alias: '',
      did: '',
      directors: '',
      five: '',
      four: '',
      id: '',
      imdb: '',
      introduction: '',
      languages: '',
      name: '',
      num: '',
      one: '',
      pic: '',
      regions: '',
      releaseDate: '',
      runtime: '',
      score: '',
      three: '',
      two: '',
      types: '',
      writers: '',
      year: '',
    });
    let score = ref(0);
    let percentages = ref([]);

    // 初始化界面前，请求电影信息
    movieRequest.getMovieInfo(
        router.currentRoute.value.params.id
    ).then(res => {
      if (res.code === 200) {
        movie.value = res.data;
        score.value = movie.value.score / 2.0;
        percentages.value = [
          {color: '#f56c6c', percentage: movie.value.five, text: '5星'},
          {color: '#e6a23c', percentage: movie.value.four, text: '4星'},
          {color: '#5cb87a', percentage: movie.value.three, text: '3星'},
          {color: '#1989fa', percentage: movie.value.two, text: '2星'},
          {color: '#6f7ad3', percentage: movie.value.one, text: '1星'},
        ]
      } else {
        ErrorMessage(res.msg)
      }
    }).catch(err => {
      ErrorMessage(err)
    })

    let showIntroduction = ref(false);

    const toggleIntroduction = () => {
    showIntroduction.value = !showIntroduction.value;
    };
    
    return {
      actorsDialogVisible,
      introductionDialogVisible,
      movie,
      score,
      percentages,
      showIntroduction,
      toggleIntroduction,
    }
  },
}
</script>

<style scoped>
.blur-bg {
  position: fixed;    /* 固定定位，相对于视口 */
  top: 0;
  left: 0;
  width: 100vw;      /* 视口宽度 */
  height: 100vh;     /* 视口高度 */
  filter: blur(1rem) brightness(45%);
  background-size: cover;
  background-repeat: no-repeat;
  background-position: center;
  background-attachment: fixed;  /* 背景固定 */
  z-index: -1;       /* 确保在所有内容后面 */
}

.movie-info-top {
  min-height: 100vh;  /* 至少占满整个视口高度 */
  width: 100%;
  position: relative;
  background: transparent;  /* 移除原有背景 */
}

.movie-info-top .background {
  min-height: 100vh;
  padding: 2rem;
  position: relative;
  z-index: 5;  /* 确保内容在背景之上 */
 
}

/* 确保所有文字内容都有足够的对比度 */
.actors-and-introduction {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  padding: 1.5rem;
  margin-top: 1rem;
}

.movie-info-top-left, .movie-info-top-right {
  width: 100%;
  height: 100%;
}

/************** top left **************/
.movie-info-top-left .image {
  margin-top: 5%;
  margin-left: 20%;
  text-align: center;
  width: 60%;
}

/************** top right **************/
.movie-info-top-right .movie-name {
  padding-top: 2rem;
  color: white;
  width: 80%;
  font-size: 2rem;
  font-weight: bold;
}

.movie-info-top-right .each {
  color: white;
  margin-top: 1rem;
  max-width: 100%;
}

.movie-info-top-right .rate {
  font-size: 0.7rem;
  margin-left: 2rem;
  margin-top: 5px;
  width: 30%;
}

.movie-info-top-right .actors-and-introduction {
  color: white;
  margin-top: 1rem;
}

.movie-info-top-right .introduction {
  margin-left: 2rem;
  width: 50%;
}

/deep/ .el-rate__text {
  color: #ff9900;
}

/************** 主演 和 简介 样式2 **************/
.actors-second, .introduction-second {
  font-size: 1.3rem;
}

.introduction-second {
  margin-left: 2rem;
}

/* 现代简约评分容器 */
.modern-rating {
  margin-left: 2rem;
  margin-top: 0.5rem;
  width: 90%;
}

/* 星级区域 */
.star-section {
  margin-bottom: 1.8rem;
  padding: 1rem 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.score-display {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.score-value {
  font-size: 3rem;
  font-weight: 300;
  color: #ffa726;
  line-height: 1;
  font-family: 'Arial', 'Helvetica', sans-serif;
}

.score-details {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

/* 简约星级样式 */
.clean-rate {
  margin: 0;
}

/deep/ .clean-rate .el-rate__item {
  margin-right: 4px;
}

/deep/ .clean-rate .el-rate__icon {
  color: rgb(255 238 38 / 82%) !important;
  font-size: 16px;
  transition: all 0.2s ease;
}

/deep/ .clean-rate .el-rate__icon.hover {
  color: #ffa726 !important;
}

.score-text {
  color: rgba(255, 255, 255, 0.924);
  font-size: 0.9rem;
  font-weight: 400;
  margin-top: 2px;
}

/* 评分分布区域 */
.rating-breakdown {
  width: 100%;
}

.rating-row {
  margin-bottom: 0.8rem;
  align-items: center;
}

.rating-label {
  color: rgba(255, 255, 255, 0.847);
  font-size: 0.85rem;
  text-align: right;
  padding-right: 0.8rem;
  font-weight: 400;
  /* 降低饱和度 */
  filter: saturate(0.3);
}

.progress-container {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.modern-progress {
  flex: 1;
}

/* 现代进度条样式 - 低饱和度 */
/deep/ .modern-progress .el-progress-bar__outer {
  background-color: rgba(255, 255, 255, 0.08) !important;
  border-radius: 6px;
  height: 3px !important;
  overflow: hidden;
}

/deep/ .modern-progress .el-progress-bar__inner {
  border-radius: 6px;
  transition: width 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  /* 大幅降低饱和度，营造柔和效果 */
  filter: saturate(0.7) brightness(0.9) !important;
  position: relative;
}

/* 为进度条添加微妙的渐变效果 */
/deep/ .modern-progress .el-progress-bar__inner::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.1) 50%, transparent 100%);
  border-radius: 6px;
}

.percentage-label {
  color: rgba(255, 255, 255, 0.5);
  font-size: 0.8rem;
  min-width: 32px;
  text-align: right;
  font-weight: 300;
  font-variant-numeric: tabular-nums;
}

/* 悬停效果 */
.star-section:hover .score-value {
  color: #ffb74d;
  transition: color 0.3s ease;
}

.rating-row:hover .modern-progress /deep/ .el-progress-bar__inner {
  filter: saturate(0.6) brightness(1) !important;
  transition: filter 0.3s ease;
}

.rating-row:hover .percentage-label {
  color: rgba(255, 255, 255, 0.8);
  transition: color 0.3s ease;
}

/* 响应式设计 */
@media screen and (max-width: 1200px) {
  .modern-rating {
    width: 95%;
    margin-left: 1rem;
  }
  
  .score-display {
    gap: 1rem;
  }
  
  .score-value {
    font-size: 2.5rem;
  }
}

@media screen and (max-width: 768px) {
  .modern-rating {
    width: 100%;
    margin-left: 0.5rem;
  }
  
  .score-display {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.8rem;
  }
  
  .score-value {
    font-size: 2.2rem;
  }
  
  .star-section {
    padding: 0.8rem 0;
  }
}

@media screen and (max-width: 450px) {
  .rating-label {
    font-size: 0.8rem;
  }
  
  .percentage-label {
    font-size: 0.75rem;
    min-width: 28px;
  }
}

@media screen and (min-width: 1200px) and (max-width: 4000px) {
  .show-first {
    display: block;
  }

  .show-second {
    display: none;
  }
}

@media screen and (max-width: 450px) {
  .blur-bg {
    height: 26rem;
  }
}

@media screen and (min-width: 450px) and (max-width: 501px) {
  .blur-bg {
    height: 25rem;
  }
}

@media screen and (min-width: 501px) and (max-width: 700px) {
  .blur-bg {
    height: 23rem;
  }
}

@media screen and (min-width: 700px) and (max-width: 800px) {
  .blur-bg {
    height: 24rem;
  }
}

@media screen and (min-width: 800px) and (max-width: 1200px) {
  .blur-bg {
    height: 22rem;
  }
}

/* 现代简约电影简介样式 */
.modern-introduction {
  margin-left: 2rem;
  width: 90%;
}

.intro-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.8rem 0;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.intro-header:hover {
  border-bottom-color: rgba(255, 255, 255, 0.3);
}

.intro-title {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1rem;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.intro-icon {
  color: rgba(255, 255, 255, 0.6);
  font-size: 0.8rem;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  transform-origin: center;
}

.intro-icon.expanded {
  transform: rotate(180deg);
}

.intro-content {
  max-height: 0;
  overflow: hidden;
  transition: max-height 0.4s cubic-bezier(0.4, 0, 0.2, 1),
              padding 0.3s ease;
}

.intro-content.show {
  max-height: var(--content-height, 500px);  /* 使用CSS变量 */
  padding: 1rem 0;
}

.intro-text {
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.9rem;
  line-height: 1.6;
  margin: 0;
  font-weight: 300;
  text-align: justify;
  letter-spacing: 0.3px;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .modern-introduction {
    margin-left: 1rem;
    width: 95%;
  }
  
  .intro-title {
    font-size: 0.9rem;
  }
  
  .intro-text {
    font-size: 0.85rem;
  }
}
</style>

// 在methods中添加
toggleIntroduction() {
  this.showIntroduction = !this.showIntroduction;
  
  // 动态计算内容高度
  this.$nextTick(() => {
    if (this.showIntroduction) {
      const content = this.$el.querySelector('.intro-text');
      if (content) {
        const height = content.scrollHeight + 32; // 32px for padding
        this.$el.querySelector('.intro-content').style.setProperty('--content-height', height + 'px');
      }
    }
  });
}
