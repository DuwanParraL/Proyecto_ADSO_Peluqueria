const http = require('http');
const fs = require('fs');
const path = require('path');
const os = require('os');

const PORT = Number(process.env.PORT) || 3000;
const BACKEND_HOST = process.env.BACKEND_HOST || '127.0.0.1';
const BACKEND_PORT = Number(process.env.BACKEND_PORT) || 8080;
const BASE_DIR = path.resolve(__dirname, 'peluqueria-FrondEnd');

const MIME_TYPES = {
  '.html': 'text/html; charset=UTF-8',
  '.css': 'text/css; charset=UTF-8',
  '.js': 'text/javascript; charset=UTF-8',
  '.json': 'application/json; charset=UTF-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.gif': 'image/gif',
  '.webp': 'image/webp',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
  '.ttf': 'font/ttf'
};

function getLocalIp() {
  const nets = os.networkInterfaces();
  const candidates = [];

  for (const name of Object.keys(nets)) {
    for (const net of nets[name] || []) {
      if (net.family !== 'IPv4' || net.internal) continue;

      const mac = (net.mac || '').toLowerCase();
      const isVirtualAdapter =
        /virtualbox|vmware|vbox|vethernet|wsl|hyper-v|docker|loopback|npcap/i.test(name) ||
        mac.startsWith('0a:00:27') ||
        mac.startsWith('08:00:27') ||
        mac.startsWith('00:15:5d') ||
        mac.startsWith('00:50:56') ||
        mac.startsWith('00:0c:29') ||
        mac.startsWith('00:05:69') ||
        net.address.startsWith('169.254.');

      let priority = 3;
      if (isVirtualAdapter) {
        priority = 10;
      } else if (/wi-?fi|wlan|wireless/i.test(name)) {
        priority = 1;
      } else if (/ethernet|eth|lan/i.test(name)) {
        priority = 2;
      }

      candidates.push({ address: net.address, priority });
    }
  }

  candidates.sort((a, b) => a.priority - b.priority);
  return candidates.length > 0 ? candidates[0].address : 'localhost';
}

if (process.argv.includes('--print-ip')) {
  process.stdout.write(getLocalIp());
  process.exit(0);
}

function proxyApiRequest(req, res) {
  const headers = {
    ...req.headers,
    host: `${BACKEND_HOST}:${BACKEND_PORT}`
  };

  const proxyReq = http.request(
    {
      hostname: BACKEND_HOST,
      port: BACKEND_PORT,
      path: req.url,
      method: req.method,
      headers
    },
    (proxyRes) => {
      res.writeHead(proxyRes.statusCode || 500, proxyRes.headers);
      proxyRes.pipe(res);
    }
  );

  proxyReq.on('error', () => {
    if (!res.headersSent) {
      res.writeHead(502, { 'Content-Type': 'application/json; charset=UTF-8' });
    }
    res.end(JSON.stringify({
      error: `No se pudo conectar con el backend en http://${BACKEND_HOST}:${BACKEND_PORT}`
    }));
  });

  req.on('aborted', () => proxyReq.destroy());
  req.pipe(proxyReq);
}

const server = http.createServer((req, res) => {
  if (req.url === '/api' || req.url.startsWith('/api/') || req.url.startsWith('/api?')) {
    proxyApiRequest(req, res);
    return;
  }

  let reqPath;
  try {
    reqPath = decodeURIComponent(req.url.split('?')[0]);
  } catch {
    res.writeHead(400, { 'Content-Type': 'text/plain; charset=UTF-8' });
    res.end('400 Bad Request');
    return;
  }

  if (reqPath === '/' || reqPath === '') reqPath = '/index.html';

  const filePath = path.resolve(BASE_DIR, '.' + reqPath);
  if (!filePath.startsWith(BASE_DIR + path.sep)) {
    res.writeHead(403, { 'Content-Type': 'text/plain; charset=UTF-8' });
    res.end('403 Forbidden');
    return;
  }

  fs.stat(filePath, (err, stats) => {
    if (err || !stats.isFile()) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=UTF-8' });
      res.end('404 Not Found: ' + reqPath);
      return;
    }

    const ext = path.extname(filePath).toLowerCase();
    const contentType = MIME_TYPES[ext] || 'application/octet-stream';

    res.writeHead(200, { 'Content-Type': contentType });
    fs.createReadStream(filePath).pipe(res);
  });
});

server.listen(PORT, '0.0.0.0', () => {
  const ip = getLocalIp();
  console.log(`\n===========================================`);
  console.log(`💈 URBAN LOOK Frontend iniciado con éxito`);
  console.log(`===========================================`);
  console.log(`  Este PC:             http://localhost:${PORT}`);
  console.log(`  Otro PC / Celular:   http://${ip}:${PORT}`);
  console.log(`  Proxy API integrado: /api -> http://${BACKEND_HOST}:${BACKEND_PORT}`);
  console.log(`===========================================\n`);
});
