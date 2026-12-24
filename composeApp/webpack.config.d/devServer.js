config.devServer = config.devServer || {};
config.devServer.historyApiFallback = true;
config.devServer.proxy = [
    {
        context: ['/api', '/oauth2', '/login/oauth2'],
        target: 'http://localhost:8081',
        changeOrigin: true
    }
];