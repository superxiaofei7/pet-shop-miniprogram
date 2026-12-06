export function money(value) {
  if (value === null || value === undefined || value === '') return '0.00'
  return Number(value).toFixed(2)
}

export const ORDER_STATUS = {
  1: '待支付',
  2: '待发货',
  3: '待收货',
  4: '待评价',
  5: '已完成',
  6: '已取消'
}

export const APPOINTMENT_STATUS = {
  0: '待确认',
  1: '已确认',
  2: '已完成',
  3: '已取消'
}
