<script setup>
import {ref} from 'vue';
import { useUserCardStore } from '@/stores/userCardStore';
import { useRouter } from 'vue-router';

const router = useRouter();
const userCardStore=useUserCardStore();

function jumpToUserPage(){
    router.push('/userProfile');
}

//dragging
const userCard = ref(null);

const userCardStyle = ref({ top: '70px', right: '100px'});

const startDrag = (event) => {
    if (event.target.closest('input') ||event.target.closest('button')) 
        return;

    const rect = userCard.value.getBoundingClientRect();

    const startX = event.clientX;
    const startY = event.clientY;

    const startLeft = rect.left;
    const startTop = rect.top;

    // first time dragging
    userCardStyle.value = {
        left: `${startLeft}px`,
        top: `${startTop}px`
    };

    const onMouseMove = (event) => {
        const dx = event.clientX - startX;
        const dy = event.clientY - startY;

        userCardStyle.value = {left: `${startLeft + dx}px`, top: `${startTop + dy}px`};
    };

    const onMouseUp = () => {
        document.removeEventListener('mousemove', onMouseMove);
        document.removeEventListener('mouseup', onMouseUp);
    };

    document.addEventListener('mousemove', onMouseMove);
    document.addEventListener('mouseup', onMouseUp);
};


</script>

<template>
    <div ref="userCard" class="userCard" :style="userCardStyle" @mousedown="startDrag" v-if="userCardStore.userCardVisible">
        <button class="closeCard" @click="userCardStore.closeUserCard()"><el-icon><Close /></el-icon></button>

        <div class="basicInfo">
            <!-- <img src="" alt=""> -->
            <img src="https://pic9.iqiyipic.com/image/20260306/1d/6d/p_9000000001014605_m_601_m4.jpg" alt="user avatar">
            <div class="textInfo">
                <div class="textInfoOneRow">
                    <div class="username">Zhang Linghe</div>
                    <button class="userSettingButton" @click="jumpToUserPage()"><el-icon><Tools /></el-icon></button>
                </div>
                <div class="textInfoOneRow">
                    <div class="city">City</div>
                    &nbsp·&nbsp 
                    <div class="country">Country</div>
                </div>
                <div class="bio">Bio</div>
            </div>
        </div>

        <div class="achievement">
            <div class="achievementCard">
                <div class="achievementIcon"><el-icon><GoldMedal /></el-icon></div>
                <div class="num">7</div>
                <div class="description">Times Featured as Main Image</div>
            </div>

            <div class="achievementCard">
                <div class="achievementIcon"><el-icon><OfficeBuilding /></el-icon></div>
                <div class="num">7</div>
                <div class="description">Buildings Contributed</div>
            </div>

             <div class="achievementCard">
                <div class="achievementIcon"><el-icon><Picture /></el-icon></div>
                <div class="num">7</div>
                <div class="description">Images Contributed</div>
            </div>

            <div class="achievementCard">
                <div class="achievementIcon"><el-icon><ChatLineSquare /></el-icon></div>
                <div class="num">7</div>
                <div class="description">Comments Posted</div>
            </div>

            <div class="achievementCard">
                <div class="achievementIcon"><el-icon><Star /></el-icon></div>
                <div class="num">7</div>
                <div class="description">Buildings Saved</div>
            </div> 

            <div class="achievementCard">
                <div class="achievementIcon">
                    <img src="https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/Heart%20icon%20for%20UserCard.png" alt="like-heart Icon">
                </div>
                <div class="num">7</div>
                <div class="description">Photos Liked</div>
            </div>
        </div>

    </div>
</template>

<style scoped>
    .userCard{
        position: fixed;
        width: 380px;
        height: 420px;
        background-color: #FAF6F0;
        border:1.5px solid #E7DDD0;
        border-radius: 10px;

        display: flex;
        flex-direction: column;
        z-index: 1000;
    }

    .closeCard{
        all: unset;
        height: 15px;
        width: 15px;
        border-radius: 7.5px;
        background-color: #2A201214;

        color:#8A7D70;
        font-size: 14px;
        text-align: center;

        align-self: flex-end;
        margin-right: 10px;
        margin-top: 5px;
    }

    .basicInfo{
        align-self: center;
        width: 75%;
        margin-top: 15px;

        display: flex;
        align-items: center;
    }

    .basicInfo img{
        width: 70px;
        height: 70px;
        object-fit: cover;
        border:2px solid #E0D5C3;
        border-radius: 35px;
    }

    .basicInfo .textInfo{
        margin-left: 10px;
    }


    .basicInfo .textInfo .textInfoOneRow{
        display: flex;
        align-items: center;
    }

    .basicInfo .textInfo .textInfoOneRow .username{
        font-family: "Inria Serif", serif;
        font-size: 15px;
        color:#7A6A54;
        font-weight: 700;
    }

    .basicInfo .textInfo .textInfoOneRow .userSettingButton{
        all: unset;
        width: 14px;
        height: 14px;
        margin-left: 10px;

        color:#7A6A54;
        font-size: 17px;
    }

    .basicInfo .textInfo .textInfoOneRow .city,
    .basicInfo .textInfo .textInfoOneRow .country,
    .basicInfo .textInfo .textInfoOneRow,
    .basicInfo .textInfo .bio{
        font-family: "Inria Serif", serif;
        font-size: 10px;
        color:#7A6A54;
    }

    .achievement{
        margin-left: 30px;
        margin-top: 25px;
    }

    .achievement .achievementCard{
        height: 33px;
        width: 250px;
        margin-bottom: 10px;
        border:1px solid #E0D5C3;
        background-color: #FFFDF8;
        border-radius: 10px;

        display: flex;
        align-items: center;
    }

    .achievement .achievementCard .achievementIcon{
        padding-top: 2px;
        height: 22px;
        width: 22px;
        margin-left: 5px;
        margin-right: 5px;

        color:#000000;
        text-align: center;
        font-size: 20px;
    }

    .achievement .achievementCard .achievementIcon img{
        height: 100%;
        width: 100%;
        object-fit: cover;
    }

    .achievement .achievementCard .num{
        font-family: "Inria Serif", serif;
        font-size: 20px;
        color:#2B2620;
        font-weight: 700;
    }

    .achievement .achievementCard .description{
        font-family: "Inria Serif", serif;
        font-size: 10px;
        color:#7A6A54;
        margin-left: 5px;
    }
</style>