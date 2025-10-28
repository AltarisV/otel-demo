<template>
  <main style="padding:2rem; font-family:sans-serif">
    <h1>OTel Frontend</h1>
    <p>Click to call the backend; trace flows Frontend → Backend.</p>
    <button @click="callApi">Call /hello</button>
    <p v-if="msg">Response: {{ msg }}</p>
  </main>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { withUXSpan } from './telemetry'

const msg = ref('')

async function callApi() {
  await withUXSpan('button.click', async () => {
    const res = await fetch('http://localhost:8080/hello')
    msg.value = await res.text()
  })
}
</script>
