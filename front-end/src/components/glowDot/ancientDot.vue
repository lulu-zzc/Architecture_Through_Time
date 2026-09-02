<script setup>
defineOptions({
  name: 'GlowDot'
})
</script>

<template>
  <span
    class="glow-dot"
    aria-hidden="true"
  >
    <!-- 第五层：最外侧光晕 -->
    <span class="glow-dot__halo glow-dot__halo--outer" />

    <!-- 第四层：中间光晕 -->
    <span class="glow-dot__halo glow-dot__halo--middle" />

    <!-- 第三层：靠近核心的光晕 -->
    <span class="glow-dot__halo glow-dot__halo--inner" />

    <!-- 第二层：5 × 5px 核心球 -->
    <span class="glow-dot__core" />

    <!-- 第一层：1.79 × 1.79px 高光 -->
    <span class="glow-dot__highlight" />
  </span>
</template>

<style scoped>
.glow-dot {
  /*
   * 整个组件严格限制为 20 × 20px。
   */
  position: relative;

  display: inline-block;
  flex: 0 0 20px;

  width: 20px;
  height: 20px;
  min-width: 20px;
  min-height: 20px;
  max-width: 20px;
  max-height: 20px;

  /*
   * 防止模糊效果超出 20 × 20px。
   */
  overflow: hidden;

  line-height: 0;
  vertical-align: middle;

  pointer-events: none;
  user-select: none;
}

/*
 * 所有圆层都以组件中心为基准。
 */
.glow-dot__halo,
.glow-dot__core,
.glow-dot__highlight {
  position: absolute;

  display: block;
  border-radius: 50%;

  pointer-events: none;
}

/*
 * 第五层：最外侧光晕
 *
 * 原始尺寸：
 * width: 20px
 * height: 20px
 * opacity: 50%
 */
.glow-dot__halo--outer {
  top: 0;
  left: 0;

  width: 20px;
  height: 20px;

  opacity: 0.5;

  /*
   * 在到达组件边缘之前完全变透明，
   * 避免 overflow:hidden 产生明显切边。
   */
  background: radial-gradient(
    circle at center,

    rgb(192 56 88 / 35%) 0%,
    rgb(192 56 88 / 28%) 20%,
    rgb(192 56 88 / 18%) 42%,
    rgb(192 56 88 / 9%) 62%,
    rgb(192 56 88 / 3%) 78%,
    rgb(192 56 88 / 0%) 92%
  );

  filter: blur(0.7px);
}

/*
 * 第四层：第二层光晕
 *
 * 原始尺寸：
 * width: 12.86px
 * height: 12.86px
 * opacity: 65%
 */
.glow-dot__halo--middle {
  top: 50%;
  left: 50%;

  width: 12.86px;
  height: 12.86px;

  opacity: 0.65;

  transform: translate(-50%, -50%);

  background: radial-gradient(
    circle at center,

    rgb(192 56 88 / 55%) 0%,
    rgb(192 56 88 / 42%) 24%,
    rgb(192 56 88 / 25%) 48%,
    rgb(192 56 88 / 10%) 70%,
    rgb(192 56 88 / 0%) 100%
  );

  filter: blur(0.65px);
}

/*
 * 第三层：靠近核心的光晕
 *
 * 原始尺寸：
 * width: 7.86px
 * height: 7.86px
 * opacity: 85%
 */
.glow-dot__halo--inner {
  top: 50%;
  left: 50%;

  width: 7.86px;
  height: 7.86px;

  opacity: 0.85;

  transform: translate(-50%, -50%);

  background: radial-gradient(
    circle at center,

    rgb(192 56 88 / 70%) 0%,
    rgb(192 56 88 / 52%) 30%,
    rgb(192 56 88 / 28%) 56%,
    rgb(192 56 88 / 10%) 76%,
    rgb(192 56 88 / 0%) 100%
  );

  filter: blur(0.45px);
}

/*
 * 第二层：核心小球
 *
 * 原始尺寸：
 * width: 5px
 * height: 5px
 *
 * 颜色：
 * #F08898
 * #C03858
 * #600020
 */
.glow-dot__core {
  top: 50%;
  left: 50%;

  width: 5px;
  height: 5px;

  transform: translate(-50%, -50%);

  background: radial-gradient(
    circle at 32% 28%,

    #ffd0d8 0%,
    #f08898 15%,
    #c03858 50%,
    #8d1238 76%,
    #600020 100%
  );

  /*
   * 轻微增加球体立体感。
   */
  box-shadow:
    inset -0.3px -0.3px 0.6px rgb(255 255 255 / 22%),
    inset 0.3px 0.4px 0.7px rgb(60 0 20 / 32%),
    0 0.4px 0.8px rgb(96 0 32 / 30%);
}

/*
 * 第一层：核心高光
 *
 * 原始尺寸：
 * width: 1.79px
 * height: 1.79px
 * opacity: 40%
 * layer blur: 2.4
 */
.glow-dot__highlight {
  /*
   * 高光稍微向左上移动。
   */
  top: 8px;
  left: 8px;

  width: 1.79px;
  height: 1.79px;

  opacity: 0.4;
  background: #ffffff;

  filter: blur(0.45px);
}
</style>