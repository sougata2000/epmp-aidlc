import { createReadStream, readFileSync } from 'node:fs';
import { stat } from 'node:fs/promises';
import { createServer } from 'node:http';
import { Readable } from 'node:stream';
import { pipeline } from 'node:stream/promises';
import { renderPage } from './dist/server/entry-server.js';

const clientDirectory = new URL('./dist/client/', import.meta.url);
const manifest = JSON.parse(readFileSync(new URL('.vite/manifest.json', clientDirectory), 'utf8'));
const entry = manifest['src/entry-client.tsx'];
const assets = { script: '/' + entry.file, styles: (entry.css ?? []).map((file) => '/' + file) };
const backend = new URL(process.env.EPMP_API_URL ?? 'http://127.0.0.1:8080');
const uuid = '[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}';
const validId = new RegExp('^' + uuid + '$', 'i');
const draftPath = new RegExp('^/api/v1/ai/(wbs|risks)/' + uuid + '$', 'i');
const createPath = /^\/api\/v1\/ai\/(wbs|risks)$/;
const assetPath = /^\/assets\/[A-Za-z0-9_-]+\.(css|js)$/;
const contentTypes = { css: 'text/css; charset=utf-8', js: 'text/javascript; charset=utf-8' };

function problem(response, status, detail) {
  response.writeHead(status, {
    'Content-Type': 'application/problem+json',
    'Cache-Control': 'no-store',
  });
  response.end(JSON.stringify({ status, detail }));
}

async function proxy(request, response, path) {
  const abort = new AbortController();
  const cancel = () => abort.abort();
  response.on('close', cancel);
  try {
    const headers = { Accept: request.headers.accept ?? '*/*' };
    let body;
    if (request.method === 'POST') {
      headers['Content-Type'] = request.headers['content-type'] ?? 'application/json';
      let size = 0;
      const chunks = [];
      for await (const chunk of request.iterator({ destroyOnReturn: false })) {
        size += chunk.length;
        if (size > 32_768) {
          request.resume();
          return problem(response, 413, 'The project request is too large.');
        }
        chunks.push(chunk);
      }
      body = Buffer.concat(chunks);
    }

    const upstream = await fetch(new URL(path, backend), {
      method: request.method,
      headers,
      body,
      signal: AbortSignal.any([abort.signal, AbortSignal.timeout(185_000)]),
    });
    const type = upstream.headers.get('content-type') ?? 'application/octet-stream';
    response.writeHead(upstream.status, {
      'Content-Type': type,
      'Cache-Control': 'no-store, no-transform',
      'X-Accel-Buffering': 'no',
    });
    response.flushHeaders();
    if (upstream.body) {
      await pipeline(Readable.fromWeb(upstream.body), response);
    } else {
      response.end();
    }
  } catch {
    if (response.destroyed) return;
    if (response.headersSent) response.destroy();
    else problem(response, 502, 'The planning service is unavailable. Please try again.');
  } finally {
    response.off('close', cancel);
  }
}

async function fetchDraft(kind, id) {
  if (!id) return null;
  const result = await fetch(new URL('/api/v1/ai/' + kind + '/' + id, backend), {
    signal: AbortSignal.timeout(5000),
  });
  if (result.status === 404) return null;
  if (!result.ok) throw new Error('Planning service did not return the saved draft');
  return result.json();
}

async function page(response, params) {
  const initial = { wbs: null, risks: null, error: '' };
  const wbsId = params.get('wbs');
  const risksId = params.get('risks');
  let status = 200;

  if ((wbsId !== null && !validId.test(wbsId))
      || (risksId !== null && (!wbsId || !validId.test(risksId)))) {
    status = 400;
    initial.error = 'This draft URL has an invalid ID.';
  } else if (wbsId) {
    const [wbs, risks] = await Promise.allSettled([
      fetchDraft('wbs', wbsId),
      fetchDraft('risks', risksId),
    ]);
    if (wbs.status === 'rejected') {
      status = 502;
      initial.error = 'The saved plan could not be loaded. Please try again.';
    } else if (!wbs.value) {
      status = 404;
      initial.error = 'The saved work breakdown draft could not be found.';
    } else {
      initial.wbs = wbs.value;
      if (risksId && risks.status === 'fulfilled' && risks.value?.wbsId === initial.wbs.id) {
        initial.risks = risks.value;
      } else if (risksId) {
        initial.error = 'The linked risk register could not be loaded. You can generate a new one.';
      }
    }
  }

  if (response.destroyed) return;
  let didError = false;
  const { pipe, abort } = renderPage(initial, assets, {
    onShellReady() {
      response.writeHead(didError ? 500 : status, {
        'Content-Type': 'text/html; charset=utf-8',
        'Cache-Control': 'no-store',
        'Content-Security-Policy': "default-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'",
      });
      pipe(response);
    },
    onShellError() {
      problem(response, 500, 'The planning workspace could not be rendered.');
    },
    onError(error) {
      didError = true;
      console.error('Planning page rendering failed:', error.name);
    },
  });
  response.once('close', () => {
    if (!response.writableFinished) abort();
  });
}

const server = createServer(async (request, response) => {
  response.setHeader('Referrer-Policy', 'no-referrer');
  response.setHeader('X-Content-Type-Options', 'nosniff');

  try {
    const url = new URL(request.url, 'http://localhost');
    const path = url.pathname;
    if ((request.method === 'GET' && draftPath.test(path))
        || (request.method === 'POST' && createPath.test(path))) {
      return await proxy(request, response, path);
    }
    if (request.method === 'GET' && path === '/') {
      return await page(response, url.searchParams);
    }
    const match = request.method === 'GET' && assetPath.exec(path);
    if (match) {
      const file = new URL(path.slice(1), clientDirectory);
      const info = await stat(file).catch(() => null);
      if (info?.isFile()) {
        response.writeHead(200, {
          'Content-Type': contentTypes[match[1]],
          'Content-Length': info.size,
          'Cache-Control': 'public, max-age=31536000, immutable',
        });
        return await pipeline(createReadStream(file), response);
      }
    }
    problem(response, 404, 'Page not found.');
  } catch {
    if (response.destroyed) return;
    if (response.headersSent) response.destroy();
    else problem(response, 500, 'The planning workspace is unavailable.');
  }
});

const port = Number(process.env.PORT ?? 5173);
const host = process.env.HOST ?? '127.0.0.1';
server.listen(port, host, () => console.log('EPMP planning workspace listening on http://' + host + ':' + port));
