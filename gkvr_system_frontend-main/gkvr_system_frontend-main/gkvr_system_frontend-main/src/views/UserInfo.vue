<template>
  <div id="app">
    <div class="container">
      <div class="info-card">
        <div class="profile-section">
          <h2 class="text-primary">个人信息 </h2>
        </div>
        <div v-if="loading" class="loading-text">加载用户信息中...</div>
        <div class="row" v-else-if="userInfo.length > 0">
          <div class="col-md-6">
            <div class="info-section">
              <h3><i class="fa fa-info-circle"></i> 基本信息</h3>
              <div class="info-item">
                <p><i class="fa fa-user"></i> 姓名：{{ userInfo[0].username }}</p>
              </div>
              <div class="info-item">
                <p prop="userScore"><i class="fa fa-trophy"></i> 成绩：{{ userInfo[0].userScore }}</p>
              </div>
              <div class="info-item">
                <p><i class="fa fa-heart"></i> 喜欢学校：{{ userInfo[0].userSchool }}</p>
              </div>
              <div class="info-item">
                <p><i class="fa fa-graduation-cap"></i> 喜欢专业：{{ userInfo[0].userMajor }}</p>
              </div>
              <div class="info-item">
                <p><i class="fa fa-map-marker"></i> 喜欢省份：{{ userInfo[0].userProvince }}</p>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { ElLoading, ElMessage } from "element-plus";
import request from "@/utils/request";
const userInfo = ref([]);
const loading = ref(true);
const username = ref(localStorage.getItem("username"));

const getUserinfo = async () => {
  const loadingInstance = ElLoading.service({
    fullscreen: true,
    text: "正在加载中...",
  });
  try {
    const response = await request.get("/userinfo/getInfo", {
      params: { username: username.value } // 更规范的参数传递方式
    });
    
    if (response.code === 200) {
      userInfo.value = response.data.userInfo;
      console.log("获取的用户信息:", userInfo.value); // 在数据更新后打印
    } else {
      ElMessage.error(response.message || "获取信息失败");
    }
  } catch (error) {
    ElMessage.error(error.message || "请求异常");
  } finally {
    loading.value = false;
    loadingInstance.close();
  }
};

onMounted(() => {
  if (username.value) {
    getUserinfo();
  } else {
    ElMessage.warning("未检测到登录用户");
    loading.value = false;
  }
});
</script>

<style scoped>
body {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding-top: 50px;
  min-height: 100vh;
}

.info-card {
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
  padding: 30px;
  margin: 20px auto;
  max-width: 800px;
  transition: transform 0.3s ease;
}

.info-card:hover {
  transform: translateY(-5px);
}

.profile-section {
  text-align: center;
  padding: 20px 0;
  border-bottom: 2px solid #eee;
  margin-bottom: 30px;
}

.profile-img {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  margin: 0 auto 20px;
  border: 5px solid #fff;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
  background-color: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.profile-img i {
  font-size: 80px;
  color: #764ba2;
}

.info-section {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
  margin-bottom: 20px;
}

.info-item {
  margin: 15px 0;
  padding-left: 20px;
  border-left: 4px solid #764ba2;
}

.info-item i {
  margin-right: 10px;
  color: #764ba2;
}

.badge-custom {
  background-color: #764ba2;
  color: white;
  padding: 5px 10px;
  border-radius: 15px;
  margin-left: 10px;
}

.description {
  background: #fff;
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}
</style>
