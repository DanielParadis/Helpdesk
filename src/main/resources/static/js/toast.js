const toastWidget = document.createElement("div");
toastWidget.id = "toast";
document.body.append(toastWidget);
let toastTimeout = null;

function toast(message, type = "success", time = 5000, onTimeout){
    toastWidget.textContent = message;
    toastWidget.className = "";
    if(toastTimeout)
        clearTimeout(toastTimeout);
    toastWidget.classList.add("show");
    toastWidget.classList.add(type);
    toastTimeout = setTimeout(() => {
        toastWidget.classList.remove("show");
        if(onTimeout)
            onTimeout();
    }, time);
}