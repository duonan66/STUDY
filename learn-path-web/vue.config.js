module.exports = {
  publicPath: '/api/',
  outputDir: 'dist',
  assetsDir: 'static',
  devServer: {
    port: 8082,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  productionSourceMap: false
}
