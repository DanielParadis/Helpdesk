fetch("/api/nav", {
    method: "GET",
    headers: {
        "Content-type": "application/json"
    },
    credentials: "include"
}).then(async (res) => {
    if(!res.ok)return;
    let links = await res.json();
    const nav = document.querySelector("nav");
    links.forEach(l => {
        let link = document.createElement("a");
        link.href = l.path;
        link.textContent = l.name;
        nav.append(link);
    })
})