# Draws the Rematch Sigil textures (16x16): a dark medallion with a waxing moon and a teal rune ring,
# in The Twilight Forest's colours. The incomplete one is the bare ring.
# Run from the repository root: python3 tools/sigil_textures.py
from PIL import Image

OUT = 'src/main/resources/assets/twilight_rematch/textures/item/'
DARK, RIM, RIM_HI = (34, 28, 56, 255), (92, 74, 140, 255), (150, 128, 200, 255)
TEAL, TEAL_HI = (54, 160, 150, 255), (130, 230, 210, 255)
MOON, MOON_SH = (240, 232, 170, 255), (196, 180, 110, 255)


def disc(img, r_out, r_in, colour, cx=7.5, cy=7.5):
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if r_in <= d <= r_out:
                img.putpixel((x, y), colour)


def sigil(complete):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    disc(img, 7.6, 0, RIM)            # rim
    disc(img, 6.4, 0, DARK)           # face
    for x, y in [(3, 3), (4, 2), (5, 2), (2, 4), (2, 5)]:
        img.putpixel((x, y), RIM_HI)  # highlight on the rim
    # teal rune ring, broken into eight marks
    for x, y in [(7, 2), (8, 2), (12, 7), (12, 8), (7, 13), (8, 13), (2, 7), (2, 8),
                 (4, 4), (11, 4), (4, 11), (11, 11)]:
        img.putpixel((x, y), TEAL)
    for x, y in [(7, 2), (12, 7), (4, 4)]:
        img.putpixel((x, y), TEAL_HI)
    if complete:
        # waxing moon in the centre
        for y in range(5, 11):
            for x in range(5, 11):
                d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                d2 = ((x - 6.0) ** 2 + (y - 7.0) ** 2) ** 0.5
                if d <= 2.9 and d2 > 2.4:
                    img.putpixel((x, y), MOON if x >= 8 else MOON_SH)
    return img


sigil(True).save(OUT + 'rematch_sigil.png')
sigil(False).save(OUT + 'incomplete_rematch_sigil.png')
print('written')
