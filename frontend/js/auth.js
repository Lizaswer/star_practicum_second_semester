function logout() {
    localStorage.removeItem('starlift_user');
    window.location.href = 'auth.html';
}

function getCurrentUser() {
    const user = localStorage.getItem('starlift_user');
    if (user) {
        try {
            return JSON.parse(user);
        } catch(e) {
            return null;
        }
    }
    return null;
}

function getUserByEmail(email) {
    const user = localStorage.getItem(`user_${email}`);
    if (user) {
        try {
            return JSON.parse(user);
        } catch(e) {
            return null;
        }
    }
    return null;
}

function saveUserData(userData) {
    localStorage.setItem(`user_${userData.email}`, JSON.stringify(userData));
}

function checkAuth() {
    const user = getCurrentUser();
    const currentPage = window.location.pathname;
    const publicPages = ['auth.html', 'auth'];
    const isPublicPage = publicPages.some(page => currentPage.includes(page));
    
    if (!user && !isPublicPage) {
        window.location.href = 'auth.html';
        return null;
    }
    
    if (user && isPublicPage) {
        if (user.role === 'speaker') {
            window.location.href = 'profile-speaker.html';
        } else if (user.role === 'devrel') {
            window.location.href = 'profile-devrel.html';
        } else {
            window.location.href = 'profile-speaker.html';
        }
        return null;
    }
    
    return user;
}

function displayUserInfo() {
    const user = getCurrentUser();
    const userNameSpan = document.getElementById('userName');
    const userRoleSpan = document.getElementById('userRole');
    
    if (user && userNameSpan && userRoleSpan) {
        const roleNames = {
            'speaker': 'Спикер',
            'devrel': 'DevRel'
        };
        
        userNameSpan.textContent = user.name || user.email?.split('@')[0] || 'Пользователь';
        userRoleSpan.textContent = roleNames[user.role] || 'Спикер';
        userRoleSpan.className = `user-role ${user.role || 'speaker'}`;
    }
}

window.logout = logout;
window.getCurrentUser = getCurrentUser;
window.getUserByEmail = getUserByEmail;
window.saveUserData = saveUserData;
window.checkAuth = checkAuth;
window.displayUserInfo = displayUserInfo;