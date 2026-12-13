// sql.js (el SQLite del Web Worker de SQLDelight) referencia módulos de Node que webpack 5 ya no rellena: en el
// navegador no hacen falta, así que se declaran vacíos (como indica la documentación de SQLDelight).
config.resolve = {
    ...config.resolve,
    fallback: { fs: false, path: false, crypto: false },
};
