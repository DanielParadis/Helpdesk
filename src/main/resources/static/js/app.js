function loadScripts(scripts) {
    return Promise.all(scripts.map(src => {
        return new Promise((resolve, reject) => {
            let script = document.createElement("script");
            script.src = src;
            script.onload = resolve;
            script.onerror = reject;
            script.async = false;
            document.body.append(script);
        });
    }));
}

window.appLoaded = loadScripts([
    "/js/nav.js",
    "/js/toast.js",
    "/js/data.js",
]);