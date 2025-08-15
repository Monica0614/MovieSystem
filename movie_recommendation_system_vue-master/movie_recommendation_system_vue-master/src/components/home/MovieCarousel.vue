<template>
  <div class="main" :style="{'--bg-image': `url(${activeMoviePic})`}">
    <el-carousel
        ref="carousel"
        class="carousel-first"
        trigger="hover"
        :interval="3000"
        height="35rem"
        type="card"
        arrow="always"
        @change="handleCarouselChange"
    >
      <el-carousel-item
          :label="movie.label"
          class="item"
          v-for="(movie,index) in movies"
          :key="index">
        <a :href="`/movie/info/${movie.id}`" target="_blank">
          <el-image class="img" :src="movie.pic" alt="电影海报"></el-image>
        </a>
      </el-carousel-item>
    </el-carousel>
  </div>
</template>

<script>
// 脚本部分无需修改
import {nextTick, reactive, ref} from "vue";
import movieRequest from "@/api/movie";

export default {
  name: "MovieCarousel",
  components: {},
  setup() {
    let carousel = ref(null);
    let screenWidth = ref(0);
    let movies = reactive([]);
    let activeMoviePic = ref('');

    movieRequest.getHighestRatedMovies().then(res => {
      if (res.code === 200) {
        const responseMovies = res.data;
        if (responseMovies && responseMovies.length > 0) {
          for (let i = 0; i < 3; i++) {
            movies.push({
              id: responseMovies[i].id,
              pic: responseMovies[i].pic,
              label: responseMovies[i].name
            })
          }

          const initialActiveIndex = 1;
          activeMoviePic.value = movies[initialActiveIndex].pic;

          nextTick(() => {
            carousel.value.setActiveItem(initialActiveIndex);
          })
        }
      }
    });

    const handleCarouselChange = (activeIndex) => {
      if (movies[activeIndex]) {
        activeMoviePic.value = movies[activeIndex].pic;
      }
    };

    return {
      movies,
      screenWidth,
      carousel,
      activeMoviePic,
      handleCarouselChange,
    }
  }
}
</script>

<style lang="less" scoped>
// :deep选择器等部分保持不变...
:deep(.el-carousel__item) {
  left: 6%;
}

:deep(.el-carousel__button) {
  background-color: #545c64;
  border-radius: 5px;
  color: #ffffff;
}

// --- 主要修改区域开始 ---

.main {
  width: 100%;
  position: relative;
  // 移除 overflow: hidden，允许伪元素超出容器边界
  // 移除 padding，让伪元素可以紧贴容器的上下边缘
}

.main::before {
  content: '';
  position: absolute;
  top: 0;
  bottom: 0;
  z-index: 0;

  // 核心改动：让伪元素基于视口宽度定位和变换
  width: 100vw; // 宽度设置为100%视口宽度
  left: 50%; // 将左边缘定位到父容器的中心线
  // 通过向左平移自身宽度的50%，实现水平居中于整个页面
  // 同时保留原来的 scale 放大效果，防止模糊后边缘露馅
  transform: translateX(-50%) scale(1.1);

  background-image: var(--bg-image);
  background-size: cover;
  background-position: center;
  filter: blur(20px);
  opacity: 0.5;
}

.carousel-first {
  position: relative;
  z-index: 1;
  // 将原先在 .main 上的 padding 移动到这里，保持轮播图本身的上下间距
  padding: 2rem 0;
}

// --- 主要修改区域结束 ---

.item {
  width: 25rem;
  height: 100%;
  margin: 0 auto;

  .img {
    width: 100%;
    height: 100%;
    border-radius: 5px;
  }
}

// 媒体查询部分保持不变...
@media screen and (max-width: 400px) {
  :deep(.el-carousel__item) {
    left: -14%;
  }
}

@media screen and (min-width: 400px) and (max-width: 600px) {
  :deep(.el-carousel__item) {
    left: -9%;
  }
}

@media screen and (min-width: 600px) and (max-width: 3000px) {
  :deep(.el-carousel__item) {
    left: 6%;
  }
}
</style>