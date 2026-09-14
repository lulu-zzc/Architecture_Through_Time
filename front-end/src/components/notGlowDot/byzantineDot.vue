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
  position: relative;

  display: inline-block;
  flex: 0 0 20px;

  width: 11px;
  height: 11px;
  min-width: 11px;
  min-height: 11px;
  max-width: 11px;
  max-height: 11px;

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
 * 第三层：靠近核心的光晕
 *
 * 尺寸：7.86 × 7.86px
 * 透明度：85%
 */
.glow-dot__halo--inner {
  top: 50%;
  left: 50%;

  width: 11px;
  height: 11px;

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

  width: 9px;
  height: 9px;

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
  top: 2px;
  left: 2.5px;

  width: 3.5px;
  height: 3.5px;

  opacity: 0.4;
  background: #ffffff;

  filter: blur(0.45px);
}
</style>