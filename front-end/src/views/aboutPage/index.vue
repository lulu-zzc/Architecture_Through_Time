<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();
function jumpBack(){
    router.push('/home');
}

const sourceColumns = [
    [
        "Unsplash (images.unsplash.com).",
        "Figma (figma.com). ",
    ]
]

const globeSourceColumns = [
    [
        "Terrain elevation: NOAA National Centers for Environmental Information (2022), ETOPO 2022 15 Arc-Second Global Relief Model. https://doi.org/10.25921/fd45-gt74.",
        "Country boundaries and rivers: Natural Earth, 1:10 million Admin 0 Boundary Lines and Rivers + Lake Centerlines datasets. Public domain. https://www.naturalearthdata.com/.",
        "Surface material: White Plaster 02 by Rob Tuytel, provided by Poly Haven under CC0. https://polyhaven.com/a/white_plaster_02.",
    ]
]
</script>

<template>
    <body>
        <button @click="jumpBack()"><el-icon><DArrowLeft /></el-icon></button>
        <div class="header">
            <img src='@/assets/websiteLogo.png' alt="architecture through time logo">
            <div class="title">About Architecture Through Time</div>
            <div class="subtitle">We are dedicated to making the history of architecture accessible and engaging through an</div>
            <div class="subtitle">interactive map-based journey across time and the world.</div>
        </div>

        <div class="contactUs">
            <div class="title">Contact Us</div>
            <div class="subtitle">Reach out for questions, feedback or collaborations</div>
            
            <div class="contactLine">
                <div class="contactCard">
                    <div class="contactLogo"><el-icon><Message /></el-icon></div>
                    <div class="contactInfo">
                        <div class="contactName">EMAIL</div>
                        <a class="info" href="mailto:architecturesthroughtime@gmail.com">architecturesthroughtime@gmail.com</a>
                    </div>  
                </div>

                <div class="contactCard">
                    <div class="contactLogo">
                        <img src="@/assets/instagramLogo.png" alt="Instagram Logo">
                    </div>
                    <div class="contactInfo">
                        <div class="contactName">INSTAGRAM</div>
                        <a class="info" href="https://www.instagram.com/architecture.through.time/">architecture.through.time</a>
                    </div>  
                </div>
            </div>

            <div class="contactLine">
                <div class="contactCard">
                    <div class="contactLogo"><el-icon><Phone /></el-icon></div>
                    <div class="contactInfo">
                        <div class="contactName">PHONE</div>
                        <div class="info">+1 425-832-0288</div>
                    </div>  
                </div>
                
                <div class="contactCard">
                    <div class="contactLogo" aria-hidden="true">
                        <img src="@/assets/github-mask-gold.svg" alt="">
                    </div>
                    <div class="contactInfo">
                        <div class="contactName">GITHUB</div>
                        <a
                            class="info github"
                            href="https://github.com/lulu-zzc/Architecture_Through_Time"
                            target="_blank"
                            rel="noopener noreferrer"
                        >
                            View on GitHub ↗
                        </a>
                    </div>
                </div>
            </div>

            <div class="responseCard" role="note" aria-labelledby="responseTitle">
                <el-icon class="responseCard__icon" aria-hidden="true"><Clock /></el-icon>

                <div>
                    <div id="responseTitle" class="responseCard__title">How we respond</div>
                    <p class="responseCard__text">
                        Email is the preferred method of contact for all non-urgent inquiries.
                        We will respond to emails within three business days. Phone availability
                        is limited, but we will make every effort to return missed calls as soon
                        as possible.
                    </p>
                </div>
            </div>
        </div>

        <div class="ourTeam">
            <div class="title">Our Team</div>
            <div class="subtitle">Reach out for questions, feedback or collaborations</div>
            
            <div class="teamLine">
                <div class="teamCard">
                    <img src="https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/LuluZhang.jpg" alt="Architecture Through Time Web Developer Zhouchang Zhang">

                    <div class="teamInfo">
                        <div class="empName">Zhouchang (Lulu) Zhang</div>
                        <div class="empJob">Frontend and backend coder</div>
                        <a class="empContact" href="mailto:zlulu10772@gmail.com">zlulu10772@gmail.com</a>
                        <div class="empFunc">Responsible for the code, interactive features, dev.</div>
                    </div>
                </div>

                <div class="teamCard">
                    <img src="https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/WillaZhou.png" alt="Architecture Through Time Web Developer Xiyuan Zhou">

                    <div class="teamInfo">
                        <div class="empName">Xiyuan (Willa) Zhou</div>
                        <div class="empJob">UI designer and data analyst</div>
                        <a class="empContact" href="mailto:willaxiyuanzhou@gmail.com">willaxiyuanzhou@gmail.com</a>
                        <div class="empFunc">Responsible for visual design, user experience, data.</div>
                    </div>
                </div>
            </div>
        </div>

        <div class="dataSource">
            <div class="title">Credits and Data Sources</div>

            <div class="sourceInfo">
                <ul
                    v-for="(column, columnIndex) in sourceColumns"
                    :key="columnIndex"
                    class="sourceColumn"
                >
                    <li v-for="source in column" :key="source">
                        {{ source }}
                    </li>
                </ul>
            </div>
        </div>

        <div class="dataSource">
            <div class="title">Globe Data and Materials</div>

            <div class="sourceInfo">
                <ul
                    v-for="(column, columnIndex) in globeSourceColumns"
                    :key="columnIndex"
                    class="sourceColumn"
                >
                    <li v-for="source in column" :key="source">
                        {{ source }}
                    </li>
                </ul>
            </div>
        </div>

        <section class="dataSource map-labels-note" aria-labelledby="map-labels-heading">
            <h2 id="map-labels-heading" class="title">Map Labels and Boundaries</h2>
            <p>
                The labels and boundaries shown are for geographic reference and are not
                intended as statements about sovereignty or political status.
            </p>
        </section>

        <div class="terms">
            <a href="/terms" target="_blank" rel="noopener noreferrer">Terms of Service</a>
            <a href="/privacy" target="_blank" rel="noopener noreferrer">Privacy Policy</a>
            <a href="mailto:architecturesthroughtime@gmail.com">Contact</a>
        </div>
    </body>

