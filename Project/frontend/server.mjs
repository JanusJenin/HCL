import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DIST_DIR = path.resolve(__dirname, 'dist');
const INDEX_HTML = path.join(DIST_DIR, 'index.html');
const PORT = Number(process.env.PORT || 5173);

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.ico': 'image/x-icon',
  '.txt': 'text/plain; charset=utf-8',
  '.woff2': 'font/woff2'
};

function resolveAssetPath(urlPath) {
  const cleanUrl = decodeURIComponent((urlPath || '/').split('?')[0]);
  const normalized = path.posix.normalize(cleanUrl).replace(/^\/+/, '');
  const candidate = path.resolve(DIST_DIR, normalized);
  if (!candidate.startsWith(DIST_DIR)) {
    return null;
  }
  return candidate;
}

const server = http.createServer((req, res) => {
  if (req.method !== 'GET' && req.method !== 'HEAD') {
    res.writeHead(405, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('Method Not Allowed');
    return;
  }

  const candidate = resolveAssetPath(req.url);
  if (candidate && fs.existsSync(candidate) && fs.statSync(candidate).isFile()) {
    const ext = path.extname(candidate).toLowerCase();
    const contentType = MIME_TYPES[ext] || 'application/octet-stream';
    const cacheControl = ext === '.html' ? 'no-cache' : 'public, max-age=31536000, immutable';
    res.writeHead(200, { 'Content-Type': contentType, 'Cache-Control': cacheControl });
    if (req.method === 'HEAD') {
      res.end();
      return;
    }
    fs.createReadStream(candidate).pipe(res);
    return;
  }

  // SPA fallback for React Router client-side routes (/login, /admin, /student/results/1, etc.)
  if (!fs.existsSync(INDEX_HTML)) {
    res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('Frontend production bundle missing. Run npm run build first.');
    return;
  }
  res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8', 'Cache-Control': 'no-cache' });
  if (req.method === 'HEAD') {
    res.end();
    return;
  }
  fs.createReadStream(INDEX_HTML).pipe(res);
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`Online Examination & Assessment Platform SPA server listening on http://0.0.0.0:${PORT}`);
});
