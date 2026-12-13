import * as THREE from 'three'

const atlasUrl = '/textures/globe/country-hover-ids.png'
const namesUrl = '/textures/globe/country-hover-names.json'

function readPixels(image, width, height) {
  const canvas = document.createElement('canvas')
  canvas.width = width
  canvas.height = height
  const context = canvas.getContext('2d', { willReadFrequently: true })
  context.drawImage(image, 0, 0, width, height)
  const pixels = context.getImageData(0, 0, width, height).data
  canvas.width = canvas.height = 0
  return pixels
}

function rasterOffset(u, v, width, height) {
  return 4 * (
    Math.min(height - 1, Math.floor(v * height)) * width + Math.floor(u * width)
  )
}

function toRasterUv(point, uv) {
  const longitude = Math.atan2(point.z, -point.x) / (2 * Math.PI)
  uv.x = (longitude + 1) % 1
  uv.y = Math.acos(THREE.MathUtils.clamp(point.y / point.length(), -1, 1)) / Math.PI
  return uv
}

export function createCountryHover({
  canvas, camera, land, radius, signal, onName,
}) {
  const countryId = { value: 0 }
  const atlasTexture = { value: null }
  const { alphaMap, displacementMap, displacementScale } = land.material
  const highlightOpacity = 0.35
  const material = new THREE.MeshStandardMaterial({
    color: '#8b7136',
    roughness: 1,
    transparent: true,
    opacity: highlightOpacity,
    alphaMap,
    // Alpha testing happens after opacity is applied to the land mask.
    alphaTest: land.material.alphaTest * highlightOpacity,
    displacementMap,
    displacementScale,
    depthWrite: false,
    polygonOffset: true,
    polygonOffsetFactor: -1.5,
    toneMapped: false,
  })

  material.onBeforeCompile = (shader) => {
    shader.uniforms.countryId = countryId
    shader.uniforms.countryAtlas = atlasTexture
    shader.vertexShader = 'varying vec2 vCountryUv;\n' + shader.vertexShader.replace(
      '#include <uv_vertex>',
      '#include <uv_vertex>\nvCountryUv = uv;',
    )
    shader.fragmentShader = `
      uniform sampler2D countryAtlas;
      uniform float countryId;
      varying vec2 vCountryUv;
    ` + shader.fragmentShader.replace('#include <alphatest_fragment>', `
      #include <alphatest_fragment>
      vec2 code = floor(texture2D(countryAtlas, vCountryUv).rg * 255.0 + 0.5);
      if (abs(code.r + code.g * 256.0 - countryId) > 0.5) discard;
    `)
  }
  material.customProgramCacheKey = () => 'architecture-country-hover'

  const highlight = new THREE.Mesh(land.geometry, material)
  highlight.renderOrder = land.renderOrder
  highlight.visible = false
  land.add(highlight)

  const raycaster = new THREE.Raycaster()
  const inverse = new THREE.Matrix4()
  const ndc = new THREE.Vector2()
  const ray = new THREE.Ray()
  const outer = new THREE.Sphere(new THREE.Vector3(), radius + displacementScale + 0.002)
  const inner = new THREE.Sphere(new THREE.Vector3(), radius)
  const near = new THREE.Vector3()
  const far = new THREE.Vector3()
  const point = new THREE.Vector3()
  const uv = new THREE.Vector2()
  const terrainWidth = 1024
  const terrainHeight = 512

  let loading = false
  let atlas = null
  let terrain = null
  let pointer = null
  let lastSample = -Infinity

  async function loadAtlas() {
    loading = true

    try {
      const image = new Image()
      image.src = atlasUrl
      const [names] = await Promise.all([
        fetch(namesUrl, { signal }).then((response) => {
          if (!response.ok) throw new Error('Country names could not be loaded')
          return response.json()
        }),
        image.decode(),
      ])
      if (signal.aborted) return

      const { naturalWidth: width, naturalHeight: height } = image
      const pixels = readPixels(image, width, height)
      const ids = new Uint16Array(width * height)
      for (let i = 0; i < ids.length; i += 1) {
        ids[i] = pixels[i * 4] + pixels[i * 4 + 1] * 256
      }

      terrain = readPixels(displacementMap.image, terrainWidth, terrainHeight)
      const texture = new THREE.Texture(image)
      texture.minFilter = THREE.NearestFilter
      texture.magFilter = THREE.NearestFilter
      texture.generateMipmaps = false
      texture.needsUpdate = true
      atlasTexture.value = texture
      atlas = { width, height, names, ids }
    } catch (error) {
      if (!signal.aborted) console.warn('Unable to load country hover data', error)
    }
  }

  function distanceToSurface(distance) {
    ray.at(distance, point)
    toRasterUv(point, uv)
    const offset = rasterOffset(uv.x, uv.y, terrainWidth, terrainHeight)
    return point.length() - radius - (terrain[offset] / 255) * displacementScale
  }

  function pickCountry() {
    const bounds = canvas.getBoundingClientRect()
    if (!bounds.width || !bounds.height) return 0

    ndc.set(
      (pointer[0] - bounds.left) * 2 / bounds.width - 1,
      1 - (pointer[1] - bounds.top) * 2 / bounds.height,
    )
    if (Math.abs(ndc.x) > 1 || Math.abs(ndc.y) > 1) return 0

    camera.updateWorldMatrix(true, false)
    land.updateWorldMatrix(true, false)
    raycaster.setFromCamera(ndc, camera)
    inverse.copy(land.matrixWorld).invert()
    ray.copy(raycaster.ray).applyMatrix4(inverse)
    if (!ray.intersectSphere(outer, near)) return 0

    const start = ray.origin.distanceTo(near)
    const end = ray.intersectSphere(inner, far)
      ? ray.origin.distanceTo(far)
      : -ray.origin.dot(ray.direction)

    let left = start
    for (let step = 1; step <= 12; step += 1) {
      let right = THREE.MathUtils.lerp(start, end, step / 12)
      if (distanceToSurface(right) > 1e-6) {
        left = right
        continue
      }

      for (let iteration = 0; iteration < 6; iteration += 1) {
        const middle = (left + right) / 2
        if (distanceToSurface(middle) > 0) left = middle
        else right = middle
      }

      ray.at(right, point)
      toRasterUv(point, uv)
      const offset = rasterOffset(uv.x, uv.y, atlas.width, atlas.height) / 4
      return atlas.ids[offset]
    }

    return 0
  }

  function show(id) {
    if (id === countryId.value) return
    countryId.value = id
    highlight.visible = Boolean(id)
    onName(atlas?.names[id] || '')
  }

  return {
    move(event) {
      pointer = event.pointerType === 'touch' || event.buttons
        ? null
        : [event.clientX, event.clientY]
    },
    clear() {
      pointer = null
      show(0)
    },
    update(now, enabled) {
      if (!pointer || !enabled) {
        show(0)
        return
      }
      if (!atlas) {
        if (!loading && displacementMap.image) void loadAtlas()
        return
      }
      if (now - lastSample < 60) return
      lastSample = now
      show(pickCountry())
    },
    dispose() {
      highlight.removeFromParent()
      material.dispose()
      atlasTexture.value?.dispose()
      atlasTexture.value = null
      atlas = terrain = null
    },
  }
}
