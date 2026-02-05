<template>
  <div class="ambient-background">
    <!-- Purple light - top left -->
    <div
      class="ambient-light ambient-light-purple animate-drift-slow"
      style="
        width: 500px;
        height: 500px;
        top: -200px;
        left: -200px;
      "
    ></div>

    <!-- Blue light - top right -->
    <div
      class="ambient-light ambient-light-blue animate-drift-medium"
      style="
        width: 400px;
        height: 400px;
        top: -150px;
        right: -150px;
      "
    ></div>

    <!-- Teal light - bottom left -->
    <div
      class="ambient-light ambient-light-teal animate-drift-fast"
      style="
        width: 450px;
        height: 450px;
        bottom: -180px;
        left: -180px;
      "
    ></div>

    <!-- Purple light - bottom right -->
    <div
      class="ambient-light ambient-light-purple animate-drift-medium"
      style="
        width: 350px;
        height: 350px;
        bottom: -120px;
        right: -120px;
      "
    ></div>

    <!-- Noise texture overlay -->
    <div class="ambient-noise"></div>
  </div>
</template>

<script setup lang="ts">
// Ambient background component - creates atmospheric light effects
</script>

<style scoped>
/* Additional component-specific styles if needed */
</style>
