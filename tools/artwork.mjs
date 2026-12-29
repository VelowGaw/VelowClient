// Optional: regenerate Velow's two small PNGs with `bun tools/artwork.mjs`.
import { deflateSync } from 'node:zlib';
import { writeFileSync } from 'node:fs';

const assets = new URL('../src/main/resources/assets/velowclient/', import.meta.url);
function word(n) {
  const b = Buffer.alloc(4);
  b.writeUInt32BE(n >>> 0);
  return b;
}
function chunk(name, data) {
  const b = Buffer.concat([Buffer.from(name), data]);
  let crc = -1;
  for (const v of b) {
    crc ^= v;
    for (let i = 0; i < 8; i++) crc = (crc >>> 1) ^ (crc & 1 ? 0xedb88320 : 0);
  }
  return Buffer.concat([word(data.length), b, word(~crc)]);
}
function paint(name, w, h, pixel) {
  const bytes = Buffer.alloc((w * 4 + 1) * h);
  let offset = 0;
  for (let y = 0; y < h; y++) {
    offset++;
    for (let x = 0; x < w; x++) {
      let r = 0, g = 0, b = 0, n = 0;
      for (let i = 0; i < 16; i++) {
        const c = pixel((x + (i % 4 + .5) / 4) / h * 24, (y + ((i >> 2) + .5) / 4) / h * 24);
        if (c) { r += c[0]; g += c[1]; b += c[2]; n++; }
      }
      bytes[offset++] = r / n; bytes[offset++] = g / n;
      bytes[offset++] = b / n; bytes[offset++] = Math.round(255 * n / 16);
    }
  }
  writeFileSync(new URL(name, assets), Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),
    chunk('IHDR', Buffer.concat([word(w), word(h), Buffer.from([8,6,0,0,0])])),
    chunk('IDAT', deflateSync(bytes, {level: 9})), chunk('IEND', Buffer.alloc(0))]));
}

// Original flat ribbon monogram. Same geometry as docs/brand-1.4.svg; no image-model assets.
function polygon(points, x, y) {
  let inside = false;
  for (let i = 0,j = points.length - 1; i < points.length; j = i++) {
    const [a,b] = points[i], [c,d] = points[j];
    if ((b > y) !== (d > y) && x < (c - a) * (y - b) / (d - b) + a) inside = !inside;
  }
  return inside;
}
paint('icon.png',128,128,(x,y) => {
  if (polygon([[2,4],[7.2,4],[12,14.2],[9.4,20]],x,y)) return [226,235,247];
  if (polygon([[16.8,4],[22,4],[13.6,21],[8.4,21]],x,y)) return [65,111,226];
  if (polygon([[15.7,4],[17.7,4],[15.2,9],[13.2,9]],x,y)) return [155,190,230];
});

function path(...p) {
  return (x,y) => {
    for (let i=2; i < p.length; i+=2) {
      const dx = p[i]-p[i-2], dy = p[i+1]-p[i-1], a = x-p[i-2], b = y-p[i-1];
      const t = Math.max(0, Math.min(1, (a*dx+b*dy)/(dx*dx+dy*dy)));
      if ((a-t*dx)**2+(b-t*dy)**2 <= 1.04) return true;
    }
    return false;
  };
}
const circle = (u,v,r) => (x,y) => Math.abs(Math.hypot(x-u,y-v)-r) <= 1;
const icons = [
  [path(3,7,21,7), path(3,17,21,17), path(9,4,9,10), path(15,14,15,20)],
  [path(3,17,3,11,5,7,9,4,15,4,19,7,21,11,21,17,3,17), path(12,14,16,9)],
  [path(2,8,12,3,22,8,12,13,2,8),path(3,12,12,17,21,12),path(3,16,12,21,21,16)],
  [path(2,12,7,12,10,4,15,20,18,12,22,12)],
  [path(10,5,12,11,18,13,12,15,10,21,8,15,2,13,8,11,10,5),path(18,2,18,8),path(15,5,21,5)],
  [path(3,7,12,2,21,7,21,17,12,22,3,17,3,7,12,12,21,7),path(12,12,12,22)],
  [path(5,15,2,13,2,10,5,8,7,8,9,5,13,4,17,6,18,9,21,10,22,13,20,15,18,15),path(9,13,7,19),path(14,13,11,21)],
  [circle(12,12,9),path(12,3,12,21),path(16,5,16,19),path(19,7,19,17)],
  [circle(12,12,9),circle(12,12,4),path(12,12,21,3)],
  [path(3,4,21,4,21,16,3,16,3,4),path(12,16,12,20),path(8,20,16,20)],
  [path(3,5,21,5,21,19,3,19,3,5),path(3,10,21,10),path(8,13,8,16),path(12,13,17,13)],
  [path(10,3,9,9,12,14,17,16,21,15,18,19,13,21,7,19,4,15,3,10,5,6,10,3)],
  [path(5,5,19,19),path(5,19,19,5)],
  [path(4,12,10,18,21,6)],
  [path(13,2,4,14,11,14,10,22,20,9,13,9,13,2)],
  [path(2,7,20,7,20,17,2,17,2,7),path(22,10,22,14),path(6,10,6,14),path(10,10,10,14)],
];
paint('icons.png', icons.length*32, 32, (x,y) => icons[Math.floor(x/24)].some(f=>f(x%24,y)) && [227,237,255]);
