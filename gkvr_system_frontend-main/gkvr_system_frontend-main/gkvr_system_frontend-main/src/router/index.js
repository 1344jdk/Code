import { createRouter, createWebHistory } from "vue-router";
import PortalView from "@/views/PortalView.vue";
import HomeView from "@/views/HomeView.vue";
import SchoolView from "@/views/SchoolView.vue";
import MajorView from "@/views/MajorView.vue";
import SimulationView from "@/views/SimulationView.vue";
import SchoolDetail from "@/views/SchoolDetail.vue";
import UserInfo from "@/views/UserInfo.vue";  
import RecommendView from "@/views/RecommendView.vue";
import RecommendSchool from "@/views/RecommendSchool.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      name: "portal",
      component: PortalView,
    },
    {
      path: "/schoolDetail/:id",
      name: "schoolDetail",
      component: SchoolDetail,
    },
    {
      path: "/home",
      component: HomeView,
      children: [
        {
          path: "",
          redirect: "/home/school",
        },
        {
          path: "school",
          name: "school",
          component: SchoolView,
        },
        {
          path: "major",
          name: "major",
          component: MajorView,
        },
        {
          path: "Simulation",
          name: "Simulation",
          component: SimulationView,
        },
        {
          path: "Recommend",
          name: "Recommend",
          component: RecommendView,
        },
        {
          path: "RecommendSchool",
          name: "RecommendSchool",
          component: RecommendSchool,
        },
        {
          path: "UserInfo",
          name: "UserInfo",
          component: UserInfo,
        },
      ],
    },
  ],
});

export default router;
