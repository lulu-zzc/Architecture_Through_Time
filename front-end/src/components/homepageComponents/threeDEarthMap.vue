<style scoped>
    .archival-globe {
      --paper: #ece2d8;
      --ink: #4b4034;
      position: relative;
      width: 100%;
      height: 100%;
      min-width: 280px;
      min-height: 420px;
      overflow: hidden;
      color: var(--ink);
      font-family: Georgia, 'Times New Roman', serif;
      isolation: isolate;

      top: -50px;
      bottom: 0;
      z-index: 2000;
    }

    .archival-globe,
    .archival-globe * {
      box-sizing: border-box;
    }

    /* Very low-opacity paper grain and fibres. */
    .archival-globe::before,
    .archival-globe::after {
      content: '';
      position: absolute;
      z-index: 0;
      inset: 0;
      pointer-events: none;
    }

    .archival-globe::before {
      opacity: 0.11;
      mix-blend-mode: multiply;
      background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 190 190' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.67' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)' opacity='.24'/%3E%3C/svg%3E");
    }

    .archival-globe::after {
      opacity: 0.16;
      background:
        repeating-linear-gradient(7deg, transparent 0 28px, rgb(91 70 48 / 2.2%) 29px, transparent 30px 63px),
        repeating-linear-gradient(97deg, transparent 0 46px, rgb(255 255 255 / 11%) 47px, transparent 49px 92px);
    }

    .globe-stage,
    .canvas-host,
    .marker-layer {
      position: absolute;
      inset: 0;
    }

    .globe-stage {
      z-index: 1;
      overflow: hidden;
      touch-action: none;
    }

    .ring-toggle {
      position: absolute;
      z-index: 4;
      bottom: 16px;
      right: 18px;
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 5px 8px;
      border: 1px solid rgb(112 92 69 / 20%);
      border-radius: 999px;
      background: rgb(244 236 226 / 62%);
      color: rgb(75 64 52 / 72%);
      font: 10px/1 Georgia, 'Times New Roman', serif;
      cursor: default;
      opacity: 0.72;
      transition: opacity 160ms ease, background-color 160ms ease;
      pointer-events: auto;
    }

    .ring-toggle:hover,
    .ring-toggle:focus-visible {
      opacity: 1;
      background: rgb(244 236 226 / 88%);
    }

    .ring-toggle:focus-visible {
      outline: 2px solid rgb(169 149 120 / 68%);
      outline-offset: 2px;
    }

    .ring-toggle__indicator {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: currentColor;
    }

    .ring-toggle[aria-pressed="false"] .ring-toggle__indicator {
      background: transparent;
      box-shadow: inset 0 0 0 1px currentColor;
    }

    .globe-actions {
      position: absolute;
      z-index: 4;
      right: 18px;
      bottom: 14px;
      display: flex;
      flex-direction: column;
      align-items: flex-end;
      gap: 6px;
      pointer-events: auto;
    }

    .globe-actions .ring-toggle {
      position: static;
      min-height: 28px;
      padding: 6px 10px;
      cursor: pointer;
      margin-right: 6px;
    }

    .submit-building {
      display: inline-flex;
      min-height: 28px;
      align-items: center;
      gap: 4px;
      padding: 6px 10px;
      border: 1px solid #a78322;
      border-radius: 999px;
      background: #b8922a;
      color: #fff;
      font: 10px/1 Georgia, 'Times New Roman', serif;
      cursor: pointer;
      opacity: 0.95;
      transition: opacity 160ms ease, background-color 160ms ease;
    }

    .submit-building:hover,
    .submit-building:focus-visible {
      background: #a78322;
      opacity: 1;
    }

    .submit-building:focus-visible {
      outline: 2px solid rgb(169 149 120 / 68%);
      outline-offset: 2px;
    }

    @media (max-width: 820px) {
      .globe-actions {
        right: 10px;
        bottom: 10px;
      }
    }

    .globe-stage::before {
      content: '';
      position: absolute;
      z-index: 0;
      left: 69%;
      top: 92%;
      width: min(76%, 1080px);
      height: min(13%, 94px);
      transform: translate(-50%, -50%);
      border-radius: 50%;
      background: radial-gradient(ellipse, rgb(73 54 36 / 15%) 0%, rgb(113 84 56 / 7%) 46%, transparent 75%);
      filter: blur(22px);
      pointer-events: none;
    }

    .canvas-host {
      z-index: 1;
      cursor: grab;
    }

    .country-hover-name {
      position: absolute;
      z-index: 3;
      max-width: min(28ch, 43%);
      padding: 3px 10px;
      border: 1px solid rgb(255 245 224 / 30%);
      border-radius: 300px;
      background: linear-gradient(170deg, rgb(255 247 228 / 28%), rgb(230 203 161 / 5%));
      -webkit-backdrop-filter: blur(3px) saturate(1.2);
      backdrop-filter: blur(3px) saturate(1.2);
      box-shadow:
        inset 0 1px 2px rgb(255 250 233 / 50%),
        inset 0 -2px 4px rgb(139 102 53 / 13%),
        0 3px 10px rgb(73 49 26 / 15%);
      color: #523921;
      font: 600 13px/1.2 'Inria Serif', Georgia, serif;
      text-align: center;
      overflow-wrap: anywhere;
      pointer-events: none;
    }

    .canvas-host:active { cursor: grabbing; }

    :deep(.canvas-host canvas) {
      display: block;
      width: 100%;
      height: 100%;
      outline: none;
    }

    .marker-layer {
      z-index: 2;
      overflow: hidden;
      pointer-events: none;
    }

    :deep(.marker-button) {
      position: absolute;
      width: 38px;
      height: 38px;
      margin: 0;
      padding: 0;
      border: 0;
      border-radius: 50%;
      outline: none;
      background: transparent;
      pointer-events: auto;
      transform: translate(-50%, -50%);
      pointer-events: none;
    }

    :deep(.marker-button:focus-visible) {
      box-shadow:
        0 0 0 1px rgb(255 250 243 / 96%),
        0 0 0 3px rgb(169 149 120 / 62%),
        0 0 14px rgb(188 149 96 / 28%);
    }

    :global(.archival-marker-tooltip) {
      position: fixed;
      z-index: 2990;
      min-width: 60px;
      max-width: min(160px, calc(100vw - 20px));
      padding: 1px 4px;
      border: 1px solid rgb(157 139 112 / 34%);
      border-radius: 3px;
      background: rgb(244 236 226 / 70%);
      box-shadow: 0 5px 16px rgb(75 64 52 / 9%);
      color: #4b4034;
      font-family: "Inria Serif", serif;
      line-height: 1.3;
      pointer-events: none;
      user-select: none;
    }

    :global(.archival-marker-tooltip[hidden]) { display: none; }

    :global(.archival-marker-tooltip strong),
    :global(.archival-marker-tooltip span) {
      display: block;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    :global(.archival-marker-tooltip strong) {
      max-width: 146px;
      font-size: 10px;
      font-weight: 500;
    }

    :global(.archival-marker-tooltip span) {
      margin-top: 2px;
      color: #806d59;
      font-size: 8px;
      letter-spacing: 0.03em;
    }

    .load-status {
      position: fixed;
      width: 1px;
      height: 1px;
      margin: -1px;
      padding: 0;
      overflow: hidden;
      clip: rect(0, 0, 0, 0);
      white-space: nowrap;
      border: 0;
    }

    :deep(.no-webgl) {
      display: grid;
      position: absolute;
      z-index: 5;
      inset: 0;
      padding: 28px;
      place-items: center;
      background: var(--paper);
      color: var(--ink);
      text-align: center;
    }

    .small-arch-cards-layer {
      position: fixed;
      z-index: 3000;
      inset: 0;

      width: 100vw;
      height: 100dvh;

      overflow: hidden;
      pointer-events: none;
    }

    .small-arch-card-item {
      position: absolute;
      top: 0;
      left: 0;

      width: 180px;
      height: 90px;

      pointer-events: auto;
      will-change: transform;
      cursor: grab;
      touch-action: none;
      user-select: none;
    }

    @media (max-width: 820px) {
      .globe-stage::before {
        left: 50%;
        top: 72%;
        width: 88%;
        height: 8%;
      }

      :deep(.marker-button) {
        width: 34px;
        height: 34px;
      }

      .ring-toggle {
        bottom: 10px;
        right: 10px;
      }
    }

    .marker-fan {
        position: fixed;
        inset: 0;
        z-index: 3100;
        pointer-events: none;
    }

    .marker-fan__dot {
        position: fixed;
        z-index: 2;
        width: var(--fan-hit);
        height: var(--fan-hit);
        transform: translate(-50%, -50%);
        padding: 0;
        border: 0;
        border-radius: 50%;
        background: transparent;
        cursor: pointer;
        pointer-events: auto;
    }

    .marker-fan__dot:disabled {
        pointer-events: none;
    }

    .marker-fan__dot:hover,
    .marker-fan__dot:focus-visible {
        z-index: 3;
    }

    .marker-fan__dot:focus-visible {
        outline: 1px solid #785528;
        outline-offset: 2px;
    }

    .marker-fan__name {
        position: absolute;
        top: calc(50% + var(--fan-label-offset));
        left: calc(50% + var(--fan-label-gap));
        transform: translateY(-50%);
        box-sizing: border-box;
        width: max-content;
        max-width: var(--fan-label-width);
        padding: 3px 6px;
        overflow: hidden;
        border: 1px solid rgb(255 251 237 / 72%);
        border-radius: 10px;
        background: linear-gradient(145deg, rgb(255 250 237 / 40%), rgb(228 206 177 / 20%));
        backdrop-filter: blur(5px) saturate(115%);
        box-shadow: inset 0 1px 0 rgb(255 255 255 / 25%), 0 2px 8px rgb(77 51 30 / 20%);
        color: #3D281B;
        font: 600 12px/1.2 'Inria Serif', Georgia, serif;
        text-align: left;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .marker-fan__name--left {
        right: calc(50% + var(--fan-label-gap));
        left: auto;
    }

    .marker-fan__dot:hover .marker-fan__name,
    .marker-fan__dot:focus-visible .marker-fan__name {
        border-color: #b38a51;
        background: rgb(255 247 226 / 58%);
    }
</style>

<template>
  <section ref="globeShellRef" class="archival-globe" aria-label="Interactive archival relief globe">
    <div class="globe-stage">
      <div ref="canvasHostRef" class="canvas-host"></div>
      <div ref="markerLayerRef" class="marker-layer" aria-label="Architecture location buttons"></div>
      <div v-if="hoveredCountryName" class="country-hover-name" :style="countryLabelStyle">
        {{ hoveredCountryName }}
      </div>
      <div ref="loadStatusRef" class="load-status" aria-live="polite">Loading geographic archive…</div>
    </div>
    <div class="globe-actions">
      <button
        class="ring-toggle"
        type="button"
        :aria-pressed="showRings"
        :aria-label="showRings ? 'Hide orbit rings' : 'Show orbit rings'"
        :title="showRings ? 'Hide orbit rings' : 'Show orbit rings'"
        @click="toggleRings"
      >
        <span class="ring-toggle__indicator" aria-hidden="true"></span>
        <span>Rings {{ showRings ? 'on' : 'off' }}</span>
      </button>
      
      <button
        class="submit-building"
        type="button"
        @click="goToSubmitBuilding"
      >
        <span aria-hidden="true">＋</span>
        Submit Building
      </button>
    </div>
    
    <!-- Vue renders the existing card outside the clipped canvas container. -->
    <Teleport to="body">
     <div
          v-if="markerChooser"
          ref="markerChooserRef"
          class="marker-fan"
          role="group"
          aria-label="Choose a nearby building"
          @keydown.esc.stop.prevent="closeMarkerChooser"
      >
          <button
              v-for="option in markerChooser.options"
              :key="option.building.id"
              type="button"
              class="marker-fan__dot"
              :disabled="!markerChooser.ready"
              :style="{
                  left: `${option.x}px`,
                  top: `${option.y}px`,
                  '--fan-hit': `${option.hitSize}px`,
              }"
              :aria-label="option.building.name"
              @click="confirmMarkerChoice(option.building.id)"
          >
              <span
                  v-if="markerChooser.ready"
                  class="marker-fan__name"
                  :class="{ 'marker-fan__name--left': option.labelOnLeft }"
                  :style="{
                      '--fan-label-gap': `${option.labelGap}px`,
                      '--fan-label-offset': `${option.labelY - option.y}px`,
                      '--fan-label-width': `${option.labelWidth}px`,
                  }"
                  :title="option.building.name"
                  aria-hidden="true"
              >{{ option.building.name }}</span>
          </button>
      </div>

      <div
        v-if="selectedCardBuildings.length"
        class="small-arch-cards-layer"
        aria-label="Selected architecture cards"
      >
        <div
          v-for="card in selectedCardBuildings"
          :key="card.id"
          class="small-arch-card-item"
          :style="{
            transform: `translate3d(${card.left}px, ${card.top}px, 0)`,
            visibility: card.positioned ? 'visible' : 'hidden',
          }"
          @pointerdown="startSmallCardDrag($event, card)"
          @pointermove="moveSmallCard($event, card)"
          @pointerup="endSmallCardDrag"
          @pointercancel="endSmallCardDrag"
          @lostpointercapture="endSmallCardDrag"
          @dragstart.prevent
        >
          <SmallArchCard
            :idArch="Number(card.id)"
            @close="handleSmallCardClose(card.id)"
          />
        </div>
      </div>
    </Teleport>
  </section>
