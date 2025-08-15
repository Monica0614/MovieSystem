<template>
  <div class="movie-list-container">
    <div class="panel-header">
      <div class="panel-title-wrapper">
        <div class="icon-wrapper">
          <svg-icon v-if="opt === 1" icon-class="recommendation_5" class="title-icon"></svg-icon>
          <svg-icon v-if="opt === 2" icon-class="watched" class="title-icon"></svg-icon>
          <svg-icon v-if="opt === 3" icon-class="score_1" class="title-icon" style="color: rgb(247,186,42)"></svg-icon>
        </div>
        <h2 class="panel-title">{{ tag }}</h2>
      </div>
      <div class="title-decoration"></div>
    </div>

    <swiper
        :modules="modules"
        :navigation="true"
        :slides-per-view="4"
        :space-between="32"
        :breakpoints="swiperOptions.breakpoints"
        class="movie-swiper"
    >
      <swiper-slide v-for="(movie, index) in formattedMovies" :key="movie.id">
        <div class="movie-card-wrapper">
          <movie-card :movie="movie" class="movie-card-item">
            <template v-if="opt === 1" v-slot:header>
              <div class="rank-badge rank-recommendation">
                <svg-icon v-if="index === 0" icon-class="recommendation_1" class="rank-icon gold"></svg-icon>
                <svg-icon v-if="index === 1" icon-class="recommendation_1" class="rank-icon silver"></svg-icon>
                <svg-icon v-if="index === 2" icon-class="recommendation_1" class="rank-icon bronze"></svg-icon>
                <svg-icon v-if="index > 2" icon-class="recommendation" class="rank-icon-small"></svg-icon>
                <span class="rank-number">{{ index + 1 }}</span>
              </div>
            </template>
            <template v-if="opt === 2" v-slot:header>
              <div class="rank-badge rank-hot">
                <svg-icon v-if="index === 0" icon-class="hot" class="rank-icon hot-1"></svg-icon>
                <svg-icon v-if="index === 1" icon-class="hot" class="rank-icon hot-2"></svg-icon>
                <svg-icon v-if="index === 2" icon-class="hot" class="rank-icon hot-3"></svg-icon>
                <svg-icon v-if="index > 2" icon-class="hot" class="rank-icon hot-default"></svg-icon>
                <span class="rank-number">{{ index + 1 }}</span>
              </div>
            </template>
            <template v-if="opt === 3" v-slot:header>
              <div class="rank-badge rank-score">
                <svg-icon v-if="index === 0" icon-class="first" class="rank-icon"></svg-icon>
                <svg-icon v-if="index === 1" icon-class="second" class="rank-icon"></svg-icon>
                <svg-icon v-if="index === 2" icon-class="third" class="rank-icon"></svg-icon>
                <svg-icon v-if="index > 2" icon-class="recommendation_3" class="rank-icon"></svg-icon>
                <span class="rank-number">{{ index + 1 }}</span>
              </div>
            </template>

            <template v-if="opt === 1" v-slot:footer>
              <div class="card-footer-info recommendation">
                <div class="info-icon">
                  <svg-icon icon-class="recommendation_5"></svg-icon>
                </div>
                <div class="info-content">
                  <span class="info-label">推荐指数</span>
                  <span class="info-value">{{ movie.idx }}%</span>
                </div>
              </div>
            </template>
            <template v-if="opt === 2" v-slot:footer>
              <div class="card-footer-info watched">
                <div class="info-icon">
                  <svg-icon icon-class="watched"></svg-icon>
                </div>
                <div class="info-content">
                  <span class="info-value">{{ movie.num }}</span>
                  <span class="info-label">人评价</span>
                </div>
              </div>
            </template>
          </movie-card>
        </div>
      </swiper-slide>
    </swiper>
  </div>
</template>

<script>
import { computed } from "vue";
import MovieCard from "@/components/basic/MovieCard";
import SvgIcon from "@/components/basic/SvgIcon";

// 1. 从 swiper 中引入必要的模块
import { Swiper, SwiperSlide } from 'swiper/vue';
import { Navigation } from 'swiper/modules';

