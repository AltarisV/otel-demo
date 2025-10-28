import './telemetry' // init OTel before app mounts
import { createApp } from 'vue'
import App from './App.vue'
createApp(App).mount('#app')
