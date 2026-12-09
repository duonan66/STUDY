export function getImageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('/api/')) return path
  return '/api' + (path.startsWith('/') ? path : '/' + path)
}
