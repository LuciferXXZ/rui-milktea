<template>
  <router-view />
  <ChatWidget v-if="authStore.isLoggedIn" />
</template>

<script setup>
import { useAuthStore } from './stores/auth'
import ChatWidget from './components/ChatWidget.vue'

const authStore = useAuthStore()
</script>