</template>

<script>
let savedSmallCards = []
</script>

<script setup>
    import { onBeforeUnmount, onMounted, ref, watch, nextTick} from 'vue'
    import SmallArchCard from '../basicArchCard/smallArchCard.vue'
    import * as THREE from 'three'
    import { OrbitControls } from 'three/addons/controls/OrbitControls.js'
    import { createCountryHover } from './countryHover'
    import { Line2 } from 'three/addons/lines/Line2.js'
    import { LineMaterial } from 'three/addons/lines/LineMaterial.js'
    import { LineGeometry } from 'three/addons/lines/LineGeometry.js'
    import { storeToRefs } from 'pinia'
    import { useMapRingPreferenceStore } from '@/stores/mapRingPreferenceStore'

    import { useRouter } from 'vue-router'
    import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'
    import { ElMessage } from 'element-plus'

    const router = useRouter()
    const logInAndSignUpStore = useLogInAndSignUpStore()

    function goToSubmitBuilding() {
      if (logInAndSignUpStore.accountState !==logInAndSignUpStore.ACCOUNT_STATE.HAVE_ACCOUNT) {
        ElMessage.warning('Please log in to submit a building.')
        return
      }
      router.push({ name: 'addArchitecturePage' })
    }

    // Bind the existing controls' state in the parent; DOM positions are not guessed.
    const props = defineProps({
      startYear: { type: Number, default: null },
      endYear: { type: Number, default: null },
      minYear: { type: Number, default: 1100 },
      maxYear: { type: Number, default: () => new Date().getFullYear() },
      selectedStyleIds: { type: Array, default: () => [] },
      selectedBuildingIds: { type: Array, default: () => [] },
      buildings: { type: Array, default: () => [] },
    })

    const emit = defineEmits([
      'marker-select',
      'building-select',
      'building-deselect',
    ])
    const globeShellRef = ref(null)
    const canvasHostRef = ref(null)
    const markerLayerRef = ref(null)
    const loadStatusRef = ref(null)
    const selectedCardBuildings = ref([])
    const pendingSmallCards = new Map(
      savedSmallCards.map(card => [
        card.id,
        {
          ...card,
          left: Math.min(card.left, Math.max(0, window.innerWidth - 180)),
          top: Math.min(card.top, Math.max(0, window.innerHeight - 90)),
        },
      ]),
    )

    const smallCardDrag = ref(null)

    function startSmallCardDrag(event, card) {
      if (
        event.button !== 0 ||
        !event.isPrimary ||
        smallCardDrag.value ||
        event.target.closest('button, a, input, textarea, select')
      ) return

      const element = event.currentTarget
      event.preventDefault()
      element.setPointerCapture(event.pointerId)

      smallCardDrag.value = {
        cardId: card.id,
        pointerId: event.pointerId,
        startX: event.clientX,
        startY: event.clientY,
        left: card.left,
        top: card.top,
        width: element.offsetWidth,
        height: element.offsetHeight,
      }
    }

    function moveSmallCard(event, card) {
      const drag = smallCardDrag.value
      if (!drag || drag.cardId !== card.id || drag.pointerId !== event.pointerId) return

      const dx = event.clientX - drag.startX
      const dy = event.clientY - drag.startY
      if (Math.hypot(dx, dy) < 3 && !drag.moved) return

      drag.moved = true
      card.manuallyPositioned = true

      const maxLeft = Math.max(0, window.innerWidth - drag.width)
      const maxTop = Math.max(0, window.innerHeight - drag.height)
      card.left = Math.min(maxLeft, Math.max(0, drag.left + dx))
      card.top = Math.min(maxTop, Math.max(0, drag.top + dy))
    }

    function endSmallCardDrag(event) {
      if (smallCardDrag.value?.pointerId === event.pointerId) {
        smallCardDrag.value = null
      }
    }

    const ringPreference = useMapRingPreferenceStore()
    const { showRings } = storeToRefs(ringPreference)
    const hoveredCountryName = ref('')
    const countryLabelStyle = ref({})
    const markerChooser = ref(null)
    const markerChooserRef = ref(null)
    let chooseMarkerFromList = () => {}

    function closeMarkerChooser() {
        markerChooser.value = null
        canvasHostRef.value?.querySelector('canvas')?.focus()
    }

    function confirmMarkerChoice(id) {
        closeMarkerChooser()
        chooseMarkerFromList(id)
    }

    let applyRingVisibility = () => {}
    watch(showRings,() => applyRingVisibility(), { flush: 'sync' },)
    function toggleRings() {
      ringPreference.toggleRings()
    }
    
    // Bridge from the template to the scene state created inside onMounted.
    let closeCardHandler = () => {}
    function handleSmallCardClose(id) {
      closeCardHandler(id)
    }
    let disposeScene = () => {}

    onMounted(() => {

    const PALETTE = {
      // Coastline / side shadow
      landSide: 0xBFA98A,

      // Map line details
      border: 0x6a523b,     // engraved brown line
      river: 0x5f4a35,       // softer warm river line

      // Decorative lines / active effects
      gold: 0xC49A5C,       // antique gold
      goldDeep: 0x9A7042,   // darker old-gold for route lines
    }

    const STYLE_MARKER_PALETTE = {
      1: { coreLightest: '#F0D050', coreLight: '#F0D050', coreMid: '#C8A020', coreDark: '#605000', coreDeep: '#605000', haloInner: '#C8A020', haloMiddle: '#C8A020', haloOuter: '#C8A020', stem: '#C8A020' },
      2: { coreLightest: '#F8E8C0', coreLight: '#F8E8C0', coreMid: '#C8A878', coreDark: '#685020', coreDeep: '#685020', haloInner: '#C8A878', haloMiddle: '#C8A878', haloOuter: '#C8A878', stem: '#C8A878' },
      3: { coreLightest: '#F0B850', coreLight: '#F0B850', coreMid: '#C87820', coreDark: '#583000', coreDeep: '#583000', haloInner: '#C87820', haloMiddle: '#C87820', haloOuter: '#C87820', stem: '#E07828' },
      4: { coreLightest: '#FFAA78', coreLight: '#FFAA78', coreMid: '#D06838', coreDark: '#701800', coreDeep: '#701800', haloInner: '#D06838', haloMiddle: '#D06838', haloOuter: '#D06838', stem: '#C45A18' },
      5: { coreLightest: '#FFF0A0', coreLight: '#FFF0A0', coreMid: '#E8C040', coreDark: '#906800', coreDeep: '#906800', haloInner: '#E8C040', haloMiddle: '#E8C040', haloOuter: '#E8C040', stem: '#E8C040' },
      6: { coreLightest: '#F08898', coreLight: '#F08898', coreMid: '#C03858', coreDark: '#600020', coreDeep: '#600020', haloInner: '#C03858', haloMiddle: '#C03858', haloOuter: '#C03858', stem: '#C03858' },
    }
    const DEFAULT_STYLE_MARKER_PALETTE = { coreLightest: '#F08898', coreLight: '#F08898', coreMid: '#C03858', coreDark: '#600020', coreDeep: '#600020', haloInner: '#C03858', haloMiddle: '#C03858', haloOuter: '#C03858', stem: '#C03858' }

    const GLOBE_RADIUS = 2.4
    const LAND_BASE_OFFSET = 0.008
    const TERRAIN_DISPLACEMENT_SCALE = 0.15

    // PBR surface controls are independent of the global terrain displacement.
    const USE_PLASTER_ALBEDO = true
    const PLASTER_REPEAT_X = 2.5
    const PLASTER_REPEAT_Y = 2.5
    const LAND_PLASTER_BUMP_SCALE = 0.013
    const OCEAN_PLASTER_BUMP_SCALE = 0.0005

    const LAND_COLOR = 0xfcebd5
    const OCEAN_COLOR = 0xd5b78d

    const GLOBE_TEXTURE_ROTATION_Y = 450
    const FLIP_GLOBAL_TEXTURE_Y = true
    const DESKTOP_DIAMETER_RATIO = 1.1
    const DESKTOP_CENTER_X = 0.65
    const DESKTOP_CENTER_Y = 0.59
    const AUTO_ROTATE_SPEED = 0.5
    const AUTO_ROTATE_RESUME_DELAY = 1000

    const ORBIT_COLORS = {
      faint: 0xbca583,
      normal: 0xb18c5e,
      active: 0xc49a62,
      deep: 0x94714a,
    }
    const ORBIT_VISUALS = {
      faintOpacity: 0.20,
      normalOpacity: 0.38,
      activeOpacity: 0.62,
      faintWidth: 0.85,
      normalWidth: 1.4,
      strongWidth: 1.9,
      activeWidth: 2.4,
      animationMultiplier: 1.0,
      nodeOpacity: 0.68,
    }

    const TEXTURES = {
      terrain: '/textures/globe/terrain-height-4096.png',
      landMask: '/textures/globe/land-mask-4096.png',
      borders: '/textures/globe/borders-4096.png',
      rivers: '/textures/globe/rivers-4096.png',
    }

    // These files exist directly under public/textures/globe (no pbr subfolder).
    const PBR_TEXTURES = {
      albedo: '/textures/globe/white_plaster_02_diff_1536.jpg',
      surfaceHeight: '/textures/globe/white_plaster_02_disp_1k.png',
      roughness: '/textures/globe/white_plaster_02_rough_1k.jpg',
    }

    const canvasHost = canvasHostRef.value
    const globeShell = globeShellRef.value
    const markerLayer = markerLayerRef.value
    const loadStatus = loadStatusRef.value

    if (!canvasHost || !globeShell || !markerLayer || !loadStatus) return

    let disposed = false
    let frameId = 0
    let autoRotateTimer = 0
    let controlsInteracting = false
    let responsiveMarkerScale = 1
    const motionPreference = window.matchMedia('(prefers-reduced-motion: reduce)')
    let reducedMotion = motionPreference.matches

    const scene = new THREE.Scene()
    const camera = new THREE.OrthographicCamera(-4, 4, 3, -3, 0.1, 50)
    camera.position.set(0, 0.10, 9)

    let renderer
    try {
      renderer = new THREE.WebGLRenderer({
        antialias: true,
        alpha: true,
        powerPreference: 'high-performance',
      })
    } catch (error) {
      canvasHost.innerHTML = '<div class="no-webgl">WebGL is unavailable in this browser.</div>'
      throw error
    }

    renderer.setClearColor(0x000000, 0)
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.75))
    renderer.outputColorSpace = THREE.SRGBColorSpace
    renderer.toneMapping = THREE.ACESFilmicToneMapping
    renderer.toneMappingExposure = 1.12
    renderer.shadowMap.enabled = true
    renderer.shadowMap.type = THREE.PCFShadowMap
    renderer.domElement.tabIndex = 0
    renderer.domElement.setAttribute('role', 'img')
    renderer.domElement.setAttribute('aria-label', 'Rotatable three-dimensional ivory relief globe with architecture markers')
    canvasHost.appendChild(renderer.domElement)

    const controls = new OrbitControls(camera, renderer.domElement)
    controls.enableDamping = true
    controls.dampingFactor = 0.07
    controls.enablePan = false
    controls.enableZoom = true
    controls.zoomSpeed = 0.30
    controls.rotateSpeed = 0.34
    controls.minZoom = 0.75
    controls.maxZoom = 1.85
    controls.minPolarAngle = Math.PI * 0.18
    controls.maxPolarAngle = Math.PI * 0.82
    controls.autoRotate = !reducedMotion
    controls.autoRotateSpeed = AUTO_ROTATE_SPEED
    controls.target.set(0, 0, 0)

    const orbitSystem = new THREE.Group()
    const globeSystem = new THREE.Group()
    const oceanSystem = new THREE.Group()
    const landSystem = new THREE.Group()
    const markerSystem = new THREE.Group()
    globeSystem.add(oceanSystem, landSystem, markerSystem)
    scene.add(orbitSystem, globeSystem)
    applyRingVisibility = () => {
      orbitSystem.visible = globeSystem.visible && showRings.value
    }

    /* High ambient fill keeps both hemispheres legible; soft side lights reveal relief. */
    const hemisphereLight = new THREE.HemisphereLight(0xfff8ee, 0xa89173, 0.95)
    scene.add(hemisphereLight)

    const ambientLight = new THREE.AmbientLight(0xfff2e2, 1.05)
    scene.add(ambientLight)

    const keyLight = new THREE.DirectionalLight(0xffead2, 0.8)
    keyLight.position.set(-4.5, 6.5, 7.5)
    keyLight.castShadow = true
    keyLight.shadow.mapSize.set(1024, 1024)
    keyLight.shadow.bias = -0.00012
    keyLight.shadow.normalBias = 0.014
    scene.add(keyLight)

    const counterLight = new THREE.DirectionalLight(0xfff0dc, 0.8)
    counterLight.position.set(4.5, -6.5, -7.5)
    scene.add(counterLight)

    const leftFillLight = new THREE.DirectionalLight(0xfff0dc, 0.8)
    leftFillLight.position.set(-7.5, 0, 6.5)
    scene.add(leftFillLight)

    const rightFillLight = new THREE.DirectionalLight(0xfff0dc, 0.8)
    rightFillLight.position.set(7.5, 0, 6.5)
    scene.add(rightFillLight)

    const rimLight = new THREE.DirectionalLight(0xd8c2a6, 0.65)
    rimLight.position.set(5, -1, 4)
    scene.add(rimLight)

    const fillLight = new THREE.DirectionalLight(0xd8c2a6, 0.42)
    fillLight.position.set(6, 1, 6)
    scene.add(fillLight)

    const lowerFill = new THREE.DirectionalLight(0xc6ad8e, 0.34)
    lowerFill.position.set(-2, -5, 4)
    scene.add(lowerFill)

    const materialDetailLight = new THREE.DirectionalLight(0xffead4, 0.45)
    materialDetailLight.position.set(-6, 3, 5)
    scene.add(materialDetailLight)

    /* Only plaster albedo uses sRGB; the other six textures contain linear data. */
    const loadingManager = new THREE.LoadingManager()
    const textureLoader = new THREE.TextureLoader(loadingManager)
    const maxAnisotropy = renderer.capabilities.getMaxAnisotropy()
    let textureLoadFailed = false

    globeSystem.visible = false
    orbitSystem.visible = false

    loadingManager.onStart = (_url, loaded, total) => {
      if (!disposed) loadStatus.textContent = `Loading globe textures ${loaded}/${total}…`
    }

    loadingManager.onProgress = (_url, loaded, total) => {
      if (!disposed) loadStatus.textContent = `Loading globe textures ${loaded}/${total}…`
    }

    loadingManager.onError = (url) => {
      if (Object.values(TEXTURES).includes(url)) {
          textureLoadFailed = true
      }
      if (!disposed) loadStatus.textContent = `Unable to load globe texture: ${url}`
      console.error(`Unable to load globe texture: ${url}`)
    }

    loadingManager.onLoad = () => {
        if (disposed || textureLoadFailed) return

        globeSystem.visible = true
        applyRingVisibility()
        loadStatus.textContent = 'Globe ready'
    }

    const loadedTextures = new Set()

    function loadDataTexture(
      url,
      {
        tiled = false,
        colorSpace = THREE.NoColorSpace,
        onLoad,
      } = {},
    ) {
      const texture = textureLoader.load(url, onLoad)
      loadedTextures.add(texture)

      texture.colorSpace = colorSpace
      texture.wrapS = THREE.RepeatWrapping
      texture.wrapT = tiled
        ? THREE.RepeatWrapping
        : THREE.ClampToEdgeWrapping

      texture.repeat.set(
        tiled ? PLASTER_REPEAT_X : 1,
        tiled ? PLASTER_REPEAT_Y : 1,
      )

      texture.flipY = tiled ? false : FLIP_GLOBAL_TEXTURE_Y
      if (!tiled) texture.needsUpdate = true

      texture.anisotropy = Math.min(8, maxAnisotropy)
      texture.minFilter = THREE.LinearMipmapLinearFilter
      texture.magFilter = THREE.LinearFilter
      texture.generateMipmaps = true

      return texture
    }

    const terrainTexture = loadDataTexture(TEXTURES.terrain)
    const landMaskTexture = loadDataTexture(TEXTURES.landMask)
    const bordersTexture = loadDataTexture(TEXTURES.borders)
    const riversTexture = loadDataTexture(TEXTURES.rivers)

    function loadPlasterTextures() {
        function loadPlasterMap(name, url, colorSpace = THREE.NoColorSpace) {
            loadDataTexture(url, {
                tiled: true,
                colorSpace,
                onLoad(texture) {
                    if (disposed) return

                    landMaterial[name] = texture
                    oceanMaterial[name] = texture
                    landMaterial.needsUpdate = true
                    oceanMaterial.needsUpdate = true
                },
            })
        }

        if (USE_PLASTER_ALBEDO) {
            loadPlasterMap('map', PBR_TEXTURES.albedo, THREE.SRGBColorSpace)
        }

        loadPlasterMap('bumpMap', PBR_TEXTURES.surfaceHeight)
        loadPlasterMap('roughnessMap', PBR_TEXTURES.roughness)
    }

    const oceanGeometry = new THREE.SphereGeometry(GLOBE_RADIUS, 192, 96)
    const oceanMaterial = new THREE.MeshStandardMaterial({
      color: OCEAN_COLOR,

      roughness: 1.0,
      metalness: 0,

      emissive: LAND_COLOR,
      emissiveIntensity: 0.008,

      bumpScale: OCEAN_PLASTER_BUMP_SCALE,

    })

    const oceanMesh = new THREE.Mesh(oceanGeometry, oceanMaterial)
    oceanMesh.receiveShadow = true
    oceanMesh.castShadow = false
    oceanMesh.renderOrder = 0
    oceanSystem.add(oceanMesh)

    /* One high-resolution sphere is shared by land, borders and rivers. */
    const landGeometry = new THREE.SphereGeometry(
      GLOBE_RADIUS + LAND_BASE_OFFSET,
      256,
      128,
    )

    /* A lower masked shell creates only a restrained warm fringe at coastlines. */
    const coastShadowGeometry = new THREE.SphereGeometry(
      GLOBE_RADIUS + LAND_BASE_OFFSET * 0.40,
      256,
      128,
    )

    const coastShadowMaterial = new THREE.MeshStandardMaterial({
      color: PALETTE.landSide,
      roughness: 1,
      metalness: 0,
      alphaMap: landMaskTexture,
      alphaTest: 0.02,
      transparent: true,
      opacity: 0.13,
      displacementMap: terrainTexture,
      displacementScale: TERRAIN_DISPLACEMENT_SCALE,
      displacementBias: 0,
      depthWrite: false,
    })

    const coastShadowMesh = new THREE.Mesh(
      coastShadowGeometry,
      coastShadowMaterial,
    )
    coastShadowMesh.renderOrder = 1
    landSystem.add(coastShadowMesh)

    const landMaterial = new THREE.MeshStandardMaterial({
      color: LAND_COLOR,

      roughness: 1.0,
      metalness: 0,

      alphaMap: landMaskTexture,
      alphaTest: 0.45,

      displacementMap: terrainTexture,
      displacementScale: TERRAIN_DISPLACEMENT_SCALE,
      displacementBias: 0,

      bumpScale: LAND_PLASTER_BUMP_SCALE,

      polygonOffset: true,
      polygonOffsetFactor: -1,
    })

    const landMesh = new THREE.Mesh(landGeometry, landMaterial)
    landMesh.castShadow = false
    landMesh.receiveShadow = true
    landMesh.renderOrder = 2
    landSystem.add(landMesh)
    landMaterial.color.multiplyScalar(1.06)
    oceanMaterial.color.multiplyScalar(1.06)
    loadPlasterTextures()

    const bordersMaterial = new THREE.MeshStandardMaterial({
      color: PALETTE.border,
      roughness: 1,
      metalness: 0,
      transparent: true,
      opacity: 0.9,
      alphaMap: bordersTexture,
      alphaTest: 0.02,
      displacementMap: terrainTexture,
      displacementScale: TERRAIN_DISPLACEMENT_SCALE,
      displacementBias: 0,
      depthWrite: false,
      polygonOffset: true,
      polygonOffsetFactor: -2,
    })

    const bordersMesh = new THREE.Mesh(landGeometry, bordersMaterial)
    bordersMesh.renderOrder = 3
    landSystem.add(bordersMesh)

    const riversMaterial = new THREE.MeshStandardMaterial({
      color: PALETTE.river,
      roughness: 1,
      metalness: 0,
      transparent: true,
      opacity: 0.95,
      alphaMap: riversTexture,
      alphaTest: 0.01,
      displacementMap: terrainTexture,
      displacementScale: TERRAIN_DISPLACEMENT_SCALE,
      displacementBias: 0,
      depthWrite: false,
      polygonOffset: true,
      polygonOffsetFactor: -3,
    })

    const riversMesh = new THREE.Mesh(landGeometry, riversMaterial)
    riversMesh.renderOrder = 4
    landSystem.add(riversMesh)

    /* Rotate the whole mapped globe so textures, markers and routes stay aligned. */
    globeSystem.rotation.y = GLOBE_TEXTURE_ROTATION_Y

    /* -90° longitude faces the initial +Z camera, so the Americas appear first. */
    function latLngToVector3(latitude, longitude, radius = GLOBE_RADIUS) {
      const phi = THREE.MathUtils.degToRad(90 - latitude)
      const theta = THREE.MathUtils.degToRad(longitude + 180)

      return new THREE.Vector3(
        -radius * Math.sin(phi) * Math.cos(theta),
        radius * Math.cos(phi),
        radius * Math.sin(phi) * Math.sin(theta),
      )
    }

    function makeGraticule() {
      const positions = []
      const radius = GLOBE_RADIUS + 0.004
      const add = (a, b) => positions.push(a.x, a.y, a.z, b.x, b.y, b.z)
      const ringSteps = 90
      const gridSpacing = 20

      for (let latitude = -60; latitude <= 60; latitude += gridSpacing) {
        for (let step = 0; step < ringSteps; step += 1) {
          const longitude = -180 + 360 * step / ringSteps
          const nextLongitude = -180 + 360 * ((step + 1) % ringSteps) / ringSteps
          add(
            latLngToVector3(latitude, longitude, radius),
            latLngToVector3(latitude, nextLongitude, radius),
          )
        }
      }

      // Each full meridian also draws its opposite longitude.
      for (let longitude = -180 + gridSpacing; longitude <= 0; longitude += gridSpacing) {
        const equator = latLngToVector3(0, longitude, radius)
        for (let step = 0; step < ringSteps; step += 1) {
          const angle = Math.PI * 2 * step / ringSteps
          const nextAngle = Math.PI * 2 * ((step + 1) % ringSteps) / ringSteps
          const point = new THREE.Vector3(
            equator.x * Math.cos(angle),
            radius * Math.sin(angle),
            equator.z * Math.cos(angle),
          )
          const nextPoint = new THREE.Vector3(
            equator.x * Math.cos(nextAngle),
            radius * Math.sin(nextAngle),
            equator.z * Math.cos(nextAngle),
          )
          add(point, nextPoint)
        }
      }

      const geometry = new THREE.BufferGeometry()
      geometry.setAttribute(
        'position',
        new THREE.Float32BufferAttribute(positions, 3),
      )

      return new THREE.LineSegments(
        geometry,
        new THREE.LineBasicMaterial({
          color: 0xd7c7b2,
          transparent: true,
          opacity: 0.18,
          depthWrite: false,
        }),
      )
    }

    oceanSystem.add(makeGraticule())

    // Backend-driven architectural building markers

    const markerRecords = new Map()
    const selectedMarkerIds = new Set()
    let tooltipSerial = 0
    const shouldWarnAboutBuildings = import.meta.env?.DEV === true

    const markerSurfaceRadius = GLOBE_RADIUS
      + LAND_BASE_OFFSET
      + TERRAIN_DISPLACEMENT_SCALE * 0.60
      + 0.030

    // Glow radii are relative to the current 3D core, not copied pixel sizes.
    const pinRadius = GLOBE_RADIUS * 0.0035 //0.0065 //0.0035
    const HALO_INNER_RADIUS_SCALE = 1.42
    const HALO_MIDDLE_RADIUS_SCALE = 2.55
    const HALO_OUTER_RADIUS_SCALE = 3.85
    const stemLength = GLOBE_RADIUS * 0.05
    const HOVER_STEM_EXTENSION = GLOBE_RADIUS * 0.055
    // Extend only the lower end into the displaced terrain. Depth testing hides
    // the buried section, so the visible stem meets hills and plains cleanly.
    const stemSurfaceInset = GLOBE_RADIUS * 0.045 

    const pinGeometry = new THREE.SphereGeometry(pinRadius, 18, 14)
    const stemGeometry = new THREE.CylinderGeometry(
      0.0023,
      0.0035,
      stemLength + stemSurfaceInset,
      7,
    )

    const markerVisualCache = new Map()
    const dimmedMarkerMaterials = new Map()

    // Reusable marker appearance. All three halo materials are shared per style;
    // the two new outer layers are intentionally much lighter than the inner one.
    function getMarkerVisual(style, selected) {
      const styleNumber = Number(style)
      const paletteKey = Number.isInteger(styleNumber)
        && Object.prototype.hasOwnProperty.call(STYLE_MARKER_PALETTE, styleNumber)
        ? styleNumber
        : 'default'

      if (!markerVisualCache.has(paletteKey)) {
        const colours = paletteKey === 'default'
          ? DEFAULT_STYLE_MARKER_PALETTE
          : STYLE_MARKER_PALETTE[paletteKey]

        function makeHaloMaterial(isSelected, layer) {
          const layerSettings = {
            inner: {
              colour: colours.haloInner,
              mode: 0,
              opacity: 1.25,
              selectedStrength: 1.18,
            },
            middle: {
              colour: colours.haloMiddle,
              mode: 1,
              opacity: 0.75,
              selectedStrength: 1.28,
            },
            outer: {
              colour: colours.haloOuter,
              mode: 2,
              opacity: 0.22,
              selectedStrength: 1.38,
            },
          }[layer]

          return new THREE.ShaderMaterial({
            uniforms: {
              haloColour: { value: new THREE.Color(layerSettings.colour) },
              markerOpacity: { value: 1 },
              layerMode: { value: layerSettings.mode },
              layerOpacity: { value: layerSettings.opacity },
              selectedStrength: {
                value: isSelected ? layerSettings.selectedStrength : 1.0,
              },
            },
            vertexShader: `
              varying vec3 vViewNormal;
              void main() {
                vViewNormal = normalize(normalMatrix * normal);
                gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0);
              }
            `,
            fragmentShader: `
              uniform vec3 haloColour;
              uniform float markerOpacity;
              uniform float layerMode;
              uniform float layerOpacity;
              uniform float selectedStrength;
              varying vec3 vViewNormal;

              float innerGradient(float d) {
                if (d < 0.30) return mix(0.70, 0.52, smoothstep(0.0, 0.30, d));
                if (d < 0.56) return mix(0.52, 0.28, smoothstep(0.30, 0.56, d));
                if (d < 0.76) return mix(0.28, 0.10, smoothstep(0.56, 0.76, d));
                return mix(0.10, 0.0, smoothstep(0.76, 1.0, d));
              }

              float middleGradient(float d) {
                if (d < 0.24) return mix(0.55, 0.42, smoothstep(0.0, 0.24, d));
                if (d < 0.48) return mix(0.42, 0.25, smoothstep(0.24, 0.48, d));
                if (d < 0.70) return mix(0.25, 0.10, smoothstep(0.48, 0.70, d));
                return mix(0.10, 0.0, smoothstep(0.70, 1.0, d));
              }

              float outerGradient(float d) {
                if (d < 0.20) return mix(0.35, 0.28, smoothstep(0.0, 0.20, d));
                if (d < 0.42) return mix(0.28, 0.18, smoothstep(0.20, 0.42, d));
                if (d < 0.62) return mix(0.18, 0.09, smoothstep(0.42, 0.62, d));
                if (d < 0.78) return mix(0.09, 0.03, smoothstep(0.62, 0.78, d));
                return mix(0.03, 0.0, smoothstep(0.78, 0.96, d));
              }

              void main() {
                // Projected distance from the spherical shell's visual centre.
                float d = length(vViewNormal.xy);
                if (d >= 1.0) discard;
                float gradient = layerMode < 0.5
                  ? innerGradient(d)
                  : (layerMode < 1.5 ? middleGradient(d) : outerGradient(d));
                float alpha = gradient * layerOpacity * selectedStrength;
                gl_FragColor = vec4(haloColour, min(alpha, 0.70) * markerOpacity);
                #include <colorspace_fragment>
              }
            `,
            transparent: true,
            // Render the rear surface of each shell. It sits behind the opaque
            // core, so the aura surrounds the silhouette without tinting it.
            side: THREE.BackSide,
            depthTest: true,
            depthWrite: false,
            toneMapped: false,
          })
        }

        const core = new THREE.ShaderMaterial({
          uniforms: {
            coreLightest: { value: new THREE.Color(colours.coreLightest) },
            markerOpacity: { value: 1 },
            coreLight: { value: new THREE.Color(colours.coreLight) },
            coreMid: { value: new THREE.Color(colours.coreMid) },
            coreDark: { value: new THREE.Color(colours.coreDark) },
            coreDeep: { value: new THREE.Color(colours.coreDeep) },
          },
          vertexShader: `
            varying vec3 vViewNormal;
            void main() {
              vViewNormal = normalize(normalMatrix * normal);
              gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0);
            }
          `,
          fragmentShader: `
            uniform vec3 coreLightest;
            uniform float markerOpacity;
            uniform vec3 coreLight;
            uniform vec3 coreMid;
            uniform vec3 coreDark;
            uniform vec3 coreDeep;
            varying vec3 vViewNormal;

            vec3 coreGradient(float t) {
              if (t < 0.10) {
                return mix(coreLightest, coreLight, smoothstep(0.0, 0.10, t));
              }
              if (t < 0.50) {
                return mix(coreLight, coreMid, smoothstep(0.10, 0.50, t));
              }
              if (t < 0.76) {
                return mix(coreMid, coreDark, smoothstep(0.50, 0.76, t));
              }
              return mix(coreDark, coreDeep, smoothstep(0.76, 1.0, t));
            }

            void main() {
              // CSS gradient centre: 32% 28%, converted to camera-facing space.
              vec2 faceUv = vViewNormal.xy * 0.5 + 0.5;
              float d = clamp(distance(faceUv, vec2(0.32, 0.72)) / 0.92, 0.0, 1.0);
              vec3 colour = coreGradient(d);
              float edge = pow(1.0 - max(vViewNormal.z, 0.0), 2.0);
              colour = mix(colour, coreDeep, edge * 0.16);
              gl_FragColor = vec4(colour, markerOpacity);
              #include <colorspace_fragment>
            }
          `,
          toneMapped: false,
        })
        const stem = new THREE.MeshStandardMaterial({
          color: colours.stem,
          roughness: 0.58,
          metalness: 0.16,
        })
        const normal = {
          core,
          stem,
          haloInner: makeHaloMaterial(false, 'inner'),
          haloMiddle: makeHaloMaterial(false, 'middle'),
          haloOuter: makeHaloMaterial(false, 'outer'),
        }
        const active = {
          core,
          stem,
          haloInner: makeHaloMaterial(true, 'inner'),
          haloMiddle: makeHaloMaterial(true, 'middle'),
          haloOuter: makeHaloMaterial(true, 'outer'),
        }
        markerVisualCache.set(paletteKey, { normal, active })
      }

      const visual = markerVisualCache.get(paletteKey)
      return selected ? visual.active : visual.normal
    }

    function getDimmedMarkerMaterial(material) {
      if (!dimmedMarkerMaterials.has(material)) {
        const dimmed = material.clone()
        dimmed.transparent = true
        dimmed.depthWrite = false
        if (dimmed.uniforms?.markerOpacity) {
          dimmed.uniforms.markerOpacity.value = 0.28
        } else {
          dimmed.opacity = 0.28
        }
        dimmedMarkerMaterials.set(material, dimmed)
      }

      return dimmedMarkerMaterials.get(material)
    }

    function applyMarkerVisual(record, style, selected) {
      const visual = getMarkerVisual(style, selected)
      const dimmed = Boolean(markerChooser.value)
      const core = dimmed ? getDimmedMarkerMaterial(visual.core) : visual.core
      if (record.visual === visual && record.pin.material === core) return

      record.pin.material = core
      record.pin.castShadow = !dimmed
      record.stem.material = dimmed ? getDimmedMarkerMaterial(visual.stem) : visual.stem
      record.haloInner.material = dimmed ? getDimmedMarkerMaterial(visual.haloInner) : visual.haloInner
      record.haloMiddle.material = dimmed ? getDimmedMarkerMaterial(visual.haloMiddle) : visual.haloMiddle
      record.haloOuter.material = dimmed ? getDimmedMarkerMaterial(visual.haloOuter) : visual.haloOuter
      record.visual = visual
    }

    const markerForward = new THREE.Vector3(0, 0, 1)

    function warnAboutBuilding(reason, building) {
      if (!shouldWarnAboutBuildings) return
      console.warn(
        `[VintageGlobe] Skipping building marker: ${reason}`,
        building,
      )
    }

    function normalizeBuildings(buildings) {
      const normalized = new Map()

      for (const building of Array.isArray(buildings) ? buildings : []) {
        const id = building?.id
        const validId = (typeof id === 'number' && Number.isFinite(id))
          || (typeof id === 'string' && id.trim().length > 0)
        const rawLatitude = building?.latitude
        // The backend currently also returns the legacy `longtitude` spelling.
        const rawLongitude = building?.longitude ?? building?.longtitude
        const validLatitudeType = typeof rawLatitude === 'number'
          || (typeof rawLatitude === 'string' && rawLatitude.trim().length > 0)
        const validLongitudeType = typeof rawLongitude === 'number'
          || (typeof rawLongitude === 'string' && rawLongitude.trim().length > 0)
        const latitude = Number(rawLatitude)
        const longitude = Number(rawLongitude)

        if (!validId) {
          warnAboutBuilding('id must be a finite number or non-empty string', building)
          continue
        }
        if (
          !validLatitudeType
          || !Number.isFinite(latitude)
          || latitude < -90
          || latitude > 90
        ) {
          warnAboutBuilding('latitude must be a finite value between -90 and 90', building)
          continue
        }
        if (
          !validLongitudeType
          || !Number.isFinite(longitude)
          || longitude < -180
          || longitude > 180
        ) {
          warnAboutBuilding('longitude must be a finite value between -180 and 180', building)
          continue
        }
        if (normalized.has(id)) {
          warnAboutBuilding(`duplicate id ${String(id)}`, building)
          continue
        }

        normalized.set(id, {
          ...building,
          id,
          latitude,
          longitude,
          name: typeof building.name === 'string' && building.name.trim()
            ? building.name
            : `Building ${String(id)}`,
        })
      }

      return normalized
    }

    function markerPhaseFromId(id) {
      let hash = 2166136261
      for (const character of String(id)) {
        hash = Math.imul(hash ^ character.charCodeAt(0), 16777619) >>> 0
      }
      return (hash % 1000) / 1000
    }

    function positionMarkerGroup(group, building) {
      const normal = latLngToVector3(
        building.latitude,
        building.longitude,
        1,
      ).normalize()

      group.position.copy(normal).multiplyScalar(markerSurfaceRadius)
      group.quaternion.setFromUnitVectors(markerForward, normal)
    }

    function createMarkerTooltip(building) {
      const tooltip = document.createElement('div')
      const tooltipName = document.createElement('strong')
      const tooltipYear = document.createElement('span')

      tooltip.id = `architecture-marker-tooltip-${++tooltipSerial}`
      tooltip.className = 'archival-marker-tooltip'
      tooltip.setAttribute('role', 'tooltip')
      tooltip.hidden = true
      tooltip.append(tooltipName, tooltipYear)
      document.body.appendChild(tooltip)

      updateMarkerTooltip({ tooltipName, tooltipYear }, building)
      return { tooltip, tooltipName, tooltipYear }
    }

    function updateMarkerTooltip(record, building) {
      record.tooltipName.textContent = building.name
      const hasYear = building.year !== null
        && building.year !== undefined
        && String(building.year).trim() !== ''
      record.tooltipYear.textContent = hasYear ? String(building.year) : 'Year unavailable'
    }

    function setMarkerHoverState(record, source, active) {
      record[source] = active
      if (!active && !record.hovered && !record.focused) {
        record.tooltip.hidden = true
      }
    }

    function createMarker(building) {
      const group = new THREE.Group()
      positionMarkerGroup(group, building)
      markerSystem.add(group)

      const selected = selectedMarkerIds.has(building.id)
      const visual = getMarkerVisual(building.style, selected)
      const pinOffset = stemLength + pinRadius * 0.72
      const halo = new THREE.Group()
      halo.position.z = pinOffset

      const haloOuter = new THREE.Mesh(pinGeometry, visual.haloOuter)
      haloOuter.scale.setScalar(HALO_OUTER_RADIUS_SCALE)
      haloOuter.renderOrder = 1
      halo.add(haloOuter)

      const haloMiddle = new THREE.Mesh(pinGeometry, visual.haloMiddle)
      haloMiddle.scale.setScalar(HALO_MIDDLE_RADIUS_SCALE)
      haloMiddle.renderOrder = 2
      halo.add(haloMiddle)

      const haloInner = new THREE.Mesh(pinGeometry, visual.haloInner)
      haloInner.scale.setScalar(HALO_INNER_RADIUS_SCALE)
      haloInner.renderOrder = 3
      halo.add(haloInner)
      group.add(halo)

      const stem = new THREE.Mesh(stemGeometry, visual.stem)
      stem.rotation.x = Math.PI / 2
      stem.position.z = (stemLength - stemSurfaceInset) * 0.5
      group.add(stem)

      const pin = new THREE.Mesh(pinGeometry, visual.core)
      pin.position.z = pinOffset
      pin.castShadow = true
      group.add(pin)

      const button = document.createElement('button')
      const tooltipParts = createMarkerTooltip(building)
      button.className = 'marker-button'
      button.type = 'button'
      button.setAttribute('aria-label', `Select ${building.name}`)
      button.setAttribute('aria-describedby', tooltipParts.tooltip.id)
      button.setAttribute('aria-pressed', String(selected))
      markerLayer.appendChild(button)

      const record = {
        building,
        group,
        halo,
        haloInner,
        haloMiddle,
        haloOuter,
        stem,
        pin,
        button,
        ...tooltipParts,
        visual,
        phase: markerPhaseFromId(building.id),
        selected,
        hovered: false,
        focused: false,
        hoverAmount: 0,
        pinOffset,
        stemBasePosition: (stemLength - stemSurfaceInset) * 0.5,
      }

      record.handleClick = () => selectMarker(building.id)
      record.handleFocus = () => setMarkerHoverState(record, 'focused', true)
      record.handleBlur = () => setMarkerHoverState(record, 'focused', false)

      button.addEventListener('click', record.handleClick)
      button.addEventListener('focus', record.handleFocus)
      button.addEventListener('blur', record.handleBlur)
      markerRecords.set(building.id, record)
    }

    function updateMarker(record, building) {
      if (
        record.building.latitude !== building.latitude
        || record.building.longitude !== building.longitude
      ) {
        positionMarkerGroup(record.group, building)
      }

      record.building = building
      record.button.setAttribute('aria-label', `Select ${building.name}`)
      updateMarkerTooltip(record, building)
      record.selected = selectedMarkerIds.has(building.id)
      record.button.setAttribute('aria-pressed', String(record.selected))
      applyMarkerVisual(record, building.style, record.selected)
    }

    function removeMarker(markerId) {
      const record = markerRecords.get(markerId)
      if (!record) return

      record.button.removeEventListener('click', record.handleClick)
      record.button.removeEventListener('focus', record.handleFocus)
      record.button.removeEventListener('blur', record.handleBlur)
      record.button.remove()
      record.tooltip.remove()
      markerSystem.remove(record.group)

      // Marker meshes use shared geometry and per-style cached materials.
      record.group.clear()
      markerRecords.delete(markerId)
    }

    function syncBuildingMarkers(buildings) {
      markerChooser.value = null
      const nextBuildings = normalizeBuildings(buildings)
      const removedSelectedBuildings = []

      for (const markerId of [...markerRecords.keys()]) {
        if (nextBuildings.has(markerId)) continue
        const record = markerRecords.get(markerId)
        if (record?.selected) removedSelectedBuildings.push(record.building)
        removeMarker(markerId)
      }

      nextBuildings.forEach((building, markerId) => {
        const record = markerRecords.get(markerId)
        if (record) updateMarker(record, building)
        else createMarker(building)
      })

      for (const building of removedSelectedBuildings) {
        selectedMarkerIds.delete(building.id)
        emit('building-deselect', building)
        emit('marker-select', null)
      }
      syncSelectedCards()
    }

    // This tracks only marker-relevant fields. It is not a deep watcher, and
    // keyed reconciliation prevents unchanged markers from being rebuilt.
    const stopBuildingsWatch = watch(
      () => JSON.stringify(
        (Array.isArray(props.buildings) ? props.buildings : []).map((building) => [
          building?.id,
          building?.latitude,
          building?.longitude,
          building?.longtitude,
          building?.name,
          building?.year,
          building?.style,
        ]),
      ),
      () => syncBuildingMarkers(props.buildings),
      { immediate: true },
    )

    function syncAutoRotationWithCards() {
      window.clearTimeout(autoRotateTimer)

      if (selectedMarkerIds.size > 0) {
        controls.autoRotate = false
        return
      }

      if (!reducedMotion && !controlsInteracting) {
        resumeAutoRotationLater()
      }
    }

    function syncSelectedCards() {
      // Keep each card's position while the selected marker list is synced.
      const existingCards = new Map(
        selectedCardBuildings.value.map((card) => [card.id, card]),
      )

      selectedCardBuildings.value = [...selectedMarkerIds]
        .map((id) => {
          const building = markerRecords.get(id)?.building
          if (!building) return null

          const card = existingCards.get(id) ?? pendingSmallCards.get(id) ?? {
            id,
            left: 0,
            top: 0,
            positioned: false,
          }
          pendingSmallCards.delete(id)
          card.building = building
          return card
        })
        .filter(Boolean)

      syncAutoRotationWithCards()
    }

    function selectMarker(markerId) {
     const record = markerRecords.get(markerId)
      if (!record) return

      selectedMarkerIds.add(markerId)

      record.selected = true
      // A click opens the card; suppress the hover tooltip for this selection.
      record.hovered = false
      record.focused = false
      record.tooltip.hidden = true
      record.button.setAttribute('aria-pressed', 'true')
      applyMarkerVisual(record, record.building.style, true)

      window.clearTimeout(autoRotateTimer)
      controls.autoRotate = false

      syncSelectedCards()

      emit('building-select', record.building)
      emit('marker-select', markerId)
    }

    function syncSelectedBuildingIds(ids) {
      const controlledIds = new Set(Array.isArray(ids) ? ids : [])
      for (const id of pendingSmallCards.keys()) {
        if (!controlledIds.has(id)) pendingSmallCards.delete(id)
      }
      selectedMarkerIds.clear()
      controlledIds.forEach((id) => selectedMarkerIds.add(id))

      markerRecords.forEach((record, markerId) => {
        record.selected = selectedMarkerIds.has(markerId)
        record.button.setAttribute('aria-pressed', String(record.selected))
        applyMarkerVisual(record, record.building.style, record.selected)
      })
      syncSelectedCards()
    }

    const stopSelectedBuildingsWatch = watch(
      () => JSON.stringify(Array.isArray(props.selectedBuildingIds)
        ? props.selectedBuildingIds
        : []),
      () => syncSelectedBuildingIds(props.selectedBuildingIds),
    )

    syncSelectedBuildingIds(
      props.selectedBuildingIds.length
        ? props.selectedBuildingIds
        : [...pendingSmallCards.keys()],
    )

    // The backend currently provides no building relationship data, so the
    // city-to-city route layer intentionally remains empty. Decorative orbit
    // rings below are independent and continue to render normally.

    /* ------------------------------------------------------------------
       Independent decorative astrolabe orbits
       ------------------------------------------------------------------ */

    // a/b and offset are multiples of GLOBE_RADIUS. Every track is a closed ring;
    // their different proportions, poses, strokes and nodes keep the system irregular.
    const orbitConfigurations = [
      { id: 'archive-west', tier: 'faint', a: 1.85, b: 1.35, rx: -0.22, ry: 0.08, rz: 0.10, offset: [-0.03, 0.02, -0.02], dashed: true, dash: 0.04, gap: 0.08, speed: 0.0012, width: 0.90, opacity: 0.90 },
      { id: 'archive-meridian', tier: 'faint',state: 'timeline', a: 1.34, b: 1.16, rx: -0.85, ry: 1.08, rz: 0.80, offset: [0.02, 0.03, -0.02], dashed: true, dash: 0.065, gap: 0.095, speed: 0, width: 1.0, opacity: 1.0 },
      { id: 'equator-main', tier: 'normal', state: 'timeline',a: 1.87, b: 1.15, rx: -0.34, ry: 0.12, rz: 0.18, offset: [-0.03, 0.02, -0.01], dashed: true, speed: 0.0024, width: 1.0, opacity: 1.0, nodes: [{ t: 0.51, speed: 0, size: 0.0055 }] },
      { id: 'survey-oblique', tier: 'normal', state: 'timeline',a: 1.52, b: 1.20, rx: 0.92, ry: -0.55, rz: -0.63, offset: [0.03, 0.02, -0.02], speed: -0.0031, width: 1.12, opacity: 1.12, deep: true, nodes: [{ t: 0.24, speed: 0.016, size: 0.0065 }] },
     { id: 'polar-oblique', tier: 'normal', a: 1.42, b: 1.18, rx: -1.02, ry: 0.68, rz: 0.73, offset: [-0.02, 0.03, -0.02], dash: 0.055, gap: 0.07, speed: 0.0020, width: 0.90, opacity: 0.86 },
      { id: 'southern-track', tier: 'normal', state: 'timeline',a: 1.65, b: 1.18, rx: 0.56, ry: 0.92, rz: -0.46, offset: [0.02, -0.03, 0.01], speed: -0.0027, width: 1.18, opacity: 1.20, nodes: [{ t: 0.62, speed: 0, size: 0.0045 }] },
      { id: 'northern-ring', tier: 'normal', a: 1.26, b: 1.35, rx: -0.66, ry: -0.75, rz: 0.48, offset: [0.02, 0.03, -0.02], dashed: true, dash: 0.03, gap: 0.05, speed: 0.0017, width: 0.95, opacity: 0.92 },

      { id: 'timeline-focus', tier: 'active', a: 1.66, b: 1.1, rx: 0.28, ry: -0.18, rz: -0.24, offset: [-0.03, 0.01, 0.02], dashed: true, speed: -0.0016, opacity: 0.7, nodes: [{ t: 0.72, speed: 0.012, size: 0.0075 }] },
    ]

    const orbitRecords = []
    const orbitLineMaterials = new Set()
    const orbitDotGeometry = new THREE.SphereGeometry(1, 12, 8)
    const orbitHaloGeometry = new THREE.RingGeometry(1.45, 1.70, 32)

    const orbitDotMaterial = new THREE.MeshBasicMaterial({
      color: ORBIT_COLORS.active,
      transparent: true,
      opacity: ORBIT_VISUALS.nodeOpacity,
      depthTest: true,
      depthWrite: false,
    })
    const orbitActiveDotMaterial = new THREE.MeshBasicMaterial({
      color: 0xf3e6ce,
      transparent: true,
      opacity: 0.78,
      depthTest: true,
      depthWrite: false,
    })
    const orbitHaloMaterial = new THREE.MeshBasicMaterial({
      color: ORBIT_COLORS.active,
      transparent: true,
      opacity: 0.14,
      side: THREE.DoubleSide,
      depthTest: true,
      depthWrite: false,
    })

    // Reuse the caller's vector both during construction and animation.
    function orbitPoint(config, angle, target) {
      return target.set(
        Math.cos(angle) * config.a * GLOBE_RADIUS,
        Math.sin(angle) * config.b * GLOBE_RADIUS,
        0,
      )
    }

    function createOrbit(config) {
      const group = new THREE.Group()
      group.name = config.id
      group.rotation.set(config.rx, config.ry, config.rz)
      group.position.set(...config.offset).multiplyScalar(GLOBE_RADIUS)

      const totalAngle = Math.PI * 2
      const segments = 300
      const positions = []
      const point = new THREE.Vector3()
      for (let step = 0; step < segments; step += 1) {
        orbitPoint(config, totalAngle * step / segments, point)
        positions.push(point.x, point.y, point.z)
      }
      // Reuse the exact first vertex so even wide/dashed lines close without a seam.
      positions.push(positions[0], positions[1], positions[2])

      const isActive = config.tier === 'active'
      const baseWidth = isActive
        ? Math.max(2.0, ORBIT_VISUALS.strongWidth)
        : ORBIT_VISUALS[config.tier + 'Width'] * config.width
      const baseOpacity = isActive
        ? ORBIT_VISUALS.activeOpacity * 0.82
        : ORBIT_VISUALS[config.tier + 'Opacity'] * config.opacity

      const geometry = new LineGeometry()
      geometry.setPositions(positions)
      const material = new LineMaterial({
        color: config.deep ? ORBIT_COLORS.deep : ORBIT_COLORS[config.tier],
        linewidth: baseWidth,
        worldUnits: false,
        transparent: true,
        opacity: baseOpacity,
        depthTest: !config.foreground,
        depthWrite: false,
        dashed: Boolean(config.dashed),
        dashSize: config.dash ?? 0.045,
        gapSize: config.gap ?? 0.065,
        dashScale: 1,
        alphaToCoverage: false,
      })
      material.resolution.set(
        Math.max(1, globeShell.clientWidth),
        Math.max(1, globeShell.clientHeight),
      )
      orbitLineMaterials.add(material)

      const line = new Line2(geometry, material)
      line.name = config.id + '-line'
      line.computeLineDistances()
      line.renderOrder = config.foreground ? 8 : 5
      line.frustumCulled = false
      group.add(line)

      const dots = []
      for (const node of config.nodes ?? []) {
        // Unit geometry is shared; scale sets each node's radius.
        const dot = new THREE.Mesh(
          orbitDotGeometry,
          isActive ? orbitActiveDotMaterial : orbitDotMaterial,
        )
        dot.scale.setScalar(GLOBE_RADIUS * node.size)
        dot.renderOrder = 6
        orbitPoint(config, totalAngle * node.t, dot.position)
        group.add(dot)

        if (isActive) {
          const halo = new THREE.Mesh(orbitHaloGeometry, orbitHaloMaterial)
          halo.renderOrder = 6
          dot.add(halo)
        }

        dots.push({
          mesh: dot,
          speed: node.speed,
          phase: node.t * Math.PI * 2,
        })
      }

      orbitSystem.add(group)
      orbitRecords.push({
        group, config, material, dots, totalAngle,
        baseWidth, baseOpacity,
        targetWidth: baseWidth,
        targetOpacity: baseOpacity,
        drift: 0,
        stateOffset: new THREE.Vector3(),
        targetOffset: new THREE.Vector3(),
      })
    }
    orbitConfigurations.forEach(createOrbit)

    // State changes adjust existing rings, without rebuilding their geometry.
    function syncOrbitState() {
      const hasRange = Number.isFinite(props.startYear)
        && Number.isFinite(props.endYear)
      const minYear = Number.isFinite(props.minYear) ? props.minYear : 1100
      const maxYear = Number.isFinite(props.maxYear)
        ? props.maxYear
        : new Date().getFullYear()
      const yearSpan = Math.max(1, maxYear - minYear)
      const centre = hasRange
        ? THREE.MathUtils.clamp(((props.startYear + props.endYear) / 2 - minYear) / yearSpan, 0, 1)
        : 0.5
      const span = hasRange
        ? THREE.MathUtils.clamp(Math.abs(props.endYear - props.startYear) / yearSpan, 0, 1)
        : 1

      // Sorted IDs make a multi-selection's pose independent of click order.
      const styleIds = [...new Set(props.selectedStyleIds
        .filter((id) => typeof id === 'string' || typeof id === 'number')
        .map(String))].sort()
      let styleHash = 2166136261
      for (const character of styleIds.join('|')) {
        styleHash = Math.imul(styleHash ^ character.charCodeAt(0), 16777619) >>> 0
      }
      const stylePosition = (styleHash % 1009) / 1008

      for (const record of orbitRecords) {
        if (!record.config.state) continue
        const selected = record.config.state === 'timeline' ? hasRange : styleIds.length > 0
        record.targetWidth = selected ? ORBIT_VISUALS.activeWidth : record.baseWidth
        record.targetOpacity = selected ? ORBIT_VISUALS.activeOpacity : record.baseOpacity
        if (record.config.state === 'timeline') {
          record.targetOffset.set(
            (1 - span) * 0.18,
            (centre - 0.5) * 0.30,
            (centre - 0.5) * 0.24,
          )
        } else {
          record.targetOffset.set(
            selected ? (stylePosition - 0.5) * 0.24 : 0,
            selected ? (Math.min(styleIds.length, 8) / 8 - 0.5) * 0.20 : 0,
            selected ? (stylePosition - 0.5) * 0.28 : 0,
          )
        }
      }
      // Initial mount and reduced-motion state changes are applied immediately.
      if (reducedMotion) updateOrbits(0)
    }

    const stopOrbitStateWatch = watch(
      () => [
        props.startYear, props.endYear, props.minYear, props.maxYear,
        ...props.selectedStyleIds,
      ],
      syncOrbitState,
      { immediate: true },
    )

    /* ------------------------------------------------------------------
       Picking, animation and responsive framing
       ------------------------------------------------------------------ */

    const markerStage = canvasHost.parentElement
    const markerEvents = new AbortController()
    const { signal } = markerEvents
    const countryHover = createCountryHover({
        canvas: renderer.domElement,
        camera,
        land: landMesh,
        radius: GLOBE_RADIUS + LAND_BASE_OFFSET,
        signal,
        onName: (name) => { hoveredCountryName.value = name },
    })
    let pointerStart = null
    let hoveredMarker = null

    let floatingRing = null
    let floatingPins = []
    let floatingGoldRing = null
    let floatingStem = null
    let ringElapsed = 0
    const ringProjection = new THREE.Vector3()
    const movingRingCenter = new THREE.Vector3()

    watch(markerChooser, (chooser) => {
        if (chooser) {
            window.clearTimeout(autoRotateTimer)
            controls.autoRotate = false
        } else {
            clearFloatingRing()
            syncAutoRotationWithCards()
        }

        for (const record of markerRecords.values()) {
            applyMarkerVisual(record, record.building.style, record.selected)
        }
    }, { flush: 'sync' })

    function markersNearPointer(event) {
        const radius = event.pointerType === 'touch' ? 23 : 18
        const candidates = []

        for (const record of markerRecords.values()) {
            if (record.button.hidden || !record.screenPosition) continue

            const { x, y } = record.screenPosition
            const distance = Math.hypot(event.clientX - x, event.clientY - y)

            if (distance <= radius) {
                candidates.push({ record, distance })
            }
        }

        return candidates.sort((a, b) => a.distance - b.distance)
    }

    function setHoveredMarker(record) {
        if (record === hoveredMarker) return

        if (hoveredMarker) {
            setMarkerHoverState(hoveredMarker, 'hovered', false)
        }
        hoveredMarker = record

        if (record) {
            setMarkerHoverState(record, 'hovered', true)
            window.clearTimeout(autoRotateTimer)
            controls.autoRotate = false
        } else if (!controlsInteracting) {
            resumeAutoRotationLater()
        }
    }

    function pointerMoved(event) {
        return Math.hypot(
            event.clientX - pointerStart.x,
            event.clientY - pointerStart.y,
        ) > 5
    }

    function onMarkerPointerDown(event) {
        countryHover.clear()
        pointerStart = event.isPrimary && event.button === 0
            ? { id: event.pointerId, x: event.clientX, y: event.clientY }
            : null
    }

    function positionCountryLabel(event) {
        const { left, top, width } = markerStage.getBoundingClientRect()
        const x = event.clientX - left
        const y = event.clientY - top
        const placeLeft = x > width / 2
        const placeBelow = y < 72
        countryLabelStyle.value = {
            left: `${x + (placeLeft ? -12 : 12)}px`,
            top: `${y + (placeBelow ? 12 : -9)}px`,
            transform: `translate(${placeLeft ? '-100%' : '0'}, ${placeBelow ? '0' : '-100%'})`,
        }
    }

    function onMarkerPointerMove(event) {
        countryHover.move(event)
        if (event.pointerType !== 'touch' && !event.buttons && !markerChooser.value) {
            positionCountryLabel(event)
        }
        if (pointerStart?.id === event.pointerId && pointerMoved(event)) {
            pointerStart = null
        }

        if (event.pointerType === 'touch' || event.buttons || markerChooser.value) {
            setHoveredMarker(null)
            return
        }

        const nearest = markersNearPointer(event)[0]
        const current = hoveredMarker

        if (
            current?.screenPosition &&
            !current.button.hidden &&
            markerRecords.get(current.building.id) === current
        ) {
            const { x, y } = current.screenPosition
            const currentDistance = Math.hypot(event.clientX - x, event.clientY - y)

            if (
                currentDistance <= 22 &&
                (!nearest ||
                    nearest.record === current ||
                    nearest.distance + 5 >= currentDistance)
            ) {
                return
            }
        }

        setHoveredMarker(nearest?.record ?? null)
    }

    function createFloatingRing(records, first) {
        const bounds = renderer.domElement.getBoundingClientRect()
        const worldUnitsPerPixel = (camera.top - camera.bottom) / (bounds.height * camera.zoom)
        const viewRight = new THREE.Vector3(1, 0, 0).applyQuaternion(camera.quaternion)
        const viewUp = new THREE.Vector3(0, 1, 0).applyQuaternion(camera.quaternion)
        const viewFront = camera.getWorldDirection(new THREE.Vector3()).negate()

        const stem = first.stem.clone()
        stem.material = first.visual.stem
        first.stem.getWorldQuaternion(stem.quaternion)
        first.stem.getWorldScale(stem.scale)
        stem.scale.x *= 2
        stem.scale.y *= 1.3
        stem.scale.z *= 2

        const geometryLength = stemLength + stemSurfaceInset
        const startLength = geometryLength * stem.scale.y
        const length = (geometryLength + HOVER_STEM_EXTENSION) * stem.scale.y / first.stem.scale.y
        const direction = new THREE.Vector3(0, 1, 0).applyQuaternion(stem.quaternion)
        const origin = first.stem.localToWorld(new THREE.Vector3(0, -geometryLength / 2, 0))
        const tip = origin.clone().addScaledVector(direction, length)

        // Start with the globe's local tangent plane. Tilt it toward the camera
        // at the limb, and keep a visible tilt when looking straight down the stem.
        const planeNormal = direction.clone()
        const facing = direction.dot(viewFront)
        const tilt = THREE.MathUtils.clamp(facing, 0.64, 0.86)
        if (tilt !== facing) {
            planeNormal.addScaledVector(viewFront, -facing)
            if (planeNormal.lengthSq() < 1e-8) planeNormal.copy(viewUp)
            planeNormal.normalize().multiplyScalar(Math.sqrt(1 - tilt ** 2))
                .addScaledVector(viewFront, tilt)
        }
        const ringRight = viewUp.clone().cross(planeNormal).normalize()
        const ringUp = planeNormal.clone().cross(ringRight)

        const left = Math.max(bounds.left, 0)
        const right = Math.min(bounds.right, window.innerWidth)
        const top = Math.max(bounds.top, 0)
        const bottom = Math.min(bounds.bottom, window.innerHeight)
        const visibleSize = Math.min(right - left, bottom - top)
        const radiusPx = Math.min(26 + records.length * 4, Math.max(16, visibleSize * 0.20))
        const radius = radiusPx * worldUnitsPerPixel
        function offsetAtAngle(angle) {
            return ringRight.clone().multiplyScalar(radius * Math.cos(angle))
                .addScaledVector(ringUp, radius * Math.sin(angle))
        }
        const vertexOffsets = records.map((_, index) => (
            offsetAtAngle(index * (Math.PI * 2 / records.length))
        ))
        const ringSegments = 96
        const ringPoints = Array.from({ length: ringSegments }, (_, index) => (
            offsetAtAngle(index * (Math.PI * 2 / ringSegments))
        ))

        const center = tip.clone().addScaledVector(direction, 12 * worldUnitsPerPixel)
        const projectedCenter = center.clone().project(camera)
        const centerX = bounds.left + (projectedCenter.x + 1) * bounds.width / 2
        const centerY = bounds.top + (1 - projectedCenter.y) * bounds.height / 2
        const marginX = Math.min(radiusPx + 20, Math.max(0, (right - left) / 2))
        const marginY = Math.min(radiusPx + 20, Math.max(0, (bottom - top) / 2))
        center.addScaledVector(viewRight,
            (THREE.MathUtils.clamp(centerX, left + marginX, right - marginX) - centerX) * worldUnitsPerPixel,
        )
        center.addScaledVector(viewUp,
            (centerY - THREE.MathUtils.clamp(centerY, top + marginY, bottom - marginY)) * worldUnitsPerPixel,
        )

        const clearance = GLOBE_RADIUS + LAND_BASE_OFFSET + TERRAIN_DISPLACEMENT_SCALE
            + 8 * worldUnitsPerPixel
        let frontShift = 0
        for (const offset of [new THREE.Vector3(), ...vertexOffsets, ...ringPoints]) {
            const point = center.clone().add(offset)
            const depth = point.dot(viewFront)
            const lateralSquared = Math.max(0, point.lengthSq() - depth ** 2)
            if (lateralSquared < clearance ** 2) {
                frontShift = Math.max(frontShift, Math.sqrt(clearance ** 2 - lateralSquared) - depth)
            }
        }
        center.addScaledVector(viewFront, frontShift)

        floatingRing = new THREE.Group()
        scene.add(floatingRing)
        floatingRing.add(stem)
        ringElapsed = 0
        floatingStem = { stem, origin, direction, length, startLength, geometryLength, tip, center }

        const gold = new THREE.Color('#bd954f')
        const ringThicknessPx = 1.75
        const tubeRadius = (ringThicknessPx / 2) * worldUnitsPerPixel

        const ringCurve = new THREE.CatmullRomCurve3(ringPoints, true)
        const ringGeometry = new THREE.TubeGeometry(
            ringCurve, ringSegments, tubeRadius, 8, true,
        )

        const positions = ringGeometry.getAttribute('position')
        const ringColors = new Float32Array(positions.count * 4)
        const depthExtent = radius * Math.hypot(
            ringRight.dot(viewFront), ringUp.dot(viewFront),
        )
        const point = new THREE.Vector3()

        for (let i = 0; i < positions.count; i++) {
            point.fromBufferAttribute(positions, i)
            const frontness = THREE.MathUtils.clamp(
                (1 + point.dot(viewFront) / depthExtent) / 2, 0, 1,
            )
            const alpha = THREE.MathUtils.lerp(0.50, 0.90, frontness)
            ringColors.set([gold.r, gold.g, gold.b, alpha], i * 4)
        }

        ringGeometry.setAttribute('color', new THREE.BufferAttribute(ringColors, 4))
        floatingGoldRing = new THREE.Mesh(ringGeometry, new THREE.MeshBasicMaterial({
            vertexColors: true,
            transparent: true,
            opacity: 0,
            depthWrite: false,
            toneMapped: false,
        }))
        floatingGoldRing.position.copy(tip)
        floatingGoldRing.scale.setScalar(0)
        floatingRing.add(floatingGoldRing)

        const hitSize = Math.min(32, 2 * radiusPx * Math.sin(Math.PI / records.length) * 0.62)
        const labelGap = Math.max(16, hitSize / 2 + 6)
        floatingPins = records.map((record, index) => {
            const mesh = new THREE.Group()
            const core = record.pin.clone()
            const halo = record.halo.clone(true)

            core.position.set(0, 0, 0)
            core.scale.setScalar(1)
            core.castShadow = false
            halo.position.set(0, 0, 0)
            halo.scale.setScalar(1)

            mesh.add(halo, core)
            const start = record.pin.getWorldPosition(new THREE.Vector3())
            const baseScale = record.group.getWorldScale(new THREE.Vector3()).x
            const expandedScale = THREE.MathUtils.clamp(
                baseScale * 1.35, 3.5 * worldUnitsPerPixel / pinRadius, 6 * worldUnitsPerPixel / pinRadius,
            ) * 1.3
            mesh.scale.setScalar(baseScale)
            mesh.position.copy(start)
            floatingRing.add(mesh)

            record.group.visible = false
            record.button.disabled = true
            record.tooltip.hidden = true
            return { record, mesh, start, offset: vertexOffsets[index], baseScale, expandedScale }
        })

        return {
            ready: false,
            options: records.map(({ building, screenPosition }) => ({
                building,
                x: screenPosition.x,
                y: screenPosition.y,
                hitSize,
                labelGap,
                labelY: screenPosition.y,
                labelWidth: 0,
                labelOnLeft: false,
            })),
        }
    }

    function clearFloatingRing() {
        for (const { record } of floatingPins) {
            record.group.visible = true
        }

        floatingPins = []
        floatingStem = null
        if (floatingGoldRing) {
            floatingGoldRing.geometry.dispose()
            floatingGoldRing.material.dispose()
            floatingGoldRing = null
        }
        floatingRing?.removeFromParent()
        floatingRing = null
    }

    function updateFloatingLabels(options, bounds, centerX) {
        const leftSide = []
        const rightSide = []
        for (const option of options) {
            const leftSpace = option.x - option.labelGap - 8
            const rightSpace = window.innerWidth - option.x - option.labelGap - 8
            option.labelOnLeft = option.x <= centerX ? leftSpace >= 54 : rightSpace < 54
            option.labelWidth = Math.min(155, option.labelOnLeft ? leftSpace : rightSpace)
            const side = option.labelOnLeft ? leftSide : rightSide
            side.push(option)
        }

        const top = Math.max(14, bounds.top + 14)
        const bottom = Math.max(top, Math.min(window.innerHeight, bounds.bottom) - 14)
        for (const side of [leftSide, rightSide]) {
            side.sort((a, b) => a.y - b.y)
            const gap = Math.min(25, (bottom - top) / Math.max(1, side.length - 1))
            let nextY = top
            side.forEach((option, index) => {
                const lastY = bottom - gap * (side.length - 1 - index)
                option.labelY = THREE.MathUtils.clamp(option.y, nextY, lastY)
                nextY = option.labelY + gap
            })
        }
    }

    function updateFloatingRing(delta) {
        const chooser = markerChooser.value
        if (!chooser || !floatingRing) return
        const bounds = renderer.domElement.getBoundingClientRect()
        const { stem, origin, direction, length, startLength, geometryLength, tip, center } = floatingStem
        if (!chooser.ready) {
            ringElapsed += delta
            const time = reducedMotion ? 1 : Math.min(1, ringElapsed / 0.32)
            const lift = THREE.MathUtils.smoothstep(time, 0, 0.55)
            const spread = THREE.MathUtils.smoothstep(time, 0.35, 1)
            const currentLength = THREE.MathUtils.lerp(startLength, length, lift)
            stem.scale.y = currentLength / geometryLength
            stem.position.copy(origin).addScaledVector(direction, currentLength / 2)
            movingRingCenter.lerpVectors(tip, center, spread)

            floatingGoldRing.position.copy(movingRingCenter)
            floatingGoldRing.scale.setScalar(spread)
            floatingGoldRing.material.opacity = spread
            floatingPins.forEach(({ mesh, start, offset, baseScale, expandedScale }) => {
                mesh.scale.setScalar(THREE.MathUtils.lerp(baseScale, expandedScale, spread))
                mesh.position.lerpVectors(start, movingRingCenter, lift).addScaledVector(offset, spread)
            })
        }

        floatingPins.forEach(({ mesh }, index) => {
            ringProjection.copy(mesh.position).project(camera)
            const option = chooser.options[index]
            option.x = bounds.left + (ringProjection.x + 1) * bounds.width / 2
            option.y = bounds.top + (1 - ringProjection.y) * bounds.height / 2
        })

        if (!reducedMotion && ringElapsed < 0.32) return

        ringProjection.copy(center).project(camera)
        const centerX = bounds.left + (ringProjection.x + 1) * bounds.width / 2
        updateFloatingLabels(chooser.options, bounds, centerX)

        if (!chooser.ready) {
            ringElapsed = 0.32
            chooser.ready = true
            nextTick(() => {
                if (markerChooser.value === chooser) {
                    markerChooserRef.value?.querySelector('.marker-fan__dot')?.focus()
                }
            })
        }
    }

    function onMarkerPointerUp(event) {
        if (pointerStart?.id !== event.pointerId) return

        const moved = pointerMoved(event)
        pointerStart = null
        if (moved) return

        const nearest = markersNearPointer(event)
        if (!nearest.length) return

        const first = nearest[0].record
        const nearby = nearest.filter(({ record }) => Math.hypot(
            record.screenPosition.x - first.screenPosition.x,
            record.screenPosition.y - first.screenPosition.y,
        ) <= 7)

        if (nearby.length === 1) {
            selectMarker(first.building.id)
            return
        }

        setHoveredMarker(null)

        markerChooser.value = createFloatingRing(
            nearby.map(({ record }) => record),
            first,
        )
    }

    markerStage.addEventListener('pointerdown', onMarkerPointerDown, { signal })
    markerStage.addEventListener('pointermove', onMarkerPointerMove, { signal })
    markerStage.addEventListener('pointerup', onMarkerPointerUp, { signal })
    markerStage.addEventListener('pointerleave', () => {
        setHoveredMarker(null)
        countryHover.clear()
    }, { signal })
    markerStage.addEventListener('pointercancel', () => {
        pointerStart = null
        setHoveredMarker(null)
        countryHover.clear()
    }, { signal })

    document.addEventListener('pointerdown', (event) => {
        if (!markerChooserRef.value?.contains(event.target)) {
            markerChooser.value = null
        }
    }, { capture: true, signal })

    chooseMarkerFromList = selectMarker

    function pauseAutoRotation() {
      controlsInteracting = true
      window.clearTimeout(autoRotateTimer)
      controls.autoRotate = false
    }

    function resumeAutoRotationLater() {
      controlsInteracting = false
      window.clearTimeout(autoRotateTimer)
      if (markerChooser.value || reducedMotion || selectedMarkerIds.size > 0) return
      autoRotateTimer = window.setTimeout(() => {
        if (
          !reducedMotion &&
          !controlsInteracting &&
          !markerChooser.value &&
          selectedMarkerIds.size === 0
        ) {
          controls.autoRotate = true
        }
      }, AUTO_ROTATE_RESUME_DELAY)
    }

    const zoomSurface = canvasHost.parentElement
    let wheelZoomTarget = null

    function onGlobeWheel(event) {
      markerChooser.value = null
      event.preventDefault()
      event.stopPropagation()

      if (!controls.enabled || !controls.enableZoom || controlsInteracting) return

      const deltaMode = event.deltaMode
      const unit = deltaMode === 1 ? 16 : deltaMode === 2 ? 100 : 1
      const step = THREE.MathUtils.clamp(event.deltaY * unit, -100, 100)
      if (!step) return

      const speed = event.ctrlKey ? 0.004 : 0.0015
      const current = wheelZoomTarget ?? camera.zoom

      wheelZoomTarget = THREE.MathUtils.clamp(
          current * Math.exp(-step * speed),
          controls.minZoom,
          controls.maxZoom,
      )

      pauseAutoRotation()
      resumeAutoRotationLater()
    }

    function updateWheelZoom(delta) {
        if (wheelZoomTarget === null) return

        const nextZoom = reducedMotion
            ? wheelZoomTarget
            : THREE.MathUtils.damp(camera.zoom, wheelZoomTarget, 18, delta)

        const finished = Math.abs(nextZoom - wheelZoomTarget) < 0.001
        camera.zoom = finished ? wheelZoomTarget : nextZoom
        camera.updateProjectionMatrix()

        if (finished) wheelZoomTarget = null
    }

    function onControlsStart() {
        wheelZoomTarget = null
        pauseAutoRotation()
    }

    zoomSurface.addEventListener('wheel', onGlobeWheel, {
        capture: true,
        passive: false,
    })

    controls.addEventListener('start', onControlsStart)
    controls.addEventListener('end', resumeAutoRotationLater)

    function onMotionPreferenceChange(event) {
      reducedMotion = event.matches
      window.clearTimeout(autoRotateTimer)
      controls.autoRotate = false
      if (!reducedMotion && !controlsInteracting) resumeAutoRotationLater()
      syncOrbitState()
    }
    motionPreference.addEventListener('change', onMotionPreferenceChange)

    const projected = new THREE.Vector3()
    const cameraWorld = new THREE.Vector3()
    const markerWorld = new THREE.Vector3()
    const normalWorld = new THREE.Vector3()
    const toCamera = new THREE.Vector3()

    function positionMarkerTooltip(record, screenX, screenY) {
      const visible = !record.selected
        && (record.hovered || record.focused)
        && !record.button.hidden
      record.tooltip.hidden = !visible
      if (!visible) return

      const viewportPadding = 10
      const markerGap = 14
      const tooltipWidth = record.tooltip.offsetWidth
      const tooltipHeight = record.tooltip.offsetHeight
      let left = screenX + markerGap
      let top = screenY - tooltipHeight - markerGap

      if (left + tooltipWidth > window.innerWidth - viewportPadding) {
        left = screenX - tooltipWidth - markerGap
      }
      if (top < viewportPadding) top = screenY + markerGap

      record.tooltip.style.left = `${THREE.MathUtils.clamp(
        left,
        viewportPadding,
        Math.max(viewportPadding, window.innerWidth - tooltipWidth - viewportPadding),
      )}px`
      record.tooltip.style.top = `${THREE.MathUtils.clamp(
        top,
        viewportPadding,
        Math.max(viewportPadding, window.innerHeight - tooltipHeight - viewportPadding),
      )}px`
    }

    function positionSelectedCard(record, screenX, screenY) {
      const card = selectedCardBuildings.value.find(
        (item) => item.id === record.building.id,
      )

      if (!card || card.manuallyPositioned) return

      const cardWidth = 180
      const cardHeight = 90
      const markerGap = 18
      const viewportPadding = 10

      let left = screenX + markerGap
      let top = screenY - cardHeight / 2

      if (left + cardWidth > window.innerWidth - viewportPadding) {
        left = screenX - cardWidth - markerGap
      }

      left = THREE.MathUtils.clamp(
        left,
        viewportPadding,
        window.innerWidth - cardWidth - viewportPadding,
      )

      top = THREE.MathUtils.clamp(
        top,
        viewportPadding,
        window.innerHeight - cardHeight - viewportPadding,
      )

      const nextLeft = Math.round(left)
      const nextTop = Math.round(top)
      if (card.left !== nextLeft) card.left = nextLeft
      if (card.top !== nextTop) card.top = nextTop
      if (!card.positioned) card.positioned = true
    }

    function updateMarkerButtons() {
      const width = globeShell.clientWidth
      const height = globeShell.clientHeight
      const shellRect = globeShell.getBoundingClientRect()
      camera.getWorldPosition(cameraWorld)

      markerRecords.forEach((record) => {
        record.pin.getWorldPosition(projected)
        record.group.getWorldPosition(markerWorld)

        normalWorld.copy(markerWorld).normalize()
        toCamera.copy(cameraWorld).sub(projected).normalize()

        const facesCamera = normalWorld.dot(toCamera) > 0.025
        projected.project(camera)

        const onScreen = projected.z > -1 && projected.z < 1
          && Math.abs(projected.x) < 1.04 && Math.abs(projected.y) < 1.04

        record.button.hidden = !(record.group.visible && facesCamera && onScreen)
        record.button.disabled = record.button.hidden

        if (record.button.hidden) {
          record.hovered = false
          record.tooltip.hidden = true
          return
        }

        const localX = (projected.x * 0.5 + 0.5) * width
        const localY = (-projected.y * 0.5 + 0.5) * height
        record.screenPosition = {
            x: shellRect.left + localX,
            y: shellRect.top + localY,
        }
        record.button.style.left = `${localX}px`
        record.button.style.top = `${localY}px`
        positionMarkerTooltip(record, shellRect.left + localX, shellRect.top + localY)
        if (record.selected) {
          positionSelectedCard(
            record,
            shellRect.left + localX,
            shellRect.top + localY,
          )
        }
      })
    }

    function updateMarkers(elapsed) {
      markerRecords.forEach((record) => {
        record.group.scale.setScalar(responsiveMarkerScale)
        const hoverTarget = record.hovered || record.focused ? 1 : 0
        record.hoverAmount = reducedMotion
          ? hoverTarget
          : THREE.MathUtils.lerp(record.hoverAmount, hoverTarget, 0.16)

        const extension = HOVER_STEM_EXTENSION * record.hoverAmount
        record.stem.scale.y = 1 + extension / (stemLength + stemSurfaceInset)
        record.stem.position.z = record.stemBasePosition + extension * 0.5
        record.pin.position.z = record.pinOffset + extension
        record.halo.position.z = record.pinOffset + extension

        let selectedHaloScale = record.selected ? 1.07 : 1
        let selectedPinScale = 1
        if (record.selected && !reducedMotion) {
          selectedHaloScale += Math.sin(
            elapsed * 0.9 + record.phase * Math.PI * 2,
          ) * 0.015
          selectedPinScale += Math.sin(elapsed * 1.9) * 0.026
        }

        record.halo.scale.setScalar(
          selectedHaloScale * (1 + record.hoverAmount * 0.18),
        )
        record.pin.scale.setScalar(
          selectedPinScale * (1 + record.hoverAmount * 0.34),
        )
      })
    }
    function closeMarkerCard(markerId) {
      const record = markerRecords.get(markerId)
      if (!record) return

      const wasSelected = selectedMarkerIds.delete(markerId)
      if (!wasSelected) return

      record.selected = false
      record.button.setAttribute('aria-pressed', 'false')
      applyMarkerVisual(record, record.building.style, false)

      syncSelectedCards()

      emit('building-deselect', record.building)

      const remainingIds = [...selectedMarkerIds]
      emit(
        'marker-select',
        remainingIds.length
          ? remainingIds[remainingIds.length - 1]
          : null,
      )
    }
    closeCardHandler = closeMarkerCard

    function updateOrbits(delta) {
      const motionDelta = reducedMotion ? 0 : delta * ORBIT_VISUALS.animationMultiplier
      const blend = reducedMotion ? 1 : 1 - Math.exp(-3 * delta)
      for (const record of orbitRecords) {
        const { config } = record
        record.drift = (record.drift + config.speed * motionDelta) % (Math.PI * 2)
        record.stateOffset.lerp(record.targetOffset, blend)
        record.group.rotation.set(
          config.rx + record.stateOffset.x,
          config.ry + record.stateOffset.y + record.drift,
          config.rz + record.stateOffset.z,
        )
        record.material.linewidth = THREE.MathUtils.lerp(
          record.material.linewidth, record.targetWidth, blend,
        )
        record.material.opacity = THREE.MathUtils.lerp(
          record.material.opacity, record.targetOpacity, blend,
        )
        for (const dot of record.dots) {
          dot.phase = (dot.phase + dot.speed * motionDelta) % (Math.PI * 2)
          // Every orbit is closed, so animated nodes wrap continuously at the seam.
          const t = dot.phase / (Math.PI * 2)
          orbitPoint(config, record.totalAngle * t, dot.mesh.position)
        }
      }
    }

    function resize() {
      markerChooser.value = null
      const width = Math.max(1, globeShell.clientWidth)
      const height = Math.max(1, globeShell.clientHeight)
      const compact = width <= 820

      const desiredDiameter = compact
        ? Math.min(width * 0.94, height * 0.70)
        : height * DESKTOP_DIAMETER_RATIO

      const centreX = compact ? 0.50 : DESKTOP_CENTER_X
      const centreY = compact ? 0.51 : DESKTOP_CENTER_Y
      const frustumHeight = (GLOBE_RADIUS * 2 * height) / desiredDiameter
      const frustumWidth = frustumHeight * width / height

      /* An asymmetric orthographic frustum creates the editorial right placement. */
      camera.left = -frustumWidth * centreX
      camera.right = frustumWidth * (1 - centreX)
      camera.top = frustumHeight * centreY
      camera.bottom = -frustumHeight * (1 - centreY)
      camera.updateProjectionMatrix()

      responsiveMarkerScale = THREE.MathUtils.clamp(
        desiredDiameter / 850,
        0.72,
        1.08,
      )

      renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.75))
      renderer.setSize(width, height, false)
      // LineMaterial widths/resolution use CSS pixels; do not multiply by DPR.
      orbitLineMaterials.forEach((material) => material.resolution.set(width, height))
      controls.update()
    }

    const resizeObserver = new ResizeObserver(resize)
    resizeObserver.observe(globeShell)
    window.addEventListener('resize', resize)
    resize()

    let previousTime = performance.now()
    let elapsedTime = 0

    function animate(now = performance.now()) {
      if (disposed) return

      frameId = requestAnimationFrame(animate)

      // A queued first RAF can predate a costly texture upload; never run time backward.
      const delta = THREE.MathUtils.clamp((now - previousTime) / 1000, 0, 0.05)
      previousTime = now
      elapsedTime += delta

      if (!markerChooser.value) {
          updateWheelZoom(delta)
          controls.update(delta)
          updateOrbits(delta)
      }

      updateMarkers(elapsedTime)
      updateMarkerButtons()
      updateFloatingRing(delta)
      countryHover.update(now, globeSystem.visible && !markerChooser.value
        && !controlsInteracting && !hoveredMarker && !pointerStart)
      renderer.render(scene, camera)
    }

    animate()

    function disposeMaterial(material, disposedTextures) {
      Object.values(material).forEach((value) => {
        if (value?.isTexture && !disposedTextures.has(value)) {
          disposedTextures.add(value)
          value.dispose()
        }
      })

      material.dispose()
    }

    function cleanup() {
      if (disposed) return
      disposed = true

      cancelAnimationFrame(frameId)
      window.clearTimeout(autoRotateTimer)
      stopOrbitStateWatch()
      stopBuildingsWatch()
      stopSelectedBuildingsWatch()
      motionPreference.removeEventListener('change', onMotionPreferenceChange)

      // Three.js checks callbacks against undefined when pending images finish.
      loadingManager.onStart = undefined
      loadingManager.onProgress = undefined
      loadingManager.onLoad = undefined
      loadingManager.onError = undefined

      resizeObserver.disconnect()
      window.removeEventListener('resize', resize)

      zoomSurface.removeEventListener('wheel', onGlobeWheel, true)
      controls.removeEventListener('start', onControlsStart)
      controls.removeEventListener('end', resumeAutoRotationLater)
      controls.dispose()
      markerEvents.abort()
      countryHover.dispose()
      markerChooser.value = null
      clearFloatingRing()

      for (const material of dimmedMarkerMaterials.values()) {
        material.dispose()
      }
      dimmedMarkerMaterials.clear()

      markerRecords.forEach((record) => {
        record.button.removeEventListener('click', record.handleClick)
        record.button.removeEventListener('focus', record.handleFocus)
        record.button.removeEventListener('blur', record.handleBlur)
        record.tooltip.remove()
      })
      markerLayer.replaceChildren()

      closeCardHandler = () => {}
      applyRingVisibility = () => {}

      const disposedTextures = new Set()
      const disposedMaterials = new Set()
      const disposedGeometries = new Set()

      scene.traverse((object) => {
        if (object.isLight) object.shadow?.dispose()

        if (object.geometry && !disposedGeometries.has(object.geometry)) {
          disposedGeometries.add(object.geometry)
          object.geometry.dispose()
        }

        const materials = Array.isArray(object.material)
          ? object.material
          : [object.material]

        materials.forEach((material) => {
          if (!material || disposedMaterials.has(material)) return
          disposedMaterials.add(material)
          disposeMaterial(material, disposedTextures)
        })
      })

      // Shared marker resources might not currently be attached to the scene
      // when `buildings` is empty, so release them explicitly when needed.
      for (const geometry of [
        pinGeometry,
        stemGeometry,
      ]) {
        if (disposedGeometries.has(geometry)) continue
        disposedGeometries.add(geometry)
        geometry.dispose()
      }
      const markerMaterials = []
      markerVisualCache.forEach(({ normal, active }) => {
        markerMaterials.push(
          normal.core,
          normal.stem,
          normal.haloInner,
          normal.haloMiddle,
          normal.haloOuter,
          active.haloInner,
          active.haloMiddle,
          active.haloOuter,
        )
      })
      for (const material of markerMaterials) {
        if (disposedMaterials.has(material)) continue
        disposedMaterials.add(material)
        disposeMaterial(material, disposedTextures)
      }
      markerVisualCache.clear()

      // Also release albedo when the switch is off and no material references it.
      loadedTextures.forEach((texture) => {
        if (disposedTextures.has(texture)) return
        disposedTextures.add(texture)
        texture.dispose()
      })
      loadedTextures.clear()
      markerRecords.clear()
      orbitLineMaterials.clear()
      orbitRecords.length = 0

      renderer.dispose()
      renderer.forceContextLoss()
    }

    disposeScene = cleanup
    })

    onBeforeUnmount(() => {
      savedSmallCards = [
        ...pendingSmallCards.values(),
        ...selectedCardBuildings.value.map(
          ({ id, left, top, positioned, manuallyPositioned }) => ({
            id, left, top, positioned, manuallyPositioned,
          }),
        ),
      ]

      disposeScene()
    })
</script>