</template>

<style scoped>
body {
    box-sizing: border-box;
    width: 100%;
    min-height: 100vh;
    height: auto;
    padding: 0 24px 40px;
    background-color: #FAF7F2;
    display: flex;
    flex-direction: column;
    align-items: center;
}

button{
    all:unset;
    align-self: flex-end;
    margin-top: 10px;
    background-color: #F4EEE3;
    border: 1.5px solid #E0D5C3;
    height: 22px;
    width: 22px;
    border-radius: 5px;

    color:#B8922A;
    font-size: 20px;
    text-align: center;
    padding-top: 2.5px;
}

.header{
    display: flex;
    flex-direction: column;
    align-items: center;
    /* padding: 10px 0 20px; */
    padding-bottom: 20px;
}

.header img{
    width: 61px;
    height: 60px;
    object-fit: cover;
}

.header .title{
    color: #46362A;
    font-family: 'Inria Serif', sans-serif;
    font-size: 23px;
    font-weight: 700;
    margin-bottom: 20px;
}

.header .subtitle{
    color: #5A5247;
    font-family: 'Inria Serif', sans-serif;
    font-size: 18px;
}

.contactUs{
    margin-top: 15px;
    display: flex;
    flex-direction: column;
    width: 700px;
}

.contactUs .title,
.ourTeam .title,
.dataSource .title{
    color: #2B2620;
    font-family: 'Inria Serif', sans-serif;
    font-size: 22px;
    font-weight: 700;
}

.contactUs .subtitle,
.ourTeam .subtitle,
.dataSource .subtitle{
    color: #8A7D70;
    font-family: 'Inria Serif', sans-serif;
    font-size: 12px;
}

.contactUs .contactLine{
    display: flex;
    justify-content: space-between;
    margin: 10px 0;
}

.contactUs .contactCard{
    width: 340px;
    height: 48px;
    background-color: #F9F5EE;
    border: 1px solid #EDE8E0;
    border-radius: 10px;

    display: flex;
    align-items: center;
}

.contactUs .contactCard .contactLogo{
    width: 27px;
    height: 27px;
    border:1px solid #E0D5C3;
    background-color: #F4EEE3;
    border-radius: 5px;
    margin: 0 10px 0 20px;

    color:#B8922A;
    font-size: 20px;
    text-align: center;
    padding-top: 2.5px;
}

