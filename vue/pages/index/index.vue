<template>
  <view class="page-container">
    <book ref="book" />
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
  onShow() {
    this.refreshBookBadge()
  },
  methods: {
    checkLoginStatus() {
      if (!uni.getStorageSync('token')) {
        uni.redirectTo({
          url: '/pages/login/login'
        })
      }
    },
    refreshBookBadge() {
      if (this.$refs.book && this.$refs.book.loadUnreadCount) {
        this.$refs.book.loadUnreadCount()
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
