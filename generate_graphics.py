#!/usr/bin/env python3
"""Generate all graphics for Doodle Jump game"""

from PIL import Image, ImageDraw
import os

OUTPUT_DIR = "app/src/main/res/drawable"
os.makedirs(OUTPUT_DIR, exist_ok=True)

def create_bg_gradient(name, color1, color2, width=1080, height=1920):
    """Create a gradient background"""
    img = Image.new('RGB', (width, height))
    draw = ImageDraw.Draw(img)

    for y in range(height):
        r = int(color1[0] + (color2[0] - color1[0]) * y / height)
        g = int(color1[1] + (color2[1] - color1[1]) * y / height)
        b = int(color1[2] + (color2[2] - color1[2]) * y / height)
        draw.line([(0, y), (width, y)], fill=(r, g, b))

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_button(name, width, height, color, border_color=(255, 255, 255)):
    """Create a button with rounded corners"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Draw rounded rectangle
    radius = 15
    draw.rounded_rectangle(
        [(0, 0), (width-1, height-1)],
        radius=radius,
        fill=color,
        outline=border_color,
        width=3
    )

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_toggle_button(name, width, height, color):
    """Create a toggle button"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Outer circle/rounded rect
    draw.rounded_rectangle(
        [(0, 0), (width-1, height-1)],
        radius=20,
        fill=color,
        outline=(255, 255, 255),
        width=2
    )

    # Inner indicator circle
    indicator_size = 30
    x_center = width // 2
    y_center = height // 2
    draw.ellipse(
        [(x_center - indicator_size//2, y_center - indicator_size//2),
         (x_center + indicator_size//2, y_center + indicator_size//2)],
        fill=(255, 255, 255)
    )

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_simple_rect(name, width, height, color, outline=None):
    """Create a simple rectangle"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    if outline:
        draw.rectangle([(0, 0), (width-1, height-1)], fill=color, outline=outline, width=2)
    else:
        draw.rectangle([(0, 0), (width-1, height-1)], fill=color)

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_character(name, width, height, color):
    """Create a simple character sprite"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Body
    draw.ellipse([(width//4, height//4), (3*width//4, 3*height//4)], fill=color)

    # Eyes
    eye_y = height//3
    draw.ellipse([(width//4 + 5, eye_y), (width//4 + 15, eye_y + 10)], fill=(0, 0, 0))
    draw.ellipse([(3*width//4 - 15, eye_y), (3*width//4 - 5, eye_y + 10)], fill=(0, 0, 0))

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_platform(name, width, height, color, is_spring=False):
    """Create a platform sprite"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Main platform
    draw.rounded_rectangle(
        [(0, 0), (width-1, height-1)],
        radius=5,
        fill=color,
        outline=(255, 255, 255),
        width=2
    )

    if is_spring:
        # Spring indicator (zigzag line)
        draw.line([(width//4, height//2), (width//4 + 10, height//4), (width//4 + 20, 3*height//4)], fill=(255, 255, 0), width=2)

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_bonus(name, width, height, color, bonus_type):
    """Create a bonus sprite"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    if bonus_type == "spring":
        # Spring icon
        draw.line([(width//2, 0), (width//2, height)], fill=color, width=3)
        for y in range(height//5, height, height//5):
            draw.line([(width//4, y), (3*width//4, y)], fill=color, width=2)

    elif bonus_type == "rocket":
        # Rocket icon
        draw.polygon([(width//2, 0), (width//4, 3*height//4), (width//2, 2*height//3), (3*width//4, 3*height//4)], fill=color)
        # Flame
        draw.polygon([(width//3, 3*height//4), (width//2, height), (2*width//3, 3*height//4)], fill=(255, 100, 0))

    elif bonus_type == "shield":
        # Shield icon
        draw.polygon([(width//2, 0), (3*width//4, height//4), (3*width//4, 3*height//4), (width//2, height), (width//4, 3*height//4), (width//4, height//4)], fill=color)

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_monster(name, width, height, color):
    """Create a monster sprite"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Head
    draw.ellipse([(width//4, height//3), (3*width//4, 2*height//3)], fill=color)

    # Eyes (evil)
    draw.ellipse([(width//4 + 5, height//3 + 10), (width//4 + 15, height//3 + 20)], fill=(255, 0, 0))
    draw.ellipse([(3*width//4 - 15, height//3 + 10), (3*width//4 - 5, height//3 + 20)], fill=(255, 0, 0))

    # Teeth/mouth
    draw.line([(width//3, height//2), (2*width//3, height//2)], fill=(255, 255, 255), width=2)

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

def create_icon(name, width, height, color):
    """Create a simple icon"""
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Star icon
    radius = min(width, height) // 2 - 5
    cx, cy = width // 2, height // 2

    points = []
    for i in range(10):
        angle = i * 36 - 90
        if i % 2 == 0:
            r = radius
        else:
            r = radius // 2
        x = cx + r * cos(angle * 3.14159 / 180)
        y = cy + r * sin(angle * 3.14159 / 180)
        points.append((x, y))

    draw.polygon(points, fill=color, outline=(255, 255, 255))

    img.save(f"{OUTPUT_DIR}/{name}.png")
    print(f"✓ {name}.png")

from math import cos, sin

print("Generating graphics for Doodle Jump...\n")

# ===== BACKGROUNDS =====
print("Backgrounds:")
create_bg_gradient("bg_menu", (30, 50, 90), (15, 25, 50))
create_bg_gradient("bg_game", (60, 80, 120), (30, 40, 70))
create_bg_gradient("bg_settings", (40, 60, 100), (20, 30, 60))
create_bg_gradient("bg_achievements", (50, 70, 110), (25, 35, 65))
create_bg_gradient("bg_win", (100, 200, 100), (50, 150, 50))
create_bg_gradient("bg_lose", (200, 100, 100), (150, 50, 50))

# ===== MENU BUTTONS =====
print("\nMenu Buttons (280x100):")
create_button("btn_play", 280, 100, (76, 175, 80))
create_button("btn_settings", 280, 100, (33, 150, 243))
create_button("btn_achievements", 280, 100, (255, 152, 0))
create_button("btn_continue", 280, 100, (76, 175, 80))
create_button("btn_restart", 280, 100, (255, 152, 0))
create_button("btn_menu", 280, 100, (33, 150, 243))

# ===== SMALL BUTTONS =====
print("\nSmall Buttons (200x80):")
create_button("btn_back_large", 200, 80, (33, 150, 243))
create_button("btn_menu_game", 200, 80, (33, 150, 243))

# ===== TOGGLE BUTTONS =====
print("\nToggle Buttons (200x80):")
create_toggle_button("btn_sfx_on", 200, 80, (76, 175, 80))
create_toggle_button("btn_sfx_off", 200, 80, (200, 100, 100))
create_toggle_button("btn_music_on", 200, 80, (76, 175, 80))
create_toggle_button("btn_music_off", 200, 80, (200, 100, 100))

# ===== GAME ELEMENTS =====
print("\nGame Elements:")
create_character("character", 60, 80, (255, 200, 50))

# Platforms
create_platform("platform_normal", 120, 20, (100, 200, 100))
create_platform("platform_moving", 120, 20, (200, 150, 100))
create_platform("platform_breakable", 120, 20, (150, 100, 200))
create_platform("platform_spring", 120, 20, (255, 200, 50), is_spring=True)

# Bonuses
create_bonus("bonus_spring", 30, 30, (255, 200, 0), "spring")
create_bonus("bonus_rocket", 30, 30, (255, 100, 0), "rocket")
create_bonus("bonus_shield", 30, 30, (100, 200, 255), "shield")

# Monster
create_monster("monster", 60, 60, (200, 50, 50))

# ===== ICONS =====
print("\nIcons:")
create_icon("icon_title", 150, 150, (255, 200, 50))
create_icon("icon_achievement", 80, 80, (255, 200, 0))

# ===== ACHIEVEMENT BLOCKS =====
print("\nAchievement Blocks (240x280):")
for tier in range(1, 4):
    create_simple_rect(f"achievement_block_tier{tier}_unlocked", 240, 280, (100, 200, 100), (255, 255, 255))
    create_simple_rect(f"achievement_block_tier{tier}_locked", 240, 280, (100, 100, 100), (200, 200, 200))

# ===== GAME OVER / WIN SCREEN ELEMENTS =====
print("\nGame Over / Win Elements:")
create_button("btn_play_again", 280, 100, (76, 175, 80))
create_button("btn_share", 280, 100, (33, 150, 243))

# ===== SIMPLE PLACEHOLDER LAUNCHER ICON =====
print("\nLauncher Icon:")
create_icon("ic_launcher", 192, 192, (255, 150, 0))

# ===== SCORE PANEL =====
print("\nScore Panel:")
# Score background - dark gradient box with gold border
score_bg = Image.new('RGBA', (280, 80), (0, 0, 0, 0))
draw = ImageDraw.Draw(score_bg)
# Fill with dark semi-transparent background
draw.rounded_rectangle([(0, 0), (279, 79)], radius=10, fill=(20, 20, 30, 220), outline=(255, 200, 0, 255), width=4)
score_bg.save(f"{OUTPUT_DIR}/score_bg.png")
print("✓ score_bg.png")

# Score icon (star)
score_icon = Image.new('RGBA', (60, 60), (0, 0, 0, 0))
draw = ImageDraw.Draw(score_icon)
# Draw star
points = []
for i in range(10):
    angle = i * 36 - 90
    if i % 2 == 0:
        r = 25
    else:
        r = 12
    x = 30 + r * (0.866025403784 if angle % 90 == 0 else 1) if i % 2 == 0 else 30 + r * 0.866025403784
    y = 30 + r * (0.5 if angle % 90 == 45 else -0.5) if i % 2 == 0 else 30 + r * 0.5
    from math import cos, sin, radians
    x = 30 + r * cos(radians(angle))
    y = 30 + r * sin(radians(angle))
    points.append((x, y))
draw.polygon(points, fill=(255, 200, 0), outline=(255, 255, 0), width=2)
score_icon.save(f"{OUTPUT_DIR}/score_icon.png")
print("✓ score_icon.png")

print("\n✅ All graphics generated successfully!")
print(f"📁 Output: {OUTPUT_DIR}")
