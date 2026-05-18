<script>
	export default {
		onLaunch: function() {
			console.log('App Launch - 全局登录检查')
			this.checkLoginStatus()
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		},
		methods: {
			checkLoginStatus() {
				const pages = getCurrentPages()
				const currentPage = pages.length > 0 ? pages[pages.length - 1] : null
				const currentPath = currentPage ? currentPage.route : ''
				
				if (currentPath && currentPath.indexOf('pages/login/login') !== -1) {
					return
				}
				
				const existingToken = uni.getStorageSync('token')
				if (!existingToken) {
					console.log('未检测到登录token，跳转到登录页')
					setTimeout(() => {
						uni.redirectTo({
							url: '/pages/login/login'
						})
					}, 100)
				}
			}
		}
	}
</script>

<style>
	/*每个页面公共css */
</style>
