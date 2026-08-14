<template>
  <div class="recommendation-container">
    <h2 class="title">个性化推荐</h2>
    <p class="subtitle">根据您的信息，为您推荐以下高校</p>
    <div class="content">
      <div v-if="schoolList.length" class="school-list">
        <h3 class="section-title">高校推荐</h3>
        <ul>
          <li v-for="school in schoolList" :key="school.schoolId">
            <el-card
            class="schoolCard"
            shadow="hover"
            @click="goToDetail(school.schoolId)"
          >
            <div class="school-info">
              <div class="school-image">
                <el-image
                  :src="
                    'https://static-data.gaokao.cn/upload/logo/' +
                    school.schoolId +
                    '.jpg'
                  "
                  style="width: 100px; height: 100px"
                  alt="school-logo"
                />
              </div>
              <div class="school-detail">
                <p>{{ school.schoolName }}</p>
                <span v-if="school.degree">{{ school.degree }}</span>
                <span v-if="school.schoolType"
                  >&nbsp;|&nbsp;{{ school.schoolType }}</span
                >
                <span v-if="school.owner">&nbsp;|&nbsp;{{ school.owner }}</span>
                <span v-if="school.provinceName"
                  >&nbsp;|&nbsp;{{ school.provinceName }}</span
                >
                <span v-if="school.cityName"
                  >&nbsp;|&nbsp;{{ school.cityName }}</span
                >
                <span v-if="school.countyName"
                  >&nbsp;|&nbsp;{{ school.countyName }}</span
                >
                <span v-if="school.doublehigh"
                  >&nbsp;|&nbsp;{{ school.doublehigh }}</span
                >
                <span v-if="school.is985 !== 0"
                  >&nbsp;|&nbsp;{{ school.is985 }}</span
                >
                <span v-if="school.is211 !== 0"
                  >&nbsp;|&nbsp;{{ school.is211 }}</span
                >
              </div>
            </div>
          </el-card>
          </li>
        </ul>
      </div>
      <el-empty v-else description="暂无推荐数据" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { ElLoading, ElMessage } from "element-plus";
import request from "@/utils/request.js";


const searchValue = ref("");
const schoolClass = ref("全部");
const provinceName = ref("全部");
const schoolList = ref([]);
const pageNum = ref(1);
const total = ref(0);
const router = useRouter();
const num = 5;
const username = ref(localStorage.getItem("username"));
watch([schoolClass, provinceName], () => {
  pageNum.value = 1;
});

const goToDetail = (id) => {
  router.push({ name: "schoolDetail", params: { id: id } });
};

const handleSearch = async () => {
  const loadingInstance = ElLoading.service({ fullscreen: true });
  try {
    // 使用模板字符串保证参数正确性
    const response = await request.get(
      `/Recommend/School?username=${username.value}&k=${num}`
    );
    if (response.code === 200) {
      // 根据实际返回数据结构调整
      schoolList.value = response.data; 
      // 或 schoolList.value = response.data.schoolInfos;
    }
  } catch (error) {
    ElMessage.error(error.message || "请求失败");
  }
  loadingInstance.close();
};

onMounted(() => {
  handleSearch();
})





</script>

<style scoped>
.recommendation-container {
  max-width: 1300px;
  margin: 20px auto;
  font-family: Arial, sans-serif;
}

.title {
  color: #333;
  font-size: 30px;
  margin-bottom: 8px;
  text-align: center; /* 新增 */
}

.subtitle {
  color: white;
  background-color: #A9A9A9;
  font-size: 15px;
  margin-bottom: 20px;
  text-align: center; /* 新增 */
}

.school-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
}

.table-header {
  background-color: #f5f5f5;
  padding: 12px;
  text-align: left;
}

.school-row {
  border-bottom: 1px solid #eee;
}

.school-name {
  padding: 12px;
  font-weight: bold;
  width: 70%;
}

.school-rating {
  padding: 12px;
  text-align: right;
  color: #ff9900;
}

.detail-row {
  font-size: 12px;
  color: #666;
}

.detail-row td {
  padding: 0 12px 12px 12px;
}

.province {
  margin-right: 15px;
}

.category {
  margin-right: 15px;
}

.wechat-info {
  font-size: 12px;
  color: #666;
  margin-top: 20px;
}


.search-header {
  display: flex;
  justify-content: space-evenly;
  margin: 2vh auto;
  height: 40px;
}

.province-group {
  display: flex;
  margin: 0 auto;
}

.el-radio {
  margin: 2px 10px;
  width: 80px;
}

.search-box {
  display: flex;
  width: 50%;
}

.handle-input {
  width: 40%;
}

.handle-input :deep(.el-input__wrapper) {
  border-radius: 4px 0 0 4px;
}

.el-button {
  height: 40px;
  border-radius: 0 4px 4px 0;
}

.content {
  display: flex;
}

.school-list {
  flex: 7;
}

.heat-rank {
  flex: 3;
  margin-top: 20px;
  margin-left: 10px;
}

ul {
  justify-content: center;
  padding-inline-start: 0;
}

li {
  list-style-type: none;
}

.schoolCard {
  margin: 20px auto;
  height: 140px;
  border-radius: 10px;
}

.schoolCard:hover {
  box-shadow: 0 0 10px 0 rgba(0, 0, 0, 0.2);
  background-color: rgb(250, 250, 250);
  cursor: pointer;
}

.school-info {
  display: flex;
}

.school-detail {
  text-align: center;
  width: 100%;
}

p {
  font-size: large;
}

.rankCard {
  border-radius: 10px;
}

.rankCard :deep(.el-card__body) {
  padding: 0 20px;
}

.heat-item {
  display: flex;
  align-items: center;
  margin: 20px 0;
  cursor: pointer;
}

.school-name {
  font-size: 22px;
  font-weight: bold;
  margin-left: 4px;
}

.heat-value {
  font-size: 26px;
  color: rgb(237, 33, 33);
  margin-left: auto;
}

.badge {
  width: 20px;
  height: 20px;
  font-size: 15px;
  text-align: center;
  line-height: 20px;
  overflow: hidden;
  font-weight: normal;
  margin-right: 3px;
}

.pagination {
  justify-content: center;
}
</style>