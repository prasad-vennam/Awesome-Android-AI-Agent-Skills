#!/usr/bin/env python3
# Renders assets/social-preview.png for the current skill count. The count is also stored in the PNG as a
# SkillCount text chunk, which scripts/validate_skills.py reads to catch a stale image. Pillow is needed only to render.
import os
import struct
import sys

WIDTH, HEIGHT = 1200, 627
GREEN = (61, 220, 132)
WHITE = (240, 246, 250)
MUTED = (140, 160, 170)
CHIP_FILL = (14, 32, 42)
CHIP_BORDER = (40, 90, 80)
COMMAND_FILL = (5, 10, 18)
COMMAND_BORDER = (40, 70, 80)
CHIPS = ['Compose', 'Coroutines', 'Hilt', 'Room', 'Security']
INSTALL_COMMAND = 'npx awesome-android-ai-agent-skills install'
REPO_URL = 'github.com/vennamprasad/Awesome-Android-AI-Agent-Skills'
ART_PATH = os.path.join('assets', 'social-preview-art.png')
OUTPUT_PATH = os.path.join('assets', 'social-preview.png')
FONT_PATHS = {
    'bold': ['/System/Library/Fonts/Supplemental/Arial Bold.ttf', '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'],
    'regular': ['/System/Library/Fonts/Supplemental/Arial.ttf', '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'],
    'mono': ['/System/Library/Fonts/Menlo.ttc', '/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf'],
}


def count_skills(root):
    skills_dir = os.path.join(root, 'skills')
    return sum(1 for name in os.listdir(skills_dir) if os.path.isfile(os.path.join(skills_dir, name, 'SKILL.md')))


def read_skill_count(path):
    # Reads the SkillCount text chunk with the standard library only, so validate_skills.py runs without Pillow.
    if not os.path.exists(path):
        return None
    with open(path, 'rb') as f:
        if f.read(8) != b'\x89PNG\r\n\x1a\n':
            return None
        while True:
            header = f.read(8)
            if len(header) < 8:
                return None
            length, kind = struct.unpack('>I4s', header)
            data = f.read(length)
            f.read(4)  # CRC
            if kind == b'tEXt' and data.startswith(b'SkillCount\x00'):
                return int(data.split(b'\x00', 1)[1])
            if kind == b'IEND':
                return None


def load_font(style, size):
    from PIL import ImageFont

    for path in FONT_PATHS[style]:
        if os.path.exists(path):
            return ImageFont.truetype(path, size)
    sys.exit(f'No {style} font found. Install Arial or DejaVu Sans.')


def fit_font(style, text, max_width, size):
    # Shrinks the font until the text fits, so a longer count does not push the layout out of place.
    font = load_font(style, size)
    while font.getlength(text) > max_width and size > 12:
        size -= 1
        font = load_font(style, size)
    return font


def render(root, count):
    from PIL import Image, ImageDraw
    from PIL.PngImagePlugin import PngInfo

    top, bottom = (4, 9, 17), (7, 31, 29)
    mask = Image.linear_gradient('L').resize((WIDTH, HEIGHT))
    image = Image.composite(
        Image.new('RGB', (WIDTH, HEIGHT), bottom), Image.new('RGB', (WIDTH, HEIGHT), top), mask
    )
    draw = ImageDraw.Draw(image)

    draw.rounded_rectangle((64, 70, 322, 111), radius=21, outline=GREEN, width=2)
    draw.text((193, 91), 'OPEN SOURCE  ·  NPM', font=load_font('bold', 20), fill=GREEN, anchor='mm')

    title_font = fit_font('bold', 'Android AI Agents', 598, 80)
    draw.text((64, 212), f'{count} Skills for', font=title_font, fill=WHITE, anchor='ls')
    draw.text((64, 290), 'Android AI Agents', font=title_font, fill=GREEN, anchor='ls')

    chip_font = load_font('regular', 22)
    x = 64
    for label in CHIPS:
        width = chip_font.getlength(label) + 36
        draw.rounded_rectangle((x, 340, x + width, 377), radius=18, fill=CHIP_FILL, outline=CHIP_BORDER, width=2)
        draw.text((x + width / 2, 359), label, font=chip_font, fill=WHITE, anchor='mm')
        x += width + 14

    draw.rounded_rectangle((64, 448, 667, 496), radius=12, fill=COMMAND_FILL, outline=COMMAND_BORDER, width=2)
    command_font = fit_font('mono', INSTALL_COMMAND, 563, 24)
    draw.text((365.5, 472), INSTALL_COMMAND, font=command_font, fill=GREEN, anchor='mm')

    draw.text((64, 567), REPO_URL, font=load_font('regular', 22), fill=MUTED, anchor='ls')

    art = Image.open(os.path.join(root, ART_PATH)).convert('RGB')
    art_mask = Image.new('L', art.size, 0)
    ImageDraw.Draw(art_mask).rounded_rectangle((0, 0, art.width - 1, art.height - 1), radius=22, fill=255)
    image.paste(art, (716, 104), art_mask)
    draw.rounded_rectangle((708, 96, 1142, 530), radius=30, outline=GREEN, width=4)

    info = PngInfo()
    info.add_text('SkillCount', str(count))
    image.save(os.path.join(root, OUTPUT_PATH), pnginfo=info, optimize=True)


def main(root):
    count = count_skills(root)
    render(root, count)
    print(f'Wrote {OUTPUT_PATH} for {count} skills')


if __name__ == '__main__':
    main('.')
