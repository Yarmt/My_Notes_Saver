const http = require('http');

const server = http.createServer((req, res) => {
    // Настройка CORS
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', '*');

    if (req.method === 'OPTIONS') {
        res.writeHead(200);
        res.end();
        return;
    }

    console.log(`${req.method} ${req.url}`);
    console.log('Headers:', JSON.stringify(req.headers, null, 2));

    // Обработчик для /api/user/profile и /api/users/me
    if ((req.url.startsWith('/api/user/profile') || req.url.startsWith('/api/users/me')) && req.method === 'GET') {
        // Получаем userId из заголовков или параметров
        const userId = req.headers['x-user-id'] || 'test-user';

        const response = {
            success: true,
            message: "Профиль пользователя получен",
            data: {
                id: userId,
                email: "user@example.com",
                fullName: "Пользователь",
                createdAt: "2025-12-26"
            }
        };

        res.writeHead(200, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify(response));
        return;
    }

    // Для всех остальных запросов возвращаем 404
    res.writeHead(404, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ success: false, message: 'Endpoint not found' }));
});

server.listen(8080, () => {
    console.log('Simple server started on port 8080');
    console.log('Available endpoints:');
    console.log('  GET /api/user/profile');
    console.log('  GET /api/users/me');
    console.log('');
    console.log('Use X-User-ID header to specify user ID');
    console.log('');
    console.log('NOTE: Make sure frontend is not running on port 8080');
});
