export function money(value: number | string | null | undefined): string {
  if (value === null || value === undefined || value === '') return '0.00'
  return Number(value).toFixed(2)
}

export function salesText(value: number | null | undefined): string {
  if (!value) return '0'
  if (value >= 10000) return (value / 10000).toFixed(1) + 'w'
  if (value >= 1000) return (value / 1000).toFixed(1) + 'k'
  return String(value)
}

export const orderStatusMap: Record<number, string> = {
  1: '待支付',
  2: '待发货',
  3: '待收货',
  4: '待评价',
  5: '已完成',
  6: '已取消',
  7: '售后中'
}

export const appointmentStatusMap: Record<number, { text: string; type: string }> = {
  0: { text: '待确认', type: 'warning' },
  1: { text: '已确认', type: 'success' },
  2: { text: '已完成', type: 'info' },
  3: { text: '已取消', type: 'info' }
}
