<script setup>
import { ref } from 'vue'

const images = ref([
    {
        id: 1,
        url: 'https://i.mydramalist.com/73RzON_2f.png',
        orientation: ''
    },
    {
        id: 2,
        url: 'https://i.mydramalist.com/73RzON_2f.png',
        orientation: ''
    },
    {
        id: 3,
        url: 'https://images.prestigeonline.com/wp-content/uploads/sites/6/2026/04/22184017/zhang-linghe-dramas-bio-3-1600x900.jpeg',
        orientation: ''
    },
    {
        id: 4,
        url: 'https://images.prestigeonline.com/wp-content/uploads/sites/6/2026/04/22184017/zhang-linghe-dramas-bio-3-1600x900.jpeg',
        orientation: ''
    },
    {
        id: 5,
        url: 'https://i.mydramalist.com/73RzON_2f.png',
        orientation: ''
    },
])

function handleImageLoad(event, image) {
    const img = event.target

    const width = img.naturalWidth
    const height = img.naturalHeight
    const ratio = width / height

    console.log(
        image.id,
        width,
        height,
        ratio
    )

    if (ratio >= 1.15) {
        image.orientation = 'landscape'
    } else if (ratio <= 0.87) {
        image.orientation = 'portrait'
    } else {
        image.orientation = 'square'
    }
}
</script>

<template>
    <div class="gallery">
        <div
            v-for="image in images"
            :key="image.id"
            class="imageBox"
            :class="image.orientation"
        >
            <img
                :src="image.url"
                alt=""
                @load="handleImageLoad($event, image)"
            >
        </div>
    </div>
</template>

<style scoped>
.gallery {
    height: 461px;
    width: 316px;

    padding: 15px 12px;

    box-sizing: border-box;

    display: flex;
    flex-direction: row;
    flex-wrap: wrap;

    column-gap: 12px;
    row-gap: 20px;

    align-content: flex-start;
    align-items: flex-start;

    overflow-y: auto;

    scrollbar-color: #C8BBA8 transparent;
}


/* 通用图片框 */
.imageBox {
    overflow: hidden;
    border-radius: 8px;

    flex-grow: 0;
    flex-shrink: 0;

    box-sizing: border-box;
}


/* 横图：一整行 */
.imageBox.landscape {
    width: 100%;
    aspect-ratio: 16 / 9;
}


/* 竖图：一行放两个 */
.imageBox.portrait {
    width: calc((100% - 12px) / 2);
    aspect-ratio: 3 / 4;
}


/* 方图：同样一行放两个 */
.imageBox.square {
    width: calc((100% - 12px) / 2);
    aspect-ratio: 1 / 1;
}


/* 图片本身 */
.imageBox img {
    width: 100%;
    height: 100%;

    object-fit: cover;

    display: block;
}
</style>