<style scoped>
    .archival-globe {
      --paper: #ece2d8;
      --paper-shadow: #e3d3bf;
      --ink: #4b4034;
      position: relative;
      width: 100%;
      height: 100%;
      min-width: 280px;
      min-height: 420px;
      overflow: hidden;
      /* background:
        linear-gradient(115deg, rgb(248 244 238 / 82%) 0%, rgb(239 231 220 / 70%) 48%, transparent 76%),
        linear-gradient(168deg, #f2ebe3 0%, var(--paper) 62%, #dfcfbd 100%); */
      color: var(--ink);
      font-family: Georgia, 'Times New Roman', serif;
      isolation: isolate;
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

    /* Wide, soft floor shadow beneath the globe. */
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
      width: 28px;
      height: 28px;
      margin: -14px 0 0 -14px;
      padding: 0;
      border: 0;
      border-radius: 50%;
      outline: none;
      background: transparent;
      cursor: pointer;
      pointer-events: auto;
    }

    :deep(.marker-button:focus-visible) {
      box-shadow:
        0 0 0 1px rgb(255 250 243 / 96%),
        0 0 0 3px rgb(169 149 120 / 62%),
        0 0 14px rgb(188 149 96 / 28%);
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

    @media (max-width: 820px) {
      .globe-stage::before {
        left: 50%;
        top: 72%;
        width: 88%;
        height: 8%;
      }

      :deep(.marker-button) {
        width: 24px;
        height: 24px;
        margin: -12px 0 0 -12px;
      }
    }
  </style>

<template>
  <section ref="globeShellRef" class="archival-globe" aria-label="Interactive archival relief globe">
    <div class="globe-stage">
      <div ref="canvasHostRef" class="canvas-host"></div>
      <div ref="markerLayerRef" class="marker-layer" aria-label="Architecture location buttons"></div>
      <div ref="loadStatusRef" class="load-status" aria-live="polite">Loading geographic archive…</div>
    </div>
  </section>
</template>

<script setup>
    import { onBeforeUnmount, onMounted, ref } from 'vue'
    import * as THREE from 'three'
    import { OrbitControls } from 'three/addons/controls/OrbitControls.js'

    const emit = defineEmits(['marker-select'])
    const globeShellRef = ref(null)
    const canvasHostRef = ref(null)
    const markerLayerRef = ref(null)
    const loadStatusRef = ref(null)
    let disposeScene = () => {}

    onMounted(() => {

    /* ------------------------------------------------------------------
       Main art-direction controls
       ------------------------------------------------------------------ */

    const PALETTE = {
      ocean: 0xa99578,
      oceanLight: 0xc1af97,
      land: 0xdfd3c4,
      landLight: 0xeee6db,
      landSide: 0xc4af96,
      border: 0x8f7a5e,
      gold: 0xbd9561,
      goldDeep: 0xa57d4d,
      ivory: 0xeee5d9,
      marker: 0x25221d,
    }

    const GLOBE_RADIUS = 2.4
    const LAND_HEIGHT = 0.032
    const DESKTOP_DIAMETER_RATIO = 1.17
    const DESKTOP_CENTER_X = 0.69
    const DESKTOP_CENTER_Y = 0.57
    const AUTO_ROTATE_SPEED = 0.14
    const AUTO_ROTATE_RESUME_DELAY = 2800
    const WORLD_DATA_URL = 'https://cdn.jsdelivr.net/npm/world-atlas@2/countries-110m.json'
    const MAP_WIDTH = 2048
    const MAP_HEIGHT = 1024

    const canvasHost = canvasHostRef.value
    const globeShell = globeShellRef.value
    const markerLayer = markerLayerRef.value
    const loadStatus = loadStatusRef.value

    if (!canvasHost || !globeShell || !markerLayer || !loadStatus) return

    let disposed = false
    let frameId = 0
    let autoRotateTimer = 0
    let responsiveMarkerScale = 1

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
    renderer.toneMappingExposure = 1.03
    renderer.shadowMap.enabled = true
    renderer.shadowMap.type = THREE.PCFShadowMap
    renderer.domElement.tabIndex = 0
    renderer.domElement.setAttribute('role', 'img')
    renderer.domElement.setAttribute('aria-label', 'Rotatable three-dimensional ivory relief globe with architecture markers')
    canvasHost.appendChild(renderer.domElement)

    const controls = new OrbitControls(camera, renderer.domElement)
    controls.enableDamping = true
    controls.dampingFactor = 0.048
    controls.enablePan = false
    controls.enableZoom = true
    controls.zoomSpeed = 0.30
    controls.rotateSpeed = 0.34
    controls.minZoom = 0.78
    controls.maxZoom = 1.32
    controls.minPolarAngle = Math.PI * 0.18
    controls.maxPolarAngle = Math.PI * 0.82
    controls.autoRotate = !window.matchMedia('(prefers-reduced-motion: reduce)').matches
    controls.autoRotateSpeed = AUTO_ROTATE_SPEED
    controls.target.set(0, 0, 0)

    const orbitSystem = new THREE.Group()
    const globeSystem = new THREE.Group()
    const oceanSystem = new THREE.Group()
    const landSystem = new THREE.Group()
    const routeSystem = new THREE.Group()
    const markerSystem = new THREE.Group()
    globeSystem.add(oceanSystem, landSystem, routeSystem, markerSystem)
    scene.add(orbitSystem, globeSystem)

    /* A warm left-top key and subdued fills reveal relief without plastic glare. */
    scene.add(new THREE.HemisphereLight(0xfff6e8, 0x766451, 0.78))
    scene.add(new THREE.AmbientLight(0xe8dbcb, 0.32))

    const keyLight = new THREE.DirectionalLight(0xfff1dc, 3.05)
    keyLight.position.set(-5.5, 7.2, 7.8)
    keyLight.castShadow = true
    keyLight.shadow.mapSize.set(1024, 1024)
    keyLight.shadow.bias = -0.00012
    keyLight.shadow.normalBias = 0.014
    scene.add(keyLight)

    const fillLight = new THREE.DirectionalLight(0xcab398, 0.78)
    fillLight.position.set(5.2, -1.6, 5.7)
    scene.add(fillLight)

    const lowerFill = new THREE.DirectionalLight(0xad947b, 0.58)
    lowerFill.position.set(-2.0, -5.8, 4.2)
    scene.add(lowerFill)

    const edgeLight = new THREE.DirectionalLight(0xffe5c6, 0.42)
    edgeLight.position.set(5.5, 4.0, -5.0)
    scene.add(edgeLight)

    function seededRandom(seed = 1) {
      let state = seed >>> 0
      return () => {
        state = (state * 1664525 + 1013904223) >>> 0
        return state / 4294967296
      }
    }

    function canvasTexture(canvas, { color = false, repeatX = 1, repeatY = 1 } = {}) {
      const texture = new THREE.CanvasTexture(canvas)
      if (color) texture.colorSpace = THREE.SRGBColorSpace
      texture.wrapS = THREE.RepeatWrapping
      texture.wrapT = THREE.ClampToEdgeWrapping
      texture.repeat.set(repeatX, repeatY)
      texture.anisotropy = Math.min(8, renderer.capabilities.getMaxAnisotropy())
      return texture
    }

    function createColourTexture(width, height, base, seed, variation = 12) {
      const canvas = document.createElement('canvas')
      canvas.width = width
      canvas.height = height
      const context = canvas.getContext('2d')
      const image = context.createImageData(width, height)
      const random = seededRandom(seed)
      const colour = new THREE.Color(base)
      const baseR = colour.r * 255
      const baseG = colour.g * 255
      const baseB = colour.b * 255

      for (let y = 0; y < height; y += 1) {
        for (let x = 0; x < width; x += 1) {
          const index = (y * width + x) * 4
          const broad = Math.sin(x * 0.017 + y * 0.011) * variation * 0.42
            + Math.sin(x * 0.004 - y * 0.008) * variation * 0.30
          const grain = (random() - 0.5) * variation
          image.data[index] = THREE.MathUtils.clamp(baseR + broad + grain, 0, 255)
          image.data[index + 1] = THREE.MathUtils.clamp(baseG + broad + grain * 0.82, 0, 255)
          image.data[index + 2] = THREE.MathUtils.clamp(baseB + broad + grain * 0.68, 0, 255)
          image.data[index + 3] = 255
        }
      }
      context.putImageData(image, 0, 0)
      return canvas
    }

    function createBumpTexture(width, height, seed, contrast = 28, engraved = false) {
      const canvas = document.createElement('canvas')
      canvas.width = width
      canvas.height = height
      const context = canvas.getContext('2d')
      const image = context.createImageData(width, height)
      const random = seededRandom(seed)

      for (let y = 0; y < height; y += 1) {
        for (let x = 0; x < width; x += 1) {
          const index = (y * width + x) * 4
          const large = Math.sin(x * 0.021 + y * 0.013) * contrast * 0.20
            + Math.sin(y * 0.055) * contrast * 0.10
          const fibre = Math.sin(x * 0.22 + Math.sin(y * 0.018) * 2.5) * contrast * 0.08
          const value = THREE.MathUtils.clamp(128 + large + fibre + (random() - 0.5) * contrast, 0, 255)
          image.data[index] = value
          image.data[index + 1] = value
          image.data[index + 2] = value
          image.data[index + 3] = 255
        }
      }
      context.putImageData(image, 0, 0)

      if (engraved) {
        const contourRandom = seededRandom(seed + 881)
        context.strokeStyle = 'rgba(74, 64, 54, 0.42)'
        context.lineWidth = 0.7
        for (let family = 0; family < 210; family += 1) {
          const cx = contourRandom() * width
          const cy = contourRandom() * height
          const rx = 5 + contourRandom() * 25
          const ry = 4 + contourRandom() * 17
          const rotation = contourRandom() * Math.PI
          const rings = 1 + Math.floor(contourRandom() * 4)
          for (let nested = 0; nested < rings; nested += 1) {
            context.beginPath()
            for (let step = 0; step <= 52; step += 1) {
              const angle = (step / 52) * Math.PI * 2
              const wobble = 1 + Math.sin(angle * 3 + family) * 0.07 + Math.sin(angle * 7) * 0.025
              const localX = Math.cos(angle) * (rx + nested * 2.8) * wobble
              const localY = Math.sin(angle) * (ry + nested * 2.2) * wobble
              const px = cx + localX * Math.cos(rotation) - localY * Math.sin(rotation)
              const py = cy + localX * Math.sin(rotation) + localY * Math.cos(rotation)
              if (step === 0) context.moveTo(px, py)
              else context.lineTo(px, py)
            }
            context.stroke()
          }
        }
      }
      return canvas
    }

    function createRoughnessTexture(width, height, seed) {
      const canvas = document.createElement('canvas')
      canvas.width = width
      canvas.height = height
      const context = canvas.getContext('2d')
      const image = context.createImageData(width, height)
      const random = seededRandom(seed)
      for (let index = 0; index < image.data.length; index += 4) {
        const value = 218 + random() * 30
        image.data[index] = value
        image.data[index + 1] = value
        image.data[index + 2] = value
        image.data[index + 3] = 255
      }
      context.putImageData(image, 0, 0)
      return canvas
    }

    const oceanColourCanvas = createColourTexture(1024, 512, '#aa987f', 119247, 13)
    const oceanBumpCanvas = createBumpTexture(1024, 512, 77125, 30)
    const landColourCanvas = createColourTexture(1024, 512, '#ddd0bf', 462011, 12)
    const landBumpCanvas = createBumpTexture(1024, 512, 92753, 36, true)
    const roughnessCanvas = createRoughnessTexture(512, 256, 66791)

    /* Draw the engraved contour families into the land colour as well. */
    const landColourContext = landColourCanvas.getContext('2d')
    landColourContext.globalAlpha = 0.16
    landColourContext.drawImage(landBumpCanvas, 0, 0)
    landColourContext.globalAlpha = 1

    const oceanColourTexture = canvasTexture(oceanColourCanvas, { color: true, repeatX: 1.5 })
    const oceanBumpTexture = canvasTexture(oceanBumpCanvas, { repeatX: 1.5 })
    const landColourTexture = canvasTexture(landColourCanvas, { color: true, repeatX: 1.35 })
    const landBumpTexture = canvasTexture(landBumpCanvas, { repeatX: 1.35 })
    const roughnessTexture = canvasTexture(roughnessCanvas, { repeatX: 1.5 })

    const oceanMaterial = new THREE.MeshStandardMaterial({
      color: 0xffffff,
      map: oceanColourTexture,
      bumpMap: oceanBumpTexture,
      bumpScale: 0.030,
      roughnessMap: roughnessTexture,
      roughness: 0.92,
      metalness: 0,
    })

    const oceanMesh = new THREE.Mesh(
      new THREE.SphereGeometry(GLOBE_RADIUS, 192, 144),
      oceanMaterial,
    )
    oceanMesh.receiveShadow = true
    oceanMesh.castShadow = true
    oceanSystem.add(oceanMesh)

    const maskCanvas = document.createElement('canvas')
    maskCanvas.width = MAP_WIDTH
    maskCanvas.height = MAP_HEIGHT
    const softMaskCanvas = document.createElement('canvas')
    softMaskCanvas.width = MAP_WIDTH
    softMaskCanvas.height = MAP_HEIGHT
    const maskTexture = canvasTexture(maskCanvas)
    const softMaskTexture = canvasTexture(softMaskCanvas)

    const coastShadowMaterial = new THREE.MeshBasicMaterial({
      color: 0x77614c,
      alphaMap: softMaskTexture,
      transparent: true,
      opacity: 0.19,
      depthWrite: false,
      side: THREE.FrontSide,
    })
    const coastShadowMesh = new THREE.Mesh(
      new THREE.SphereGeometry(GLOBE_RADIUS + 0.009, 192, 144),
      coastShadowMaterial,
    )
    coastShadowMesh.renderOrder = 1
    landSystem.add(coastShadowMesh)

    const landMaterial = new THREE.MeshStandardMaterial({
      color: 0xffffff,
      map: landColourTexture,
      alphaMap: maskTexture,
      alphaTest: 0.48,
      bumpMap: landBumpTexture,
      bumpScale: 0.048,
      roughnessMap: roughnessTexture,
      roughness: 0.94,
      metalness: 0,
      polygonOffset: true,
      polygonOffsetFactor: -1,
    })
    const landMesh = new THREE.Mesh(
      new THREE.SphereGeometry(GLOBE_RADIUS + LAND_HEIGHT, 224, 168),
      landMaterial,
    )
    landMesh.castShadow = true
    landMesh.receiveShadow = true
    landMesh.renderOrder = 3
    landSystem.add(landMesh)

    const landSideMaterial = new THREE.MeshStandardMaterial({
      color: PALETTE.landSide,
      roughness: 0.95,
      metalness: 0,
      side: THREE.DoubleSide,
    })
    const boundaryMaterial = new THREE.LineBasicMaterial({
      color: PALETTE.border,
      transparent: true,
      opacity: 0.27,
      depthWrite: false,
    })
    const landWallGroup = new THREE.Group()
    const boundaryGroup = new THREE.Group()
    landSystem.add(landWallGroup, boundaryGroup)

    /* The rim is only 0.6% larger than the ocean, avoiding a thick plastic shell. */
    const rimMaterial = new THREE.ShaderMaterial({
      transparent: true,
      depthWrite: false,
      side: THREE.BackSide,
      blending: THREE.NormalBlending,
      uniforms: { colour: { value: new THREE.Color(0xe5d1b6) } },
      vertexShader: `
        varying float vFresnel;
        void main() {
          vec4 viewPosition = modelViewMatrix * vec4(position, 1.0);
          vec3 viewNormal = normalize(normalMatrix * normal);
          vec3 viewDirection = normalize(-viewPosition.xyz);
          vFresnel = pow(1.0 - max(dot(viewNormal, viewDirection), 0.0), 5.2);
          gl_Position = projectionMatrix * viewPosition;
        }
      `,
      fragmentShader: `
        uniform vec3 colour;
        varying float vFresnel;
        void main() {
          gl_FragColor = vec4(colour, smoothstep(0.68, 1.0, vFresnel) * 0.075);
        }
      `,
    })
    oceanSystem.add(new THREE.Mesh(
      new THREE.SphereGeometry(GLOBE_RADIUS * 1.006, 128, 96),
      rimMaterial,
    ))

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

      for (let latitude = -60; latitude <= 60; latitude += 30) {
        for (let longitude = -180; longitude < 180; longitude += 4) {
          add(latLngToVector3(latitude, longitude, radius), latLngToVector3(latitude, longitude + 4, radius))
        }
      }
      for (let longitude = -180; longitude < 180; longitude += 30) {
        for (let latitude = -84; latitude < 84; latitude += 4) {
          add(latLngToVector3(latitude, longitude, radius), latLngToVector3(latitude + 4, longitude, radius))
        }
      }

      const geometry = new THREE.BufferGeometry()
      geometry.setAttribute('position', new THREE.Float32BufferAttribute(positions, 3))
      return new THREE.LineSegments(geometry, new THREE.LineBasicMaterial({
        color: 0xd7c7b2,
        transparent: true,
        opacity: 0.075,
        depthWrite: false,
      }))
    }
    oceanSystem.add(makeGraticule())

    const fallbackWorld = {
      type: 'FeatureCollection',
      features: [
        [[-168, 71], [-150, 60], [-132, 55], [-124, 40], [-114, 29], [-99, 18], [-82, 9], [-76, 20], [-62, 45], [-53, 57], [-72, 72], [-110, 77], [-145, 75], [-168, 71]],
        [[-81, 12], [-70, 8], [-51, 1], [-36, -12], [-47, -31], [-60, -54], [-72, -45], [-79, -20], [-81, 12]],
        [[-18, 36], [4, 37], [25, 31], [42, 12], [50, -15], [34, -35], [18, -35], [6, -20], [-8, 5], [-18, 36]],
        [[-10, 36], [-8, 55], [15, 70], [47, 71], [76, 61], [105, 75], [150, 61], [177, 48], [155, 26], [125, 18], [105, 5], [77, 8], [55, 28], [33, 34], [15, 42], [-10, 36]],
        [[112, -11], [132, -10], [153, -26], [145, -40], [121, -35], [112, -11]],
        [[-73, 83], [-24, 81], [-18, 61], [-44, 58], [-63, 68], [-73, 83]],
      ].map((coordinates) => ({
        type: 'Feature',
        properties: {},
        geometry: { type: 'Polygon', coordinates: [coordinates] },
      })),
    }

    function forEachPolygon(featureCollection, callback) {
      featureCollection.features.forEach((feature) => {
        const geometry = feature.geometry
        if (!geometry) return
        if (geometry.type === 'Polygon') callback(geometry.coordinates)
        if (geometry.type === 'MultiPolygon') geometry.coordinates.forEach(callback)
      })
    }

    function buildMapPath(rings, shift = 0) {
      const path = new Path2D()
      rings.forEach((ring) => {
        let previousX = null
        ring.forEach(([longitude, latitude], index) => {
          let x = ((longitude + 180) / 360) * MAP_WIDTH
          const y = ((90 - latitude) / 180) * MAP_HEIGHT
          if (previousX !== null) {
            while (x - previousX > MAP_WIDTH / 2) x -= MAP_WIDTH
            while (x - previousX < -MAP_WIDTH / 2) x += MAP_WIDTH
          }
          if (index === 0) path.moveTo(x + shift, y)
          else path.lineTo(x + shift, y)
          previousX = x
        })
        path.closePath()
      })
      return path
    }

    function drawLandMasks(featureCollection) {
      const maskContext = maskCanvas.getContext('2d')
      maskContext.clearRect(0, 0, MAP_WIDTH, MAP_HEIGHT)
      maskContext.fillStyle = '#ffffff'
      forEachPolygon(featureCollection, (rings) => {
        for (const shift of [-MAP_WIDTH, 0, MAP_WIDTH]) {
          maskContext.fill(buildMapPath(rings, shift), 'evenodd')
        }
      })

      const softContext = softMaskCanvas.getContext('2d')
      softContext.clearRect(0, 0, MAP_WIDTH, MAP_HEIGHT)
      softContext.filter = 'blur(7px)'
      softContext.globalAlpha = 0.82
      softContext.drawImage(maskCanvas, 0, 2)
      softContext.filter = 'none'
      softContext.globalAlpha = 1
      maskTexture.needsUpdate = true
      softMaskTexture.needsUpdate = true
    }

    function disposeGroupGeometry(group) {
      group.children.forEach((child) => child.geometry?.dispose())
      group.clear()
    }

    function rebuildGeographicGeometry(featureCollection) {
      disposeGroupGeometry(landWallGroup)
      disposeGroupGeometry(boundaryGroup)
      const wallPositions = []
      const boundaryPositions = []
      const boundaryKeys = new Set()
      const lowerRadius = GLOBE_RADIUS + 0.008
      const upperRadius = GLOBE_RADIUS + LAND_HEIGHT
      const lineRadius = upperRadius + 0.003

      forEachPolygon(featureCollection, (rings) => {
        rings.forEach((ring) => {
          for (let index = 1; index < ring.length; index += 1) {
            const [lngA, latA] = ring[index - 1]
            const [lngB, latB] = ring[index]
            const lowA = latLngToVector3(latA, lngA, lowerRadius)
            const lowB = latLngToVector3(latB, lngB, lowerRadius)
            const highA = latLngToVector3(latA, lngA, upperRadius)
            const highB = latLngToVector3(latB, lngB, upperRadius)
            wallPositions.push(
              lowA.x, lowA.y, lowA.z, lowB.x, lowB.y, lowB.z, highB.x, highB.y, highB.z,
              lowA.x, lowA.y, lowA.z, highB.x, highB.y, highB.z, highA.x, highA.y, highA.z,
            )

            const aKey = `${lngA.toFixed(3)},${latA.toFixed(3)}`
            const bKey = `${lngB.toFixed(3)},${latB.toFixed(3)}`
            const segmentKey = aKey < bKey ? `${aKey}|${bKey}` : `${bKey}|${aKey}`
            if (!boundaryKeys.has(segmentKey)) {
              boundaryKeys.add(segmentKey)
              const lineA = latLngToVector3(latA, lngA, lineRadius)
              const lineB = latLngToVector3(latB, lngB, lineRadius)
              boundaryPositions.push(lineA.x, lineA.y, lineA.z, lineB.x, lineB.y, lineB.z)
            }
          }
        })
      })

      const wallGeometry = new THREE.BufferGeometry()
      wallGeometry.setAttribute('position', new THREE.Float32BufferAttribute(wallPositions, 3))
      wallGeometry.computeVertexNormals()
      const walls = new THREE.Mesh(wallGeometry, landSideMaterial)
      walls.castShadow = true
      walls.receiveShadow = true
      walls.renderOrder = 2
      landWallGroup.add(walls)

      const boundaryGeometry = new THREE.BufferGeometry()
      boundaryGeometry.setAttribute('position', new THREE.Float32BufferAttribute(boundaryPositions, 3))
      const boundaries = new THREE.LineSegments(boundaryGeometry, boundaryMaterial)
      boundaries.renderOrder = 4
      boundaryGroup.add(boundaries)
    }

    function topologyToGeoJSON(topology) {
      const object = topology.objects.countries
      const arcCache = new Map()
      const scale = topology.transform?.scale ?? [1, 1]
      const translate = topology.transform?.translate ?? [0, 0]

      function decodeArc(arcIndex) {
        const reversed = arcIndex < 0
        const sourceIndex = reversed ? ~arcIndex : arcIndex
        if (!arcCache.has(sourceIndex)) {
          let x = 0
          let y = 0
          const decoded = topology.arcs[sourceIndex].map(([dx, dy]) => {
            x += dx
            y += dy
            return [x * scale[0] + translate[0], y * scale[1] + translate[1]]
          })
          arcCache.set(sourceIndex, decoded)
        }
        const coordinates = arcCache.get(sourceIndex)
        return reversed ? [...coordinates].reverse() : coordinates
      }

      function stitchRing(arcIndexes) {
        const ring = []
        arcIndexes.forEach((arcIndex, index) => {
          const arc = decodeArc(arcIndex)
          ring.push(...(index === 0 ? arc : arc.slice(1)))
        })
        return ring
      }

      return {
        type: 'FeatureCollection',
        features: object.geometries.map((geometry) => ({
          type: 'Feature',
          id: geometry.id,
          properties: geometry.properties ?? {},
          geometry: {
            type: geometry.type,
            coordinates: geometry.type === 'Polygon'
              ? geometry.arcs.map(stitchRing)
              : geometry.arcs.map((polygon) => polygon.map(stitchRing)),
          },
        })),
      }
    }

    function updateWorld(featureCollection) {
      drawLandMasks(featureCollection)
      rebuildGeographicGeometry(featureCollection)
    }

    updateWorld(fallbackWorld)
    const worldRequest = new AbortController()
    fetch(WORLD_DATA_URL, { signal: worldRequest.signal })
      .then((response) => {
        if (!response.ok) throw new Error(`World data responded ${response.status}`)
        return response.json()
      })
      .then((topology) => {
        if (disposed) return
        updateWorld(topologyToGeoJSON(topology))
        loadStatus.textContent = 'Natural Earth boundaries loaded'
      })
      .catch((error) => {
        if (error.name === 'AbortError') return
        console.warn('Using the built-in simplified map.', error)
        loadStatus.textContent = 'Simplified offline land data'
      })

    /* ------------------------------------------------------------------
       Fifteen architectural city markers
       ------------------------------------------------------------------ */

    const cities = [
      { id: 'new-york', name: 'New York', lat: 40.7128, lng: -74.006 },
      { id: 'los-angeles', name: 'Los Angeles', lat: 34.0522, lng: -118.2437 },
      { id: 'mexico-city', name: 'Mexico City', lat: 19.4326, lng: -99.1332 },
      { id: 'havana', name: 'Havana', lat: 23.1136, lng: -82.3666 },
      { id: 'sao-paulo', name: 'São Paulo', lat: -23.5505, lng: -46.6333 },
      { id: 'buenos-aires', name: 'Buenos Aires', lat: -34.6037, lng: -58.3816 },
      { id: 'london', name: 'London', lat: 51.5072, lng: -0.1276 },
      { id: 'paris', name: 'Paris', lat: 48.8566, lng: 2.3522 },
      { id: 'cairo', name: 'Cairo', lat: 30.0444, lng: 31.2357 },
      { id: 'lagos', name: 'Lagos', lat: 6.5244, lng: 3.3792 },
      { id: 'cape-town', name: 'Cape Town', lat: -33.9249, lng: 18.4241 },
      { id: 'mumbai', name: 'Mumbai', lat: 19.076, lng: 72.8777 },
      { id: 'singapore', name: 'Singapore', lat: 1.3521, lng: 103.8198 },
      { id: 'tokyo', name: 'Tokyo', lat: 35.6762, lng: 139.6503 },
      { id: 'sydney', name: 'Sydney', lat: -33.8688, lng: 151.2093 },
    ]

    const markerRecords = []
    const markerHitTargets = []
    const buttonCleanup = []
    let selectedMarkerId = 'new-york'
    const markerSurfaceRadius = GLOBE_RADIUS + LAND_HEIGHT + 0.006
    const pinRadius = GLOBE_RADIUS * 0.009
    const stemLength = GLOBE_RADIUS * 0.012
    const pinGeometry = new THREE.SphereGeometry(pinRadius, 18, 14)
    const stemGeometry = new THREE.CylinderGeometry(0.0023, 0.0035, stemLength, 7)
    const hitGeometry = new THREE.SphereGeometry(0.078, 12, 10)
    const pinMaterial = new THREE.MeshStandardMaterial({
      color: PALETTE.marker,
      roughness: 0.42,
      metalness: 0.34,
    })
    const stemMaterial = new THREE.MeshStandardMaterial({
      color: 0x66513c,
      roughness: 0.56,
      metalness: 0.20,
    })
    const hitMaterial = new THREE.MeshBasicMaterial({
      transparent: true,
      opacity: 0,
      depthWrite: false,
      colorWrite: false,
    })
    const markerRingMaterial = new THREE.ShaderMaterial({
      transparent: true,
      depthWrite: false,
      side: THREE.DoubleSide,
      blending: THREE.NormalBlending,
      uniforms: { colour: { value: new THREE.Color(PALETTE.ivory) } },
      vertexShader: `
        varying vec2 vUv;
        void main() {
          vUv = uv;
          gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0);
        }
      `,
      fragmentShader: `
        uniform vec3 colour;
        varying vec2 vUv;
        float band(float d, float radius, float width) {
          return smoothstep(width, 0.0, abs(d - radius));
        }
        void main() {
          float d = length((vUv - 0.5) * 2.0);
          float glow = (1.0 - smoothstep(0.2, 1.0, d)) * 0.055;
          float rings = band(d, 0.48, 0.055) * 0.90
            + band(d, 0.70, 0.040) * 0.48
            + band(d, 0.91, 0.032) * 0.24;
          float alpha = glow + rings;
          if (alpha < 0.006) discard;
          gl_FragColor = vec4(colour, alpha);
        }
      `,
    })

    function createMarker(city, index) {
      const normal = latLngToVector3(city.lat, city.lng, 1).normalize()
      const group = new THREE.Group()
      group.position.copy(normal).multiplyScalar(markerSurfaceRadius)
      group.quaternion.setFromUnitVectors(new THREE.Vector3(0, 0, 1), normal)
      markerSystem.add(group)

      const ring = new THREE.Mesh(new THREE.CircleGeometry(0.073, 56), markerRingMaterial)
      ring.position.z = 0.001
      group.add(ring)

      const stem = new THREE.Mesh(stemGeometry, stemMaterial)
      stem.rotation.x = Math.PI / 2
      stem.position.z = stemLength * 0.5
      group.add(stem)

      const pin = new THREE.Mesh(pinGeometry, pinMaterial)
      pin.position.z = stemLength + pinRadius * 0.72
      pin.castShadow = true
      group.add(pin)

      const pulseMaterial = new THREE.MeshBasicMaterial({
        color: PALETTE.gold,
        transparent: true,
        opacity: 0,
        side: THREE.DoubleSide,
        depthWrite: false,
      })
      const pulse = new THREE.Mesh(new THREE.RingGeometry(0.074, 0.078, 56), pulseMaterial)
      pulse.position.z = 0.002
      group.add(pulse)

      const hit = new THREE.Mesh(hitGeometry, hitMaterial)
      hit.position.copy(pin.position)
      hit.userData.markerId = city.id
      group.add(hit)
      markerHitTargets.push(hit)

      const button = document.createElement('button')
      button.className = 'marker-button'
      button.type = 'button'
      button.setAttribute('aria-label', `Select ${city.name}`)
      button.setAttribute('aria-pressed', String(city.id === selectedMarkerId))
      markerLayer.appendChild(button)
      const handleClick = () => selectMarker(city.id)
      button.addEventListener('click', handleClick)
      buttonCleanup.push(() => button.removeEventListener('click', handleClick))

      markerRecords.push({
        city,
        group,
        pin,
        button,
        pulse,
        pulseMaterial,
        phase: index * 0.11,
        selected: city.id === selectedMarkerId,
      })
    }
    cities.forEach(createMarker)

    function selectMarker(markerId) {
      selectedMarkerId = markerId
      markerRecords.forEach((record) => {
        record.selected = record.city.id === markerId
        record.button.setAttribute('aria-pressed', String(record.selected))
      })
      emit('marker-select', markerId)
      /* Information-card behaviour intentionally remains unimplemented. */
    }

    /* ------------------------------------------------------------------
       City connection arcs
       ------------------------------------------------------------------ */

    const cityById = new Map(cities.map((city) => [city.id, city]))
    const connections = [
      ['new-york', 'london'],
      ['los-angeles', 'tokyo'],
      ['mexico-city', 'sao-paulo'],
      ['buenos-aires', 'london'],
      ['london', 'cairo'],
      ['cairo', 'mumbai'],
      ['singapore', 'sydney'],
    ]
    const routeMaterials = [0.22, 0.30].map((opacity) => new THREE.LineBasicMaterial({
      color: PALETTE.goldDeep,
      transparent: true,
      opacity,
      depthWrite: false,
      depthTest: true,
    }))
    const routeDotGeometry = new THREE.SphereGeometry(0.009, 10, 8)
    const routeDotMaterial = new THREE.MeshBasicMaterial({
      color: PALETTE.gold,
      transparent: true,
      opacity: 0.55,
      depthWrite: false,
    })
    const routeDotRecords = []

    function sphericalDirection(start, end, angle, sinAngle, t) {
      if (sinAngle < 0.0001) return start.clone().lerp(end, t).normalize()
      return start.clone()
        .multiplyScalar(Math.sin((1 - t) * angle) / sinAngle)
        .add(end.clone().multiplyScalar(Math.sin(t * angle) / sinAngle))
        .normalize()
    }

    function createRoute(startCity, endCity, index) {
      const start = latLngToVector3(startCity.lat, startCity.lng, 1).normalize()
      const end = latLngToVector3(endCity.lat, endCity.lng, 1).normalize()
      const angle = Math.acos(THREE.MathUtils.clamp(start.dot(end), -1, 1))
      const sinAngle = Math.sin(angle)
      const altitude = Math.min(0.22, 0.07 + angle * 0.085)
      const points = []
      for (let step = 0; step <= 76; step += 1) {
        const t = step / 76
        const radius = markerSurfaceRadius + 0.012 + Math.sin(Math.PI * t) * altitude
        points.push(sphericalDirection(start, end, angle, sinAngle, t).multiplyScalar(radius))
      }
      const curve = new THREE.CatmullRomCurve3(points)
      const route = new THREE.Line(
        new THREE.BufferGeometry().setFromPoints(curve.getPoints(96)),
        routeMaterials[index % routeMaterials.length],
      )
      route.frustumCulled = false
      routeSystem.add(route)

      if (index % 2 === 0) {
        const dot = new THREE.Mesh(routeDotGeometry, routeDotMaterial)
        routeSystem.add(dot)
        routeDotRecords.push({ curve, dot, offset: index * 0.17, speed: 0.022 + index * 0.001 })
      }
    }
    connections.forEach(([from, to], index) => createRoute(cityById.get(from), cityById.get(to), index))

    /* ------------------------------------------------------------------
       Independent decorative astrolabe orbits
       ------------------------------------------------------------------ */

    const orbitConfigurations = [
      { a: 3.88, b: 1.12, rx: -0.30, ry: 0.18, rz: 0.22, opacity: 0.13, coverage: 0.84, dashed: true, speed: 0.0037 },
      { a: 3.50, b: 1.64, rx: 0.54, ry: 0.46, rz: -0.18, opacity: 0.18, coverage: 1.00, dashed: false, speed: -0.0028 },
      { a: 3.02, b: 2.05, rx: -0.72, ry: 0.78, rz: 0.52, opacity: 0.16, coverage: 0.91, dashed: true, speed: 0.0046 },
      { a: 4.18, b: 0.72, rx: 0.18, ry: -0.56, rz: -0.36, opacity: 0.10, coverage: 0.74, dashed: true, speed: -0.0022 },
      { a: 2.92, b: 2.30, rx: 0.92, ry: 0.30, rz: 0.14, opacity: 0.20, coverage: 0.67, dashed: false, speed: 0.0030 },
      { a: 3.66, b: 1.02, rx: -1.02, ry: 0.66, rz: -0.40, opacity: 0.15, coverage: 0.88, dashed: true, speed: 0.0042 },
      { a: 3.20, b: 2.18, rx: 0.36, ry: 1.04, rz: 0.78, opacity: 0.09, coverage: 1.00, dashed: true, speed: -0.0035 },
      { a: 3.82, b: 1.47, rx: -0.54, ry: -0.84, rz: 0.48, opacity: 0.17, coverage: 0.78, dashed: false, speed: 0.0025 },
      { a: 3.04, b: 2.48, rx: 0.70, ry: -0.12, rz: -0.66, opacity: 0.12, coverage: 0.70, dashed: true, speed: -0.0040 },
    ]
    const orbitRecords = []
    const orbitDotGeometry = new THREE.SphereGeometry(0.011, 10, 8)
    const orbitDotMaterial = new THREE.MeshBasicMaterial({
      color: PALETTE.gold,
      transparent: true,
      opacity: 0.48,
      depthWrite: false,
    })

    function orbitPoint(config, angle) {
      return new THREE.Vector3(
        Math.cos(angle) * config.a,
        Math.sin(angle) * config.b,
        Math.sin(angle * 2) * 0.018,
      )
    }

    function createOrbit(config, index) {
      const group = new THREE.Group()
      group.rotation.set(config.rx, config.ry, config.rz)
      group.position.set(Math.sin(index * 1.8) * 0.045, Math.cos(index * 1.3) * 0.05, Math.sin(index) * 0.035)
      const startAngle = -Math.PI * 0.18 + index * 0.31
      const totalAngle = Math.PI * 2 * config.coverage
      const segments = Math.round(220 * config.coverage)
      const points = []
      for (let step = 0; step <= segments; step += 1) {
        points.push(orbitPoint(config, startAngle + totalAngle * (step / segments)))
      }
      const geometry = new THREE.BufferGeometry().setFromPoints(points)
      const material = config.dashed
        ? new THREE.LineDashedMaterial({
          color: index % 3 === 0 ? PALETTE.goldDeep : PALETTE.gold,
          transparent: true,
          opacity: config.opacity,
          dashSize: 0.035 + (index % 3) * 0.012,
          gapSize: 0.042 + (index % 2) * 0.018,
          depthWrite: false,
          depthTest: true,
        })
        : new THREE.LineBasicMaterial({
          color: PALETTE.gold,
          transparent: true,
          opacity: config.opacity,
          depthWrite: false,
          depthTest: true,
        })
      const line = new THREE.Line(geometry, material)
      if (config.dashed) line.computeLineDistances()
      group.add(line)

      const dots = []
      if (index % 2 === 0 || index === 7) {
        const dot = new THREE.Mesh(orbitDotGeometry, orbitDotMaterial)
        group.add(dot)
        dots.push({ mesh: dot, angle: startAngle + totalAngle * (0.24 + (index % 3) * 0.17), speed: 0.032 + index * 0.0015 })
      }
      orbitSystem.add(group)
      orbitRecords.push({ group, config, dots, speed: config.speed })
    }
    orbitConfigurations.forEach(createOrbit)

    /* ------------------------------------------------------------------
       Picking, animation and responsive framing
       ------------------------------------------------------------------ */

    const raycaster = new THREE.Raycaster()
    const pointer = new THREE.Vector2()
    const pointerDown = new THREE.Vector2()

    function onPointerDown(event) {
      pointerDown.set(event.clientX, event.clientY)
    }

    function onPointerUp(event) {
      const release = new THREE.Vector2(event.clientX, event.clientY)
      if (pointerDown.distanceTo(release) > 5) return
      const rect = renderer.domElement.getBoundingClientRect()
      pointer.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
      pointer.y = -((event.clientY - rect.top) / rect.height) * 2 + 1
      raycaster.setFromCamera(pointer, camera)
      const first = raycaster.intersectObjects([...markerHitTargets, landMesh, oceanMesh])[0]?.object
      if (first?.userData.markerId) selectMarker(first.userData.markerId)
    }

    renderer.domElement.addEventListener('pointerdown', onPointerDown)
    renderer.domElement.addEventListener('pointerup', onPointerUp)

    function pauseAutoRotation() {
      window.clearTimeout(autoRotateTimer)
      controls.autoRotate = false
    }

    function resumeAutoRotationLater() {
      window.clearTimeout(autoRotateTimer)
      if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
      autoRotateTimer = window.setTimeout(() => { controls.autoRotate = true }, AUTO_ROTATE_RESUME_DELAY)
    }

    controls.addEventListener('start', pauseAutoRotation)
    controls.addEventListener('end', resumeAutoRotationLater)

    const projected = new THREE.Vector3()
    const cameraWorld = new THREE.Vector3()
    const markerWorld = new THREE.Vector3()
    const normalWorld = new THREE.Vector3()
    const toCamera = new THREE.Vector3()

    function updateMarkerButtons() {
      const width = globeShell.clientWidth
      const height = globeShell.clientHeight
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
        record.button.hidden = !(facesCamera && onScreen)
        record.button.disabled = record.button.hidden
        if (!record.button.hidden) {
          record.button.style.left = `${(projected.x * 0.5 + 0.5) * width}px`
          record.button.style.top = `${(-projected.y * 0.5 + 0.5) * height}px`
        }
      })
    }

    function updateMarkers(elapsed) {
      markerRecords.forEach((record) => {
        record.group.scale.setScalar(responsiveMarkerScale)
        if (!record.selected) {
          record.pulse.visible = false
          record.pin.scale.setScalar(1)
          return
        }
        record.pulse.visible = true
        const progress = (elapsed * 0.18 + record.phase) % 1
        record.pulse.scale.setScalar(1 + progress * 2.3)
        record.pulseMaterial.opacity = Math.pow(1 - progress, 2.1) * 0.25
        record.pin.scale.setScalar(1 + Math.sin(elapsed * 1.9) * 0.026)
      })
    }

    const animationPoint = new THREE.Vector3()
    function updateRoutes(elapsed) {
      routeDotRecords.forEach((record) => {
        record.curve.getPointAt((elapsed * record.speed + record.offset) % 1, animationPoint)
        record.dot.position.copy(animationPoint)
      })
    }

    function updateOrbits(delta) {
      orbitRecords.forEach((record) => {
        record.group.rotation.y += record.speed * delta
        record.dots.forEach((dotRecord) => {
          dotRecord.angle += dotRecord.speed * delta
          dotRecord.mesh.position.copy(orbitPoint(record.config, dotRecord.angle))
        })
      })
    }

    function resize() {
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
      responsiveMarkerScale = THREE.MathUtils.clamp(desiredDiameter / 850, 0.72, 1.08)
      renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.75))
      renderer.setSize(width, height, false)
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
      const delta = Math.min((now - previousTime) / 1000, 0.05)
      previousTime = now
      elapsedTime += delta
      controls.update(delta)
      updateMarkers(elapsedTime)
      updateRoutes(elapsedTime)
      updateOrbits(delta)
      updateMarkerButtons()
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
      worldRequest.abort()
      resizeObserver.disconnect()
      window.removeEventListener('resize', resize)
      renderer.domElement.removeEventListener('pointerdown', onPointerDown)
      renderer.domElement.removeEventListener('pointerup', onPointerUp)
      controls.removeEventListener('start', pauseAutoRotation)
      controls.removeEventListener('end', resumeAutoRotationLater)
      controls.dispose()
      buttonCleanup.forEach((remove) => remove())
      markerLayer.replaceChildren()

      const disposedTextures = new Set()
      const disposedMaterials = new Set()
      const disposedGeometries = new Set()
      scene.traverse((object) => {
        if (object.geometry && !disposedGeometries.has(object.geometry)) {
          disposedGeometries.add(object.geometry)
          object.geometry.dispose()
        }
        const materials = Array.isArray(object.material) ? object.material : [object.material]
        materials.forEach((material) => {
          if (!material || disposedMaterials.has(material)) return
          disposedMaterials.add(material)
          disposeMaterial(material, disposedTextures)
        })
      })
      renderer.dispose()
      renderer.forceContextLoss()
    }

    disposeScene = cleanup
    })

    onBeforeUnmount(() => {
      disposeScene()
    })
</script>
