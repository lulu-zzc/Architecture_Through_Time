<script setup>
</script>

<template>
    <div class="logo"> 
        <img src='https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/website%20logo.png' alt="architecture through time logo">
        <div class="title"> 
            <span>ARCHITECTURE </span>
            <span>THROUGH TIME</span>
        </div>
    </div>
</template>

<style scoped>
    .logo{
        margin:0;
        width: 158px;
        height: 68px; 
        display:flex;
        justify-content: center;
        align-items: center;
    }

    .logo img{
        width: 51px;
        display: block;
    }

    .logo .title{
        height:24px;
        line-height: 1;
        display: flex;
        flex-direction: column;
        justify-content: center;
    }
    
    .logo .title span:nth-child(1){
        font-family: "Inknut Antiqua", serif;
        font-weight:300;
        color:#7A6859;
        font-size:9px;
    }

    .logo .title span:nth-child(2){
        font-family: "Inria Sans", serif;
        font-weight:400;
        font-size:9px;
        color:#7A6859;
    }
    
</style>