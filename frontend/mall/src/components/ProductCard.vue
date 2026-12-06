<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { money, salesText } from '../utils/format'

const props = defineProps<{ product: any }>()
const emit = defineEmits<{ (e: 'add', product: any): void }>()
const router = useRouter()

const tags = computed<string[]>(() =>
  String(props.product.tags || '')
    .split(',')
    .filter(Boolean)
    .slice(0, 2)
)

function go() {
  router.push(`/product/${props.product.id}`)
}
</script>

<template>
  <article class="product-card" @click="go">
    <div class="media">
      <img :src="product.mainImage" :alt="product.name" loading="lazy" />
      <span v-if="product.originalPrice && product.originalPrice > product.price" class="discount">
        {{ Math.round((product.price / product.originalPrice) * 10) }} 折
      </span>
      <button class="quick-add" title="加入购物车" @click.stop="emit('add', product)">
        <el-icon><Plus /></el-icon>
      </button>
    </div>
    <div class="body">
      <div class="tags">
        <span v-for="tag in tags" :key="tag" class="tag-soft">{{ tag }}</span>
      </div>
      <h3>{{ product.name }}</h3>
      <p class="subtitle">{{ product.subtitle }}</p>
      <p class="seller">{{ product.storeName || '宠爱之家平台自营' }}</p>
      <div class="meta">
        <div class="price">
          <span class="price-symbol">¥</span>{{ money(product.price) }}
          <span v-if="product.originalPrice" class="price-original">¥{{ money(product.originalPrice) }}</span>
        </div>
        <span class="sales">已售 {{ salesText(product.sales) }}</span>
      </div>
    </div>
  </article>
</template>

<style scoped>
.product-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s, box-shadow 0.25s, border-color 0.25s;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-md);
  border-color: #f3d5c7;
}

.media {
  position: relative;
  aspect-ratio: 1 / 0.92;
  background: var(--sand);
  overflow: hidden;
}

.media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .media img {
  transform: scale(1.06);
}

.discount {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 3px 9px;
  border-radius: 999px;
  background: rgba(43, 38, 34, 0.82);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  backdrop-filter: blur(4px);
}

.quick-add {
  position: absolute;
  right: 12px;
  bottom: 12px;
  width: 38px;
  height: 38px;
  border: 0;
  border-radius: 50%;
  background: #fff;
  color: var(--coral-deep);
  display: grid;
  place-items: center;
  cursor: pointer;
  box-shadow: 0 6px 16px rgba(43, 38, 34, 0.16);
  transform: translateY(8px);
  opacity: 0;
  transition: all 0.25s;
}

.product-card:hover .quick-add {
  transform: translateY(0);
  opacity: 1;
}

.quick-add:hover {
  background: var(--coral);
  color: #fff;
}

.body {
  padding: 16px 17px 17px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.tags {
  display: flex;
  gap: 6px;
  min-height: 20px;
}

h3 {
  font-size: 15px;
  font-weight: 700;
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.subtitle {
  color: var(--ink-3);
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.seller {
  color: #43836f;
  font-size: 10px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.meta {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 8px;
}

.price {
  font-size: 21px;
}

.sales {
  font-size: 11px;
  color: var(--ink-3);
}
</style>
