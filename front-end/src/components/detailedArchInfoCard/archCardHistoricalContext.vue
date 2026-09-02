<script setup>
const props = defineProps({
    arch: {
        type: Object,
        required: true
    }
});

</script>

<template>
    <div class="historicalContext">
        <div class="timeline">
            <div 
                class="timelineItem"
                v-for="item in props.arch.historicalContextList"
                :key="item.id"
            >
                <div class="timelineDot"></div>
                <div class="timelineContent">
                    <h3>{{item.year}}</h3>
                    <p>{{ item.historicalContext }}</p>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
    .historicalContext{
        height: 461px;
        width: 316px;
        padding: 20px 10px 30px 20px;
        margin-bottom: 10px;
        display: flex;
        flex-direction: column;
        position: relative;

        overflow-y: auto;
        scrollbar-color:#C8BBA8 transparent;
    }

    .timeline {
        position: relative;
    }

    .timeline::before {
        content: "";
        position: absolute;
        left: 12px;
        top:0;
        bottom: 0;

        width: 1.5px;
        background-color: #C8B89A;
    }

    .timelineItem {
        position: relative;
        display: flex;
        margin-bottom: 15px;
    }

    .timelineItem .timelineDot {
        position: absolute;
        left: 7.6px;
        top: 20px;

        width: 10px;
        height: 10px;

        border-radius: 50%;
        background-color: #B8922A;
    }

    .timelineItem .timelineContent{
        margin-left: 25px;
        margin-top: 8px;
    }

    .timelineItem .timelineContent h3 {
        margin: 0;
        font-family: 'Inria Serif', serif;
        font-size: 11px;
        font-weight: 700;
        color: #2A2018;
    }

    .timelineItem .timelineContent p {
        margin: 2px 0 0;
        font-family: 'Inria Serif', serif;
        font-size: 11px;
        line-height: 1.15;
        color: #6A5848;
    }   


</style>