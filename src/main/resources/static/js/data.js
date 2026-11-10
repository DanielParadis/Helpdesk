let _users = null;
let _userMap = null;
const _badUser = {id: -1, name: "null", email: "null", disabled: true};
let _roles = null;
let _roleMap = null;
const _badRole = {id: -1, name: "null", description: "null"};
let _queues = null;
let _queueMap = null;
const _badQueue = {id: -1, name: "null", sub: "null", description: "null", hidden: true};
let _me = null;
let _permissions = null;
let _permissionsMap = null;
const _badPermission = {id: -1, name: "null", description: "null"};

async function getUsers() {
    if (_users) return _users;
    _users = await fetch("/api/user", {
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if (res.ok)
            return await res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    });
    if (_users)
        _users = _users.sort((a, b) => a.name.localeCompare(b.name));
    return _users;
}

async function findUserById(id) {
    if (_userMap) {
        let user = _userMap.get(id)
        if (user == null) return _badUser;
        return user;
    }
    let users = await getUsers();
    if (users == null) return _badUser;
    _userMap = new Map();
    users.forEach(u => _userMap.set(u.id, u));
    let result = _userMap.get(id);
    if (result == null) return _badUser;
    return result;
}

async function getRoles() {
    if (_roles)
        return _roles;
    _roles = await fetch("/api/role", {
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if (res.ok)
            return res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
    if(_roles)
        _roles = _roles.sort((a,b)=>a.name.localeCompare(b.name));
    return _roles;
}

async function findRoleById(id){
    if(_roleMap){
        let role = _roleMap.get(id);
        if(role == null)
            return _badRole;
        return role;
    }
    let roles = await getRoles();
    if(roles == null)
        return _badRole;
    _roleMap = new Map();
    roles.forEach(r => _roleMap.set(r.id, r));
    let result = _roleMap.get(id);
    if(result == null)
        return _badRole;
    return result;
}

async function getRolesByUser(id){
    return await fetch(`/api/role/user/${id}`,{
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if(res.ok)
            return await res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
}

async function getRolePermissionsQueues(id){
    return await fetch(`/api/role/${id}`, {
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if(res.ok)
            return await res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
}

async function getRolesByQueue(id){
    return await fetch(`/api/role/queue/${id}`, {
        method: "GET",
        credentials: "include"
    }).then(async res => {
        if(res.ok)
            return await res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
}

async function getQueues(){
    if(_queues) return _queues;
    _queues = await fetch("/api/queue", {
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if(res.ok){
            return await res.json();
        }
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
    if(_queues)
        _queues = _queues.sort((a, b) => {
            let i = a.name.localeCompare(b.name);
            if(i) return i;
            return a.sub.localeCompare(b.sub);
        });
    return _queues;
}

async function findQueueById(id){
    if(_queueMap){
        let queue = _queueMap.get(id);
        if(queue == null)
            return _badQueue;
        return queue;
    }
    let queues = await getQueues();
    if(queues == null)
        return _badQueue;
    _queueMap = new Map();
    queues.forEach(q => _queueMap.set(q.id, q));
    let result = _queueMap.get(id);
    if(result == null)
        return _badQueue;
    return result;
}

async function getMe(){
    if(_me)
        return _me;
    _me = await fetch("/api/user/me", {
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if(res.ok)
            return await res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
    return _me;
}

async function getTickets(){
    return fetch("/api/ticket/me", {
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if (res.ok) {
            return res.json();
        }
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    });
}

async function getPermissions(){
    if(_permissions)
        return _permissions;
    _permissions = await fetch("/api/permission",{
        method: "GET",
        credentials: "include"
    }).then(async (res) => {
        if(res.ok)
            return await res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
    if(_permissions)
        _permissions = _permissions.sort((a,b) => a.name.localeCompare(b.name));
    return _permissions;
}

async function findPermissionById(id){
    if(_permissionsMap) {
        let result = _permissionsMap.get(id);
        if(!result)
            return _badPermission;
        return result;
    }
    const permissions = await getPermissions();
    if(!permissions)
        return _badPermission;
    permissions.forEach(p => _permissionsMap.set(p.id, p));
    let result = _permissionsMap.get(id);
    if(!result)
        return _badPermission;
    return result;
}

async function getReport(){
    return fetch("/api/report", {
        method: "GET",
        credentials: "include"
    }).then(async res => {
        if(res.ok)
            return await res.json();
        if(res.status === 401) {
            window.location.href = "/login.html";
            return;
        }
        const text = await res.text();
        toast(text, "error", 2000);
        return null;
    })
}

function prettyDate(str) {
    const date = new Date(str);
    return date.toLocaleString();
}