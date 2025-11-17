<script setup lang="ts">
import { ref } from 'vue';

const username = ref('demo-user');
const email = ref('demo@example.com');
const result = ref<string | null>(null);
const loading = ref(false);
const error = ref<string | null>(null);

async function createUser() {
  loading.value = true;
  error.value = null;
  result.value = null;

  try {
    const res = await fetch('http://localhost:8080/users', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        username: username.value,
        email: email.value,
      }),
    });

    if (!res.ok) {
      throw new Error(`HTTP ${res.status}`);
    }

    const data = await res.json();
    result.value = `${data.message} (user=${data.username}, email=${data.email})`;
  } catch (e: any) {
    error.value = e?.message ?? String(e);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <main style="padding: 2rem; font-family: system-ui;">
    <h1>OpenTelemetry Demo</h1>

    <section style="margin-top: 1.5rem;">
      <h2>Mock: User anlegen &amp; Welcome Mail</h2>

      <div style="margin-bottom: 1rem;">
        <label>
          Username:
          <input v-model="username" />
        </label>
      </div>

      <div style="margin-bottom: 1rem;">
        <label>
          E-Mail:
          <input v-model="email" />
        </label>
      </div>

      <button :disabled="loading" @click="createUser">
        {{ loading ? 'Creating...' : 'Create user (demo)' }}
      </button>

      <p v-if="result" style="margin-top: 1rem; color: green;">
        {{ result }}
      </p>

      <p v-if="error" style="margin-top: 1rem; color: red;">
        Error: {{ error }}
      </p>
    </section>
  </main>
</template>
