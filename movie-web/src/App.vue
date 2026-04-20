<template>
  <Navbar @showLogin="showLogin = true" />
  <router-view />
  <LoginModal :visible="showLogin" @close="showLogin = false" />
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import Navbar from './components/Navbar.vue'
import LoginModal from './components/LoginModal.vue'

const showLogin = ref(false)

function onShowLogin() { showLogin.value = true }
onMounted(() => window.addEventListener('show-login', onShowLogin))
onUnmounted(() => window.removeEventListener('show-login', onShowLogin))
</script>

<style>
#app {
  min-height: 100vh;
}
</style>