// 2. 引入 Swiper 的核心和导航按钮样式
import 'swiper/css';
import 'swiper/css/navigation';

export default {
  name: "MovieList",
  // 3. 注册 Swiper 组件
  components: { SvgIcon, MovieCard, Swiper, SwiperSlide },
  props: {
    tag: { type: String, required: true, default: '我的推荐' },
    movies: { type: Array, default: () => [] },
    opt: { type: Number, required: true, default: 0 },
  },
  setup(props) {
    // 业务逻辑保持不变
    const formattedMovies = computed(() => {
      if (!props.movies) return [];
      return props.movies.map(movie => {
        const newMovie = { ...movie };
        if (newMovie.idx != null) {
          newMovie.idx = (newMovie.idx * 100).toFixed(2);
        }
        return newMovie;
      });
    });

    // Swiper的响应式配置
    const swiperOptions = {
      breakpoints: {
        // 当屏幕宽度 >= 320px
        320: { slidesPerView: 1.5, spaceBetween: 16 },
        // 当屏幕宽度 >= 480px
        480: { slidesPerView: 2.2, spaceBetween: 20 },
        // 当屏幕宽度 >= 640px
        640: { slidesPerView: 2.8, spaceBetween: 24 },
        // 当屏幕宽度 >= 1024px
        1024: { slidesPerView: 3.5, spaceBetween: 28 },
        // 当屏幕宽度 >= 1280px
        1280: { slidesPerView: 4, spaceBetween: 32 },
      }
    }

    return {
      formattedMovies,
      swiperOptions,
      // 4. 将 Navigation 模块提供给模板使用
      modules: [Navigation],
    };
  }
}
</script>

<style lang="less" scoped>
.movie-list-container {
  padding: 2rem 1rem;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.02) 0%, rgba(255, 255, 255, 0.01) 100%);
  border-radius: 16px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.panel-header {
  position: relative;
  margin-bottom: 2.5rem;
  padding: 0 1rem;
}

.panel-title-wrapper {
  display: flex;
  align-items: center;
  gap: 1rem;
  position: relative;
  z-index: 2;
}

.icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  background:rgb(255, 253, 253);
  border-radius: 12px;

  border: 2px solid rgba(255, 255, 255, 0.1);


  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &:hover {
    transform: translateY(-2px) scale(1.05);
    box-shadow: 0 12px 40px rgba(102, 126, 234, 0.4);
  }
  
  .title-icon {
    width: 24px;
    height: 24px;
    color: white;
  }
}

.panel-title {
  font-size: 28px;
  font-weight: 700;
  background-color:rgb(231, 231, 231);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0;
  letter-spacing: -0.5px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.title-decoration {
  position: absolute;
  bottom: -8px;
  left: 1rem;
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.movie-swiper {
  padding: 30px 2rem;
  position: relative;
  
  // 优化导航按钮位置，避免与卡片重叠
  :deep(.swiper-button-next),
  :deep(.swiper-button-prev) {
    width: 52px;
    height: 52px;
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.15) 0%, rgba(255, 255, 255, 0.05) 100%);
    border: 1px solid rgba(255, 255, 255, 0.2);
    border-radius: 16px;
    backdrop-filter: blur(20px);
    color: #667eea;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
    
    &::after {
      font-size: 18px;
      font-weight: 600;
    }
    
    &:hover {
      background: linear-gradient(135deg, rgba(102, 126, 234, 0.2) 0%, rgba(118, 75, 162, 0.2) 100%);
      transform: translateY(-2px) scale(1.05);
      box-shadow: 0 12px 40px rgba(102, 126, 234, 0.2);
      border-color: rgba(102, 126, 234, 0.3);
    }
    
    &:active {
      transform: translateY(0) scale(0.98);
    }
  }
  
  :deep(.swiper-button-prev) {
    left: -20px;
  }
  
  :deep(.swiper-button-next) {
    right: -20px;
  }
}

.movie-card-wrapper {
  position: relative;
  padding: 8px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &:hover {
    transform: translateY(-12px) scale(1.02);
    z-index: 10;
    
    .movie-card-item {
      box-shadow: 0 25px 80px rgba(0, 0, 0, 0.4);
    }
  }
}

