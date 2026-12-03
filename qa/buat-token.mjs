// Membuat token JWT (HS256) UNTUK PENGUJIAN SIMBG1 milikmu sendiri, tanpa Profile.
// BE memvalidasi token secara lokal dengan JWT_SECRET, jadi token ini diterima
// selama JWT_SECRET sama dengan yang dipakai BE target.
// Jangan komit secret/token. Pemakaian (PowerShell):
//   $env:JWT_SECRET = "<isi JWT_SECRET>"
//   $env:SIMBG_TOKEN = node buat-token.mjs            # ADMIN, berlaku 2 jam
//   $env:SIMBG_TOKEN = node buat-token.mjs ADMIN 4    # role dan lama (jam) opsional
import { createHmac } from 'node:crypto'

const secret = process.env.JWT_SECRET
if (!secret) { console.error('Isi dulu env JWT_SECRET'); process.exit(1) }
const role = process.argv[2] ?? 'ADMIN'
const jam = Number(process.argv[3] ?? 2)

const b64 = (o) => Buffer.from(JSON.stringify(o)).toString('base64url')
const now = Math.floor(Date.now() / 1000)
const payload = { sub: 'USR-UJI-QA', username: 'uji_qa', nama: 'Akun Uji QA', role, iat: now, exp: now + jam * 3600 }
if (process.env.DAPUR_ID) payload.dapurId = process.env.DAPUR_ID // untuk role non-global

const data = `${b64({ alg: 'HS256', typ: 'JWT' })}.${b64(payload)}`
const sig = createHmac('sha256', secret).update(data).digest('base64url')
process.stdout.write(`${data}.${sig}\n`)
