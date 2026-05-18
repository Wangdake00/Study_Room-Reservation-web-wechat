<template>
  <view class="page-container">
    <book />
  </view>
</template>

<script>
import Book from '@/pages/book/book.vue'

export default {
  components: {
    Book
  },
  onLoad() {
    this.checkLoginStatus()
  },
  methods: {
    checkLoginStatus() {
      if (!uni.getStorageSync('token')) {
        uni.redirectTo({
          url: '/pages/login/login'
        })
      }
    }
  }
}
</script>

<style scoped>
.page-container {
  min-height: 100vh;
}
</style>