.movie-card-item {
  border-radius: 16px;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(255, 255, 255, 0.05) 100%);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  margin: 0;
}

// 现代化排名徽章
.rank-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
  height: 32px;
  border-radius: 12px;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  font-weight: 600;
  font-size: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &:hover {
    transform: scale(1.1);
  }
  
  .rank-number {
    margin-left: 4px;
    color: white;
    text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
  }
  
  &.rank-recommendation {
    background: linear-gradient(135deg, rgba(227, 137, 116, 0.9) 0%, rgba(227, 137, 116, 0.7) 100%);
  }
  
  &.rank-hot {
    background: linear-gradient(135deg, rgba(238, 63, 77, 0.9) 0%, rgba(250, 126, 35, 0.9) 100%);
  }
  
  &.rank-score {
    background: linear-gradient(135deg, rgba(247, 186, 42, 0.9) 0%, rgba(255, 215, 0, 0.9) 100%);
  }
}

.rank-icon {
  width: 20px;
  height: 20px;
  
  &.gold { color: #FFD700; }
  &.silver { color: #C0C0C0; }
  &.bronze { color: #CD7F32; }
  &.hot-1 { color: #EE3F4D; }
  &.hot-2 { color: #FA7E23; }
  &.hot-3 { color: #E2D849; }
  &.hot-default { color: #3170A7; }
}

.rank-icon-small {
  width: 18px;
  height: 18px;
  color: #30D0BA;
}

// 现代化卡片底部信息
.card-footer-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(255, 255, 255, 0.05) 100%);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  margin: 0;
  
  .info-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 36px;
    height: 36px;
    border-radius: 10px;
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.15) 0%, rgba(255, 255, 255, 0.05) 100%);
    border: 1px solid rgba(255, 255, 255, 0.1);
  }
  
  .info-content {
    display: flex;
    flex-direction: column;
    gap: 2px;
    flex: 1;
  }
  
  .info-label {
    font-size: 11px;
    opacity: 0.8;
    font-weight: 500;
    text-transform: uppercase;
    letter-spacing: 0.5px;
  }
  
  .info-value {
    font-size: 14px;
    font-weight: 700;
    text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  }
  
  &.recommendation {
    .info-icon {
      background: linear-gradient(135deg, rgba(227, 137, 116, 0.2) 0%, rgba(227, 137, 116, 0.1) 100%);
      border-color: rgba(227, 137, 116, 0.3);
    }
    color: rgb(227, 137, 116);
  }
  
  &.watched {
    .info-icon {
      background: linear-gradient(135deg, rgba(125, 197, 235, 0.2) 0%, rgba(125, 197, 235, 0.1) 100%);
      border-color: rgba(125, 197, 235, 0.3);
    }
    color: rgb(125, 197, 235);
  }
}

// 响应式设计优化 - 调整不同屏幕下的间距
@media screen and (max-width: 1200px) {
  .movie-list-container {
    padding: 1.5rem 0.5rem;
  }
  
  .movie-swiper {
    padding: 25px 1.5rem;
    
    :deep(.swiper-button-prev) {
      left: -15px;
    }
    
    :deep(.swiper-button-next) {
      right: -15px;
    }
  }
  
  .movie-card-wrapper {
    padding: 6px;
  }
}

@media screen and (max-width: 768px) {
  .movie-list-container {
    padding: 1rem 0.25rem;
  }
  
  .movie-swiper {
    padding: 20px 1rem;
    
    :deep(.swiper-button-next),
    :deep(.swiper-button-prev) {
      width: 44px;
      height: 44px;
      
      &::after {
        font-size: 16px;
      }
    }
    
    :deep(.swiper-button-prev) {
      left: -10px;
    }
    
    :deep(.swiper-button-next) {
      right: -10px;
    }
  }
  
  .movie-card-wrapper {
    padding: 4px;
    
    &:hover {
      transform: translateY(-8px) scale(1.01);
    }
  }
}
</style>