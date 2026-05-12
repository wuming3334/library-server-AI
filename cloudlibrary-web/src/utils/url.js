/**
 * 解析后端返回的资源 URL：
 * - 已是绝对地址（http/https）→ 原样返回
 * - 相对路径（如 /uploads/book-covers/xxx.jpg）→ 拼接后端 host
 */
export function resolveImageUrl(url) {
  if (!url) return ''
  if (/^https?:\/\//i.test(url)) return url
  const apiBase = import.meta.env.VITE_API_BASE_URL || '/api'
  // 去掉末尾的 /api 得到后端 host
  const origin = apiBase.replace(/\/api\/?$/, '')
  return origin + (url.startsWith('/') ? url : '/' + url)
}
