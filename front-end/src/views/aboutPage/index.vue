<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();
function jumpBack(){
    router.push('/home');
}
</script>

<template>
    <body>
        <button @click="jumpBack()"><el-icon><DArrowLeft /></el-icon></button>
        <div class="header">
            <img src='https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/website%20logo.png' alt="architecture through time logo">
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
                        <div class="info">hhh@hhh.com</div>
                    </div>  
                </div>

                <div class="contactCard">
                    <div class="contactLogo">
                        <img src="https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/Instagram%20logo.png" alt="Instagram Logo">
                    </div>
                    <div class="contactInfo">
                        <div class="contactName">INSTAGRAM</div>
                        <div class="info">hhh@hhh.com</div>
                    </div>  
                </div>
            </div>

            <div class="contactLine">
                <div class="contactCard">
                    <div class="contactLogo"><el-icon><Phone /></el-icon></div>
                    <div class="contactInfo">
                        <div class="contactName">PHONE</div>
                        <div class="info">hhh@hhh.com</div>
                    </div>  
                </div>
            </div>
        </div>

        <div class="ourTeam">
            <div class="title">Our Team</div>
            <div class="subtitle">Reach out for questions, feedback or collaborations</div>
            
            <div class="teamLine">
                <div class="teamCard">
                    <img src="data:image/jpeg;base64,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" alt="">
                    <!-- <img src="" alt=""> -->

                    <div class="teamInfo">
                        <div class="empName">Zhouchang (Lulu) Zhang</div>
                        <div class="empJob">Frontend and backend coder</div>
                        <div class="empContact">hhh@hhh.com</div>
                        <div class="empFunc">Responsible for the code, interactive features, dev.</div>
                    </div>
                </div>

                <div class="teamCard">
                    <img src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQOkM7IGsL3Pa55TwSzo7Gq4S_5ufOIOHGHCQ6uj5RiYjJFlOxzQvkRtpMO&s=10" alt="">
                    <!-- <img src="" alt=""> -->

                    <div class="teamInfo">
                        <div class="empName">Xiyuan (Willa) Zhou</div>
                        <div class="empJob">UI designer and data analyst</div>
                        <div class="empContact">hhh@hhh.com</div>
                        <div class="empFunc">Responsible for visual design, user experience, data.</div>
                    </div>
                </div>
            </div>
        </div>

        <div class="dataSource">
            <div class="title">Credits and Data Sources</div>
            <div class="subtitle">Data and resources used in this project</div>
            
            <div class="sourceInfo">
                <div class="source">• UNESCO World Heritage Centre</div>
                <div class="source">• OpenStreetMap</div>
                <div class="source">• MapTiler</div>
            </div>
        </div> 

        <div class="terms">
            <a href="#">Terms of Use</a>
            <a href="#">Privacy Policy</a>
        </div>
    </body>

</template>

<style scoped>
    body{
        width: 100%;
        height: 100vh;
        background-color:#FAF7F2;
        padding:0 400px;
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
        width: 332px;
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

    .ourTeam,
    .dataSource{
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
    
    .dataSource .sourceInfo{
        margin-top: 5px;
    }

    .dataSource .sourceInfo .source{
        color: #5D4B3C;
        font-family: 'Inria Serif', sans-serif;
        font-size: 13px;
        margin:5px 0;
    }

    .terms{
        margin-top: auto;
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

    .terms a:nth-child(1){
        border-right:1.5px solid #D7C9B4;
    }
</style>