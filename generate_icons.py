import os
from PIL import Image, ImageDraw, ImageFilter

base_res = "/home/helel/porto/HabitTrackerMobile/app/src/main/res"

def draw_app_icon(size):
    # Create image with RGBA
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Rounded squircle background
    padding = int(size * 0.05)
    corner = int(size * 0.28)
    bbox = [padding, padding, size - padding, size - padding]
    
    # Background gradient: Warm Orange (#FF8A3D to #FF5E00)
    # We simulate gradient by drawing layered rounded rects
    for i in range(padding, size - padding):
        ratio = (i - padding) / (size - 2 * padding)
        r = int(255)
        g = int(138 * (1 - ratio) + 94 * ratio)
        b = int(61 * (1 - ratio) + 0 * ratio)
        draw.line([(padding, i), (size - padding, i)], fill=(r, g, b, 255))
        
    # Create a mask for rounded corners
    mask = Image.new("L", (size, size), 0)
    mask_draw = ImageDraw.Draw(mask)
    mask_draw.rounded_rectangle(bbox, radius=corner, fill=255)
    
    # Apply mask
    output = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    output.paste(img, (0, 0), mask)
    draw_fg = ImageDraw.Draw(output)
    
    # Draw circular arc gauge / habit ring in white
    cx, cy = size // 2, int(size * 0.52)
    radius = int(size * 0.28)
    arc_bbox = [cx - radius, cy - radius, cx + radius, cy + radius]
    arc_width = max(2, int(size * 0.075))
    
    # Soft background arc
    draw_fg.arc(arc_bbox, start=135, end=405, fill=(255, 255, 255, 70), width=arc_width)
    # Active progress arc (240 deg)
    draw_fg.arc(arc_bbox, start=135, end=340, fill=(255, 255, 255, 255), width=arc_width)
    
    # Arc end dot
    import math
    dot_angle = math.radians(340)
    dot_x = cx + radius * math.cos(dot_angle)
    dot_y = cy + radius * math.sin(dot_angle)
    dot_r = arc_width // 2
    draw_fg.ellipse([dot_x - dot_r, dot_y - dot_r, dot_x + dot_r, dot_y + dot_r], fill=(255, 255, 255, 255))
    
    # Checkmark in center
    check_w = max(2, int(size * 0.065))
    p1 = (cx - int(radius * 0.45), cy + int(radius * 0.02))
    p2 = (cx - int(radius * 0.1), cy + int(radius * 0.38))
    p3 = (cx + int(radius * 0.48), cy - int(radius * 0.32))
    
    draw_fg.line([p1, p2], fill=(255, 255, 255, 255), width=check_w)
    draw_fg.line([p2, p3], fill=(255, 255, 255, 255), width=check_w)
    
    # Star / Sparkle in top right
    sx, sy = cx + int(radius * 0.72), cy - int(radius * 0.72)
    sr = int(size * 0.08)
    spark_path = [
        (sx, sy - sr),
        (sx + sr * 0.3, sy - sr * 0.3),
        (sx + sr, sy),
        (sx + sr * 0.3, sy + sr * 0.3),
        (sx, sy + sr),
        (sx - sr * 0.3, sy + sr * 0.3),
        (sx - sr, sy),
        (sx - sr * 0.3, sy - sr * 0.3)
    ]
    draw_fg.polygon(spark_path, fill=(255, 255, 255, 255))
    
    return output

def draw_round_app_icon(size):
    icon = draw_app_icon(size)
    # Circle mask
    mask = Image.new("L", (size, size), 0)
    draw_m = ImageDraw.Draw(mask)
    padding = int(size * 0.04)
    draw_m.ellipse([padding, padding, size - padding, size - padding], fill=255)
    
    round_icon = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    round_icon.paste(icon, (0, 0), mask)
    return round_icon

# Densities
densities = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192
}

for folder, s in densities.items():
    dir_path = os.path.join(base_res, folder)
    os.makedirs(dir_path, exist_ok=True)
    
    square_icon = draw_app_icon(s)
    square_icon.save(os.path.join(dir_path, "ic_launcher.png"))
    
    round_icon = draw_round_app_icon(s)
    round_icon.save(os.path.join(dir_path, "ic_launcher_round.png"))
    print(f"Generated {folder} icon ({s}x{s})")

print("App icons generated successfully!")
