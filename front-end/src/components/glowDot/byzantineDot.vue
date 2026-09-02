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
  position: relative;

  display: inline-block;
  flex: 0 0 20px;

  width: 20px;
  height: 20px;
  min-width: 20px;
  min-height: 20px;
  max-width: 20px;
  max-height: 20px;

  overflow: hidden;

  line-height: 0;
  vertical-align: middle;

  pointer-events: none;
  user-select: none;
}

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
 * 尺寸：20 × 20px
 * 透明度：50%
 */
.glow-dot__halo--outer {
  top: 0;
  left: 0;

  width: 20px;
  height: 20px;

  opacity: 0.5;

  background: radial-gradient(
    50% 50% at 50% 50%,
    rgba(208, 104, 56, 0.9) 0%,
    rgba(208, 104, 56, 0.45) 40%,
    rgba(208, 104, 56, 0.12) 70%,
    rgba(208, 104, 56, 0) 100%
  );

  filter: blur(0.7px);
}

/*
 * 第四层：中间光晕
 *
 * 尺寸：12.86 × 12.86px
 * 透明度：65%
 */
.glow-dot__halo--middle {
  top: 50%;
  left: 50%;

  width: 12.86px;
  height: 12.86px;

  opacity: 0.65;

  transform: translate(-50%, -50%);

  background: radial-gradient(
    50% 50% at 50% 50%,
    rgba(208, 104, 56, 0.9) 0%,
    rgba(208, 104, 56, 0.45) 40%,
    rgba(208, 104, 56, 0.12) 70%,
    rgba(208, 104, 56, 0) 100%
  );

  filter: blur(0.65px);
}

/*
 * 第三层：靠近核心的光晕
 *
 * 尺寸：7.86 × 7.86px
 * 透明度：85%
 */
.glow-dot__halo--inner {
  top: 50%;
  left: 50%;

  width: 7.86px;
  height: 7.86px;

  opacity: 0.85;

  transform: translate(-50%, -50%);

  background: radial-gradient(
    50% 50% at 50% 50%,
    rgba(208, 104, 56, 0.9) 0%,
    rgba(208, 104, 56, 0.45) 40%,
    rgba(208, 104, 56, 0.12) 70%,
    rgba(208, 104, 56, 0) 100%
  );

  filter: blur(0.45px);
}

/*
 * 第二层：核心小球
 *
 * 尺寸：5 × 5px
 */
.glow-dot__core {
  top: 50%;
  left: 50%;

  width: 5px;
  height: 5px;

  transform: translate(-50%, -50%);

  background: radial-gradient(
    65% 65% at 35% 30%,
    #ffaa78 0%,
    #d06838 45%,
    #701800 100%
  );

  box-shadow:
    inset -0.3px -0.3px 0.6px rgb(255 255 255 / 22%),
    inset 0.3px 0.4px 0.7px rgb(60 0 20 / 32%),
    0 0.4px 0.8px rgb(96 0 32 / 30%);
}

/*
 * 第一层：核心高光
 *
 * 尺寸：1.79 × 1.79px
 * 颜色：#FFFFFF
 * 透明度：40%
 */
.glow-dot__highlight {
  top: 8px;
  left: 8px;

  width: 1.79px;
  height: 1.79px;

  opacity: 0.4;
  background: #ffffff;

  filter: blur(0.45px);
}
</style>