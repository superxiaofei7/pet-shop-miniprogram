export function money(value: number | string | null | undefined): string {
  if (value === null || value === undefined || value === '') return '0.00'
  return Number(value).toFixed(2)
}

export const orderStatusMap: Record<number, { text: string; type: string }> = {
  1: { text: '待支付', type: 'warning' },
  2: { text: '待发货', type: 'danger' },
  3: { text: '待收货', type: 'primary' },
  4: { text: '待评价', type: 'success' },
  5: { text: '已完成', type: 'info' },
  6: { text: '已取消', type: 'info' },
  7: { text: '售后中', type: 'warning' }
}

export const appointmentStatusMap: Record<number, { text: string; type: string }> = {
  0: { text: '待确认', type: 'warning' },
  1: { text: '已确认', type: 'success' },
  2: { text: '已完成', type: 'info' },
  3: { text: '已取消', type: 'info' }
}
