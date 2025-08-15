<template>
  <div class="home-view-wrapper">
    <div class="flex-container">
      <movie-carousel/>
    </div>

    <movie-list
        :opt="1"
        v-if="recommendedMovies.length !== 0"
        :tag="tags[0]"
        :movies="recommendedMovies"
        class="movie-list my-border"
    />

    <movie-list
        :opt="2"
        :tag="tags[1]"
        :movies="mostWatchedMovies"
        class="movie-list my-border"
    />

    <movie-list
        :opt="3"
        :tag="tags[2]"
        :movies="highestRatedMovies"
        class="movie-list my-border"
    />
  </div>
</template>

<script>
// Script 部分与您的原始代码完全相同，无需改动
import MovieCarousel from "@/components/home/MovieCarousel";
import MovieList from "@/components/home/MovieList";
import {ref} from "vue";
import recommendationRequest from "@/api/recommendation";
import movieRequest from "@/api/movie";

export default {
  name: 'HomeView',
  components: {
    MovieCarousel,
    MovieList,
  },
  setup() {
    const tags = ref(['You Might Like', 'Most Watched', 'Highest Rated', 'Today\'s Trending', 'Movies Top 100'])
    let recommendedMovies = ref([])
    recommendationRequest.getRecommendedMoviesByUserId().then(res => {
      if (res.code === 200) {
        recommendedMovies.value = res.data
      }
    }).catch(err => {
      console.error(err)
    })

    let mostWatchedMovies = ref([])
    movieRequest.getMostWatchedMovies().then(res => {
      if (res.code === 200) {
        mostWatchedMovies.value = res.data
      }
    }).catch(err => {
      console.error(err)
    })

    let highestRatedMovies = ref([])
    movieRequest.getHighestRatedMovies().then(res => {
      if (res.code === 200) {
        highestRatedMovies.value = res.data
      }
    }).catch(err => {
      console.error(err)
    })

    return {
      tags,
      recommendedMovies,
      mostWatchedMovies,
      highestRatedMovies,
    }
  }
}
</script>

<style scoped>
/* --- 2. Style 部分是本次修改的核心 --- */

/* 根容器，用于创建背景 */
.home-view-wrapper {
  position: relative; /* 为内部的绝对定位元素提供基准 */
  background-color: #c5c5ba; /* 一个柔和的、现代的浅灰色背景 */
  padding: 1rem 0;
  overflow: hidden; /* 防止光斑溢出容器 */
  z-index: 1;
}

/* 使用伪元素创建背景光斑，无需添加额外 HTML */
.home-view-wrapper::before,
.home-view-wrapper::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  filter: blur(100px); /* 关键的模糊效果 */
  z-index: -1; /* 将光斑置于内容底层 */
}

/* 第一个光斑 */
.home-view-wrapper::before {
  width: 2500px;
  height: 500px;
  background-color: rgb(255, 231, 172); /* 天蓝色 */
  top: -50px;
  left: -100px;
}

/* 第二个光斑 */
.home-view-wrapper::after {
  width: 2500px;
  height: 500px;
  background-color: rgb(255, 231, 172); /* 紫罗兰色 */
  bottom: -80px;
  right: -80px;
}


/* 轮播图容器样式 */
.flex-container {
  display: flex;
  flex-wrap: wrap;
  margin: 0.5rem auto; /* 使用 auto 实现水平居中 */
  max-width: 960px; /* 设置最大宽度，比百分比更稳定 */
  padding: 0 2rem;
}

/* 电影列表容器样式 */
.movie-list {
  padding: 1.5rem;
  margin: 1.5rem auto; /* 上下间距，左右自动居中 */
  max-width: 960px; /* 与轮播图容器对齐 */
  padding: 0 2rem;
}

/* 3. 定义 .my-border 的样式，实现玻璃拟物化效果 */
.my-border {
  background: rgba(0, 0, 0, 0.35); /* 半透明背景 */
  backdrop-filter: blur(12px); /* 磨砂玻璃效果 */
  -webkit-backdrop-filter: blur(12px);
  border-radius: 16px; /* 更大的圆角 */
  border: 1px solid rgba(255, 255, 255, 0.2); /* 细微的亮色边框 */
  box-shadow: 0 8px 32px 0 rgba(100, 100, 100, 0.1); /* 柔和的阴影 */
  padding: 1.5rem; /* 内边距需要在这里定义 */
}

/* 响应式布局调整 */
@media screen and (max-width: 1200px) {
  .flex-container,
  .movie-list {
    max-width: 90%; /* 在较小屏幕上使用百分比宽度 */
    padding: 0 1rem;
  }
  .my-border {
    padding: 1rem;
  }
}
</style>