<script>
export default {
  onLaunch() {
    console.log('宠爱之家小程序启动')
  },
  onShow() {},
  onHide() {}
}
</script>

<style>
page {
  background: #fbf7f1;
  color: #2b2622;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
  font-size: 28rpx;
}

view,
text,
image,
button,
input,
textarea {
  box-sizing: border-box;
}

.container {
  padding: 0 28rpx;
}

.price {
  color: #ef5b37;
  font-weight: 800;
}

.card {
  background: #fff;
  border-radius: 28rpx;
  border: 1rpx solid #ece3d7;
}

.btn-primary {
  background: linear-gradient(135deg, #ff8d6d, #ef5b37);
  color: #fff;
  border-radius: 999rpx;
  font-weight: 600;
  border: none;
}

.btn-ghost {
  background: #fff;
  color: #2b2622;
  border: 1rpx solid #ece3d7;
  border-radius: 999rpx;
}

.empty {
  text-align: center;
  padding: 120rpx 40rpx;
  color: #8c837a;
}

.empty .emoji {
  font-size: 96rpx;
  display: block;
  margin-bottom: 20rpx;
}
</style>
