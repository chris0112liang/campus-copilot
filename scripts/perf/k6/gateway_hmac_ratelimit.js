import http from 'k6/http';
import { check, sleep } from 'k6';
import exec from 'k6/execution';
import crypto from 'k6/crypto';

export let options = {
  vus: __ENV.VUS ? parseInt(__ENV.VUS) : 10,
  duration: __ENV.DURATION || '1m',
};

const BASE = __ENV.BASE_URL || 'http://localhost:8100';
const API_KEY = __ENV.API_KEY || 'demo-key';
const API_SECRET = __ENV.API_SECRET || 'demo-secret';

function hmacSign(method, path, ts, query, body) {
  const bodySha = crypto.sha256(body || '', 'hex');
  const canonical = `${method}\n${path}\n${ts}\n${query || ''}\n${bodySha}`;
  return crypto.hmac('sha256', API_SECRET, canonical, 'base64');
}

export default function () {
  const path = '/api/system/user/list';
  const url = `${BASE}${path}`;
  const ts = Date.now().toString();
  const signature = hmacSign('GET', path, ts, '', '');

  const headers = {
    'X-API-Key': API_KEY,
    'X-API-Secret': API_SECRET,
    'X-Timestamp': ts,
    'X-Signature': signature,
  };

  const res = http.get(url, { headers });
  check(res, {
    'status is 200/401/403/429': (r) => [200,401,403,429].includes(r.status),
  });

  if (res.status === 429) {
    exec.vu.tags['throttled'] = 'true';
  }
  sleep(1);
}
