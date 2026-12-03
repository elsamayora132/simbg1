// Membuat environment Postman berisi token JWT untuk setiap role, ditandatangani HS256
// memakai JWT_SECRET dari file .env milik BE. Secret dan token tidak dicetak ke terminal.
//
// Pemakaian (jalankan di folder ini):
//   node buat-env.mjs ../simbg-2406353250-be/.env
// Hasil: SIMBG1-lokal.postman_environment.json  (impor ke Postman, jangan di-commit)
//
// SEMENTARA: selama service Profile belum ada. Setelah Profile aktif, token diambil
// dari endpoint login Profile dan skrip ini tidak diperlukan lagi.
import { readFileSync, writeFileSync } from 'node:fs';
import { createHmac } from 'node:crypto';

const lokasiEnv = process.argv[2] ?? '.env';
let teks;
try {
  teks = readFileSync(lokasiEnv, 'utf8');
} catch {
  console.error(`File .env tidak ditemukan di: ${lokasiEnv}\nContoh: node buat-env.mjs ../simbg-2406353250-be/.env`);
  process.exit(1);
}

const env = {};
for (const baris of teks.split(/\r?\n/)) {
  const m = baris.match(/^\s*([A-Z0-9_]+)\s*=\s*(.*)\s*$/);
  if (m) env[m[1]] = m[2].replace(/^["']|["']$/g, '');
}
const secret = env.JWT_SECRET;
const apiKey = env.API_KEY;
if (!secret || secret.length < 32) {
  console.error('JWT_SECRET kosong atau kurang dari 32 karakter di .env');
  process.exit(1);
}
if (!apiKey) {
  console.error('API_KEY kosong di .env');
  process.exit(1);
}

const b64 = (o) => Buffer.from(typeof o === 'string' ? o : JSON.stringify(o)).toString('base64url');
function buatToken(payload) {
  const kepala = b64({ alg: 'HS256', typ: 'JWT' });
  const isi = b64(payload);
  const sig = createHmac('sha256', secret).update(`${kepala}.${isi}`).digest('base64url');
  return `${kepala}.${isi}.${sig}`;
}

const sekarang = Math.floor(Date.now() / 1000);
const orang = (sub, username, role, dapurId, exp = sekarang + 30 * 86400) => ({
  sub, username, nama: username, role, ...(dapurId ? { dapurId } : {}), iat: sekarang, exp,
});

const daftar = {
  tokenAdmin: orang('USR0001', 'admin', 'ADMIN'),
  tokenKoordinator: orang('USR0002', 'koordinator', 'KOORDINATOR_BGN'),
  tokenKepala: orang('USR0003', 'kepala1', 'KEPALA_SPPG', 'DPR0001'),
  tokenAhliGizi: orang('USR0004', 'ahligizi1', 'AHLI_GIZI', 'DPR0001'),
  tokenPetugas: orang('USR0005', 'petugas1', 'PETUGAS_SPPG', 'DPR0001'),
  tokenAhliGiziDapur2: orang('USR0006', 'ahligizi2', 'AHLI_GIZI', 'DPR0002'),
  tokenOperator: orang('USR0007', 'operator1', 'OPERATOR_SEKOLAH'),
  tokenKedaluwarsa: orang('USR0004', 'ahligizi1', 'AHLI_GIZI', 'DPR0001', sekarang - 3600),
};

const values = [
  { key: 'baseUrl', value: 'http://localhost:8081', type: 'default', enabled: true },
  { key: 'apiKey', value: apiKey, type: 'secret', enabled: true },
  { key: 'dapurId', value: 'DPR0001', type: 'default', enabled: true },
  ...Object.entries(daftar).map(([key, p]) => ({ key, value: buatToken(p), type: 'secret', enabled: true })),
  // Token dengan tanda tangan salah, untuk uji 401
  { key: 'tokenSecretSalah', value: buatToken(orang('USR0004', 'ahligizi1', 'AHLI_GIZI', 'DPR0001')).replace(/.$/, (c) => (c === 'A' ? 'B' : 'A')), type: 'secret', enabled: true },
];

const hasil = { id: 'simbg1-lokal', name: 'SIMBG1 - Lokal', values, _postman_variable_scope: 'environment' };
writeFileSync('SIMBG1-lokal.postman_environment.json', JSON.stringify(hasil, null, 2));
console.log('Selesai: SIMBG1-lokal.postman_environment.json');
console.log('Token dibuat untuk:', Object.keys(daftar).join(', '), '(berlaku 30 hari, kecuali tokenKedaluwarsa)');
