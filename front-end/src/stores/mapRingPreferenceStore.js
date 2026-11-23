import { ref } from 'vue'
import { defineStore } from 'pinia'

const STORAGE_KEY = 'map-rings-visible'

function readSavedPreference() {
  if (typeof window === 'undefined') return true
  try {
    return window.localStorage.getItem(STORAGE_KEY) !== 'false'
  } catch {
    return true
  }
}

export const useMapRingPreferenceStore = defineStore(
  'mapRingPreference',
  () => {
    const showRings = ref(readSavedPreference())
    function setRings(visible) {
      showRings.value = Boolean(visible)
      try {
        window.localStorage.setItem(STORAGE_KEY,String(showRings.value),)
      } catch {
      }
    }
    function toggleRings() {
      setRings(!showRings.value)
    }
    return {showRings, setRings, toggleRings,}
  },
)