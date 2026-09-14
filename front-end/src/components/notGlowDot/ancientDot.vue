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

  width: 11px;
  height: 11px;
  min-width: 11px;
  min-height: 11px;
  max-width: 11px;
  max-height: 11px;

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

  width: 11px;
  height: 11px;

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

  width: 9px;
  height: 9px;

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
  top: 2px;
  left: 2.5px;

  width: 3.5px;
  height: 3.5px;

  opacity: 0.4;
  background: #ffffff;

  filter: blur(0.45px);
}
</style>