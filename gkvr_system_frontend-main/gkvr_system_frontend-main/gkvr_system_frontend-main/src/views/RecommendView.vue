<template>
  <div class="main-container">
    <div class="form-box">
      <h2>报考意向填写</h2>
      
      <!-- 预览成绩 -->
      <div class="section">
        <h3>预估成绩</h3>
        <input 
          type="number" 
          v-model="infoFrom.userScore"
          class="score-input"
          placeholder="请输入预估分数">
      </div>

      <!-- 动态标签输入部分 -->
      <div class="dynamic-section">
        <!-- 喜欢的专业 -->
        <div class="section">
          <h3>喜欢专业</h3>
          <div class="input-group">
            <input 
              v-model="infoFrom.userMajor"
              @keyup.enter="addMajor"
            
              placeholder="输入后回车或逗号添加"
            >
          </div>
          <tag-list :items="selectedMajors" @remove="removeMajor"/>
        </div>

        <!-- 喜欢学校 -->
        <div class="section">
          <h3>喜欢学校</h3>
          <div class="input-group">
            <input 
              v-model="infoFrom.userSchool"
              @keyup.enter="addSchool"
       
              placeholder="输入后回车或逗号添加"
            >
          </div>
          <tag-list :items="selectedSchools" @remove="removeSchool"/>
        </div>

        <!-- 想去省份 -->
        <div class="section">
          <h3>想去省份</h3>
          <div class="input-group">
            <input 
              v-model="infoFrom.userProvince"
              @keyup.enter="addProvince"
        
              placeholder="输入后回车或逗号添加"
            >
          </div>
          <tag-list :items="selectedProvinces" @remove="removeProvince"/>
        </div>
      </div>

      <button class="save-btn" @click="saveInfo" :disabled="loading">保存数据</button>
    </div>

    <!-- 加载动画 -->
    <div v-if="loading" class="loading-overlay">
      <div class="spinner"></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElLoading, ElMessage } from "element-plus";
import request from "@/utils/request";
import { useRouter } from "vue-router";

const router = useRouter();
const username = ref(localStorage.getItem("username"));

// 初始化标签数组
const selectedMajors = ref([]);
const selectedSchools = ref([]);
const selectedProvinces = ref([]);

const infoFrom = reactive({
  username: username.value,
  userScore: "",
  userMajor: "",
  userSchool: "",
  userProvince: ""
});

// 加载本地存储的数据
onMounted(() => {
  loadLocalStorage();
});

const loadLocalStorage = () => {
  selectedMajors.value = (localStorage.getItem('userMajor') || "").split(',').filter(Boolean);
  selectedSchools.value = (localStorage.getItem('userSchool') || "").split(',').filter(Boolean);
  selectedProvinces.value = (localStorage.getItem('userProvince') || "").split(',').filter(Boolean);
  infoFrom.userScore = localStorage.getItem('userScore') || "";
};

// 标签操作方法
const addMajor = () => {
  const input = infoFrom.userMajor.replace(/,/g, '').trim();
  if (input) {
    selectedMajors.value.push(input);
    infoFrom.userMajor = "";
  }
};

const addSchool = () => {
  const input = infoFrom.userSchool.replace(/,/g, '').trim();
  if (input) {
    selectedSchools.value.push(input);
    infoFrom.userSchool = "";
  }
};

const addProvince = () => {
  const input = infoFrom.userProvince.replace(/,/g, '').trim();
  if (input) {
    selectedProvinces.value.push(input);
    infoFrom.userProvince = "";
  }
};

const removeMajor = (index) => {
  selectedMajors.value.splice(index, 1);
};

const removeSchool = (index) => {
  selectedSchools.value.splice(index, 1);
};

const removeProvince = (index) => {
  selectedProvinces.value.splice(index, 1);
};

// 保存数据
const loading = ref(false);

const saveInfo = async () => {
  loading.value = true;
  const loadingInstance = ElLoading.service({ fullscreen: true, text: "正在加载中..." });

  try {
    // 将数组转为字符串
    infoFrom.userMajor = selectedMajors.value.join(',');
    infoFrom.userSchool = selectedSchools.value.join(',');
    infoFrom.userProvince = selectedProvinces.value.join(',');

    // 保存到本地存储
    localStorage.setItem('userScore', infoFrom.userScore);
    localStorage.setItem('userMajor', infoFrom.userMajor);
    localStorage.setItem('userSchool', infoFrom.userSchool);
    localStorage.setItem('userProvince', infoFrom.userProvince);

    const response = await request.post("/userinfo/saveInfo", infoFrom, { timeout: 8000 });
    
    if (response.code == 200) {
      ElMessage.success("添加成功！");
      router.push("/home/RecommendSchool");
    } else {
      ElMessage.error(response.message);
    }
  } catch (error) {
    ElMessage.error(error.message || "请求失败");
  } finally {
    loading.value = false;
    loadingInstance.close();
  }
};
</script>
  
  
  <style scoped>
  .main-container {
    display: flex;
    gap: 30px;
    max-width: 1200px;
    margin: 20px auto;
    padding: 20px;
    position: relative;
  }
  
  .form-box {
    flex: 1;
    border: 2px solid #F5940C;
    border-radius: 12px;
    padding: 25px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  }
  
  .data-preview {
    flex: 0 0 300px;
    background: #f8f9fa;
    padding: 20px;
    border-radius: 8px;
    border: 1px solid #ddd;
  }
  
  .data-preview pre {
    white-space: pre-wrap;
    word-break: break-all;
  }
  
  .section {
    margin: 20px 0;
    padding: 15px;
    background: #f8faff;
    border-radius: 8px;
  }
  
  .input-group {
    display: flex;
    gap: 10px;
    margin-bottom: 15px;
  }
  
  input {
    flex: 1;
    padding: 8px 12px;
    border: 1px solid #ddd;
    border-radius: 4px;
  }
  
  button {
    padding: 8px 16px;
    background: #F5940C;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
  }
  
  button:hover {
    background: #F5940C;
  }
  
  .tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .tag {
    background: #F5940C;
    padding: 6px 12px;
    border-radius: 15px;
    display: flex;
    align-items: center;
    gap: 6px;
  }
  
  .remove {
    color: #F5940C;
    cursor: pointer;
    font-weight: bold;
    margin-left: 4px;
  }
  
  .score-input {
    width: 200px;
    padding: 8px;
    font-size: 16px;
  }
  
  .save-btn {
    width: 100%;
    padding: 12px;
    font-size: 16px;
    margin-top: 20px;
  }
  
  h2 {
    color: #303133;
    border-bottom: 2px solid #F5940C;
    padding-bottom: 10px;
    margin-bottom: 25px;
  }
  
  h3 {
    color: #606266;
    margin: 0 0 15px 0;
  }

  .loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
}

.spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  width: 50px;
  height: 50px;
  animation: spin 2s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.save-btn:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
  </style>