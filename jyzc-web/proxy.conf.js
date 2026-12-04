/**
 * 开发代理配置
 * 修改后需重启 ng serve 才会生效
 */
const PROXY_CONFIG = [
    {
        context: ['/services'],
        target: 'http://localhost:17676/',
        secure: false,
        changeOrigin: true,
        ws: true,
        pathRewrite: {
            '^/services': ''
        }
    }
    // ---- VR 实景代理（直连 iframe 试用中，需要时取消注释并重启 ng serve）----
    // , {
    //     /**
    //      * VR 实景
    //      * - /view/...     页面与静态资源
    //      * - /api/...      配置等接口（如 /api/v1/view/.../config）
    //      * - /storage/...  全景图等媒体资源（如 /storage/panorama_source/.../stitch_12.jpg）
    //      */
    //     context: ['/view', '/api', '/storage'],
    //     target: 'http://172.16.1.203:8080',
    //     secure: false,
    //     changeOrigin: true,
    //     logLevel: 'debug',
    //     onProxyRes: (proxyRes) => {
    //         // 去掉禁止被 iframe 嵌套的响应头
    //         delete proxyRes.headers['x-frame-options'];
    //         delete proxyRes.headers['content-security-policy'];
    //
    //         const location = proxyRes.headers['location'];
    //         if (location && location.indexOf('http://172.16.1.203:8080') === 0) {
    //             proxyRes.headers['location'] = location.replace(
    //                 'http://172.16.1.203:8080',
    //                 ''
    //             );
    //         }
    //     }
    // }
];

module.exports = PROXY_CONFIG;
