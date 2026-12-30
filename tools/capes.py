"""Original Velow cape faces. Bake the in-game textures and their exact preview atlas together."""
from pathlib import Path
import struct
import zlib


ART = {
    'velocity': ('101b37 182953 224596 3975eb 7bcaff effaff', (
        '2111111112', '3211001123', '1210000121', '0100000010',
        '0550000440', '0550000440', '0155004430', '0055004400',
        '0025534300', '0005433000', '0004333000', '0000330000',
        '2000110002', '3200000023', '4321111234', '3443333443')),
    'aurora': ('0b1531 153353 126565 23bda1 79f9c4 d8fff0', (
        '1100000011', '1050000001', '0000000100', '0001000123',
        '0000001234', '2100012345', '3210023454', '4321234433',
        '5433343322', '3544432211', '2354321100', '1122210010',
        '0011100110', '0000001221', '1100011001', '2211100000')),
    'ember': ('240f27 4d162c 9a2737 f3562d ffad40 fff3ac', (
        '2111111112', '1100000011', '0000400000', '0300040000',
        '0000343000', '0002334300', '0032344300', '0033444030',
        '0234443330', '0344543430', '0344554430', '0234554320',
        '0023443200', '1002332001', '2100110012', '3222222223')),
    'lunar': ('170f37 2e1b58 593a91 966ad1 d1adff fff5ff', (
        '2111111112', '1000000001', '0000000500', '0000440000',
        '0035400010', '0054000500', '0454000000', '0454000030',
        '0355400440', '0045555400', '0003443000', '0100000000',
        '0000050020', '3200000234', '4322234432', '2344443221')),
}


def png(width, height, pixels):
    def chunk(name, data):
        return struct.pack('>I', len(data)) + name + data + struct.pack('>I', zlib.crc32(name + data))
    rows = b''.join(b'\0' + b''.join(pixels.get((x, y), bytes(4)) for x in range(width)) for y in range(height))
    return (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
            + chunk(b'IDAT', zlib.compress(rows, 9)) + chunk(b'IEND', b''))


def bake(output):
    output.mkdir(parents=True, exist_ok=True)
    atlas = {}
    for slot, (name, (colors, rows)) in enumerate(ART.items()):
        palette = [bytes.fromhex(rgb + 'ff') for rgb in colors.split()]
        if len(rows) != 16 or any(len(row) != 10 for row in rows):
            raise ValueError(f'{name}: a cape face must be 10x16')
        pixels = {}
        for y, row in enumerate(rows):
            for x, color in enumerate(row):
                pixel = palette[int(color)]
                atlas[slot * 16 + 3 + x, y] = pixels[x + 1, y + 1] = pixel
                pixels[21 - x, y + 1] = pixel
                if y == 0:
                    pixels[x + 1, 0] = pixels[x + 11, 0] = palette[1]
            pixels[0, y + 1] = pixels[11, y + 1] = palette[1]
        (output / f'{name}.png').write_bytes(png(64, 32, pixels))
    (output / 'preview.png').write_bytes(png(16 * len(ART), 16, atlas))


if __name__ == '__main__':
    bake(Path(__file__).resolve().parents[1] / 'src/main/resources/assets/velowclient/textures/capes')