.contactUs .contactCard .contactLogo img{
    width: 90%;
    height: 90%;
    object-fit: cover;
}

.contactUs .contactCard .contactInfo .contactName{
    color: #8A7D70;
    font-family: 'Inria Serif', sans-serif;
    font-size: 12px;
}

.contactUs .contactCard .contactInfo .info{
    color: #2A2018;
    font-family: 'Inria Serif', sans-serif;
    font-size: 15px;
}

.contactUs .contactCard .contactInfo .info.github {
    font-size: 13.5px;
}

.ourTeam{
    margin-top: 20px;
    display: flex;
    flex-direction: column;
    width: 700px;
}

.ourTeam .teamLine{
    display: flex;
    justify-content: space-between;
    margin: 20px 0;
}

.ourTeam .teamCard{
    width: 332px;
    height: 100px;
    background-color: #F9F5EE;
    border:1px solid #EDE8E0;
    border-radius: 10px;

    display: flex;
    align-items: center;
}

.ourTeam .teamCard img{
    display: block;
    height: 80px;
    width: 80px;
    object-fit: cover;
    border:2px solid #E0D5C3;
    border-radius: 40px;

    margin-left:20px;
    margin-right: 10px;
    object-position: center 15%;
}

.ourTeam .teamCard .teamInfo .empName{
    color: #2A2018;
    font-family: 'Inria Serif', sans-serif;
    font-size: 15px;
}

.ourTeam .teamCard .teamInfo .empJob{
    color: #B8922A;
    font-family: 'Inria Serif', sans-serif;
    font-size: 11px;
}

.ourTeam .teamCard .teamInfo .empFunc,
.ourTeam .teamCard .teamInfo .empContact{
    color: #6A5848;
    font-family: 'Inria Serif', sans-serif;
    font-size: 11px;
    width: 172px;
}

.dataSource {
    width: min(700px, calc(100vw - 80px));
    margin-top: 28px;
}

.dataSource .sourceInfo {
    margin-top: 12px;
    margin-bottom: 12px;
}

.dataSource .sourceColumn {
    margin: 0;
    padding: 0;
    list-style: none;
}

.dataSource .sourceColumn li {
    position: relative;
    margin: 6px 0;
    padding-left: 12px;
    color: #5D4B3C;
    font-family: 'Inria Serif', sans-serif;
    font-size: 14px;
    line-height: 1.35;
    overflow-wrap: anywhere;
}

.dataSource .sourceColumn li::before {
    content: '•';
    position: absolute;
    left: 0;
}

@media (max-width: 850px) {
    .dataSource {
        width: min(700px, calc(100vw - 40px));
    }

    .dataSource .sourceInfo {
        grid-template-columns: 1fr;
        gap: 0;
    }
}

.terms{
    margin-top: 80px;
    margin-bottom: 150px;
    width: 100%;
    display: flex;
    justify-content: center;
}

.terms a{
    display: block;
    color: #7B6957;
    font-family: 'Inter', sans-serif;
    font-size: 12px;
    width: 200px;
    text-align: center;
}

.terms a:nth-child(1),
.terms a:nth-child(2){
    border-right:1.5px solid #D7C9B4;
}

.contactUs .responseCard {
    box-sizing: border-box;
    display: flex;
    gap: 8px;
    width: 100%;
    margin-top: 4px;
    padding: 12px 16px;
    background: #F6EFDF;
    border: 1px solid #e7d9b8;
    border-left: 3px solid #b8922a;
    border-radius: 11px;
}

.contactUs .responseCard__icon {
    flex: none;
    margin-top: 2px;
    color: #2b2620;
    font-size: 19px;
}

.contactUs .responseCard__title {
    color: #2b2620;
    font-family: 'Inria Serif', serif;
    font-size: 15px;
    font-weight: 700;
    line-height: 1.2;
}

.contactUs .responseCard__text {
    margin: 5px 0 0;
    color: #7b6957;
    font-family: 'Inria Serif', serif;
    font-size: 13px;
    line-height: 1.25;
}

.map-labels-note .title {
    margin: 0;
}

.map-labels-note p {
    margin: 12px 0 0;
    color: #5D4B3C;
    font-family: 'Inria Serif', serif;
    font-size: 14px;
    line-height: 1.5;
}
</style>