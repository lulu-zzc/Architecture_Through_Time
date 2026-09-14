<script setup>
import { computed } from 'vue'

import ByzantineDot from '@/components/notGlowDot/byzantineDot.vue';
import AncientDot from '@/components/notGlowDot/ancientDot.vue';
import GothicDot from '@/components/notGlowDot/gothicDot.vue';
import RenaissanceDot from '@/components/notGlowDot/renaissanceDot.vue';
import BaroqueDot from '@/components/notGlowDot/baroqueDot.vue';
import ModernDot from '@/components/notGlowDot/modernDot.vue';

defineOptions({
  name: 'NotGlowDot'
})

const props = defineProps({
    // 1 Renaissance
    // 2 Modern
    // 3 Gothic
    // 4 Byzantine
    // 5 Baroque
    // 6 Ancient
    type: {
        type: Number,
        default: '1'
    }
})

const dotComponents = {
  1: RenaissanceDot,
  2: ModernDot,
  3: GothicDot,
  4: ByzantineDot,
  5: BaroqueDot,
  6: AncientDot
}

const currentDot = computed(() => {
  return dotComponents[props.type] ?? 1
})
</script>

<template>
  <component :is="currentDot" />
</template>